package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.notification.Notification;
import com.airtravel.booking_service.notification.NotificationEvent;
import com.airtravel.booking_service.notification.NotificationService;
import com.airtravel.booking_service.repository.BookingRepository;
import com.airtravel.booking_service.service.BookingService;
import com.airtravel.booking_service.service.JwtService;
import com.airtravel.booking_service.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PassengerBookingControllerTest {
    private PassengerBookingController controller;
    private BookingService bookingService;
    private BookingRepository bookingRepository;
    private PaymentService paymentService;
    private ProvisionalBookingStore store;
    private NotificationService notificationService;

    @BeforeEach
    void setup() {
        bookingService = Mockito.mock(BookingService.class);
        bookingRepository = Mockito.mock(BookingRepository.class);
        paymentService = Mockito.mock(PaymentService.class);
        store = new ProvisionalBookingStore();
        notificationService = Mockito.mock(NotificationService.class);
        JwtService jwtService = new JwtService();
        controller = new PassengerBookingController();
        try {
            var c = PassengerBookingController.class;
            java.lang.reflect.Field f;
            f = c.getDeclaredField("bookingService"); f.setAccessible(true); f.set(controller, bookingService);
            f = c.getDeclaredField("bookingRepository"); f.setAccessible(true); f.set(controller, bookingRepository);
            f = c.getDeclaredField("paymentService"); f.setAccessible(true); f.set(controller, paymentService);
            f = c.getDeclaredField("provisionalBookingStore"); f.setAccessible(true); f.set(controller, store);
            f = c.getDeclaredField("notificationService"); f.setAccessible(true); f.set(controller, notificationService);
            f = c.getDeclaredField("jwtService"); f.setAccessible(true); f.set(controller, jwtService);
        } catch (Exception e) { throw new RuntimeException(e); }
        var auth = new com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken(
                "user@example.com", null, List.of(new SimpleGrantedAuthority("ROLE_PASSENGER")), 99L, "PASSENGER");
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private Booking provisional() {
        Booking b = new Booking(99L, 77L, "User", "user@example.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.valueOf(50));
        b.updateFlightDetails("FN1", "O", "D", LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(2));
        return b;
    }

    @Test
    void bookFlightValidationErrors() {
        BookingRequest bad = new BookingRequest();
        ResponseEntity<Map<String,Object>> resp = controller.bookFlight(bad);
        assertEquals(400, resp.getStatusCode().value());
        assertFalse((Boolean) resp.getBody().get("success"));
    }

    @Test
    void bookFlightProvisionalSuccess() {
        when(bookingService.buildBooking(anyLong(), any())).thenReturn(provisional());
        BookingRequest req = new BookingRequest();
        req.setFlightId(11L);req.setPassengerName("X");req.setPassengerEmail("x@y.com");req.setSeatsRequested(1);
        var resp = controller.bookFlight(req);
        assertEquals(201, resp.getStatusCode().value());
        assertTrue((Boolean) resp.getBody().get("success"));
    }

    @Test
    void payProvisionalNotFound() {
        var pr = new PassengerBookingController.PaymentRequest();
        pr.setPaymentMethod(Booking.PaymentMethod.CREDIT_CARD);
        var resp = controller.payProvisional("MISSING", pr);
        assertEquals(404, resp.getStatusCode().value());
    }

    @Test
    void payProvisionalPaymentFailure() {
        Booking b = provisional();
        store.put(b);
        var pr = new PassengerBookingController.PaymentRequest();
        pr.setPaymentMethod(Booking.PaymentMethod.CREDIT_CARD);
        when(paymentService.processPayment(any(), any())).thenReturn(false);
        var resp = controller.payProvisional(b.getBookingReference(), pr);
        assertEquals(400, resp.getStatusCode().value());
    }

    @Test
    void payProvisionalSuccess() {
        Booking b = provisional();
        store.put(b);
        var pr = new PassengerBookingController.PaymentRequest();
        pr.setPaymentMethod(Booking.PaymentMethod.CREDIT_CARD);
        when(paymentService.processPayment(any(), any())).thenReturn(true);
        when(bookingRepository.save(any())).thenAnswer(a->a.getArgument(0));
        var resp = controller.payProvisional(b.getBookingReference(), pr);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(store.size()==0);
    }

    @Test
    void processPaymentAccessDenied() {
        Booking b = provisional();
        b.setUserId(1000L); // different user
        when(bookingRepository.findById(1L)).thenReturn(java.util.Optional.of(b));
        var pr = new PassengerBookingController.PaymentRequest();
        pr.setPaymentMethod(Booking.PaymentMethod.CREDIT_CARD);
        var resp = controller.processPayment(1L, pr);
        assertEquals(403, resp.getStatusCode().value());
    }

    @Test
    void processPaymentSuccess() {
        Booking b = provisional();
        when(bookingRepository.findById(1L)).thenReturn(java.util.Optional.of(b));
        when(paymentService.processPayment(any(), any())).thenReturn(true);
        when(bookingRepository.save(any())).thenAnswer(a->a.getArgument(0));
        var pr = new PassengerBookingController.PaymentRequest();
        pr.setPaymentMethod(Booking.PaymentMethod.CREDIT_CARD);
        var resp = controller.processPayment(1L, pr);
        assertEquals(200, resp.getStatusCode().value());
    }

    @Test
    void cancelBookingCannotCancel() {
        Booking b = provisional();
        b.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "R");
        b.setDepartureTime(LocalDateTime.now().plusHours(2)); // within 24h
        when(bookingRepository.findById(5L)).thenReturn(java.util.Optional.of(b));
        var resp = controller.cancelBooking(5L);
        assertEquals(400, resp.getStatusCode().value());
    }

    @Test
    void getBookingHistoryFirstPageAddsNotifications() {
        when(bookingRepository.findByUserId(anyLong(), any())).thenReturn(new org.springframework.data.domain.PageImpl<>(List.of()));
        when(notificationService.findRecentForUser(99L, 20)).thenReturn(List.of(new Notification(99L,1L,1L, NotificationEvent.EventType.BOOKING_CONFIRMED, "T","M")));
        var resp = controller.getBookingHistory(0,10,"bookingDate","desc", null);
        assertEquals(200, resp.getStatusCode().value());
        assertTrue(resp.getBody().containsKey("recentNotifications"));
    }

    @Test
    void getBookingStatistics() {
        when(bookingRepository.countByUserId(99L)).thenReturn(5L);
        when(bookingRepository.countByUserIdAndBookingStatus(eq(99L), any())).thenReturn(2L);
        when(bookingRepository.getTotalAmountSpentByUser(99L)).thenReturn(BigDecimal.valueOf(123));
        when(notificationService.findRecentForUser(99L,10)).thenReturn(List.of());
        when(bookingRepository.getFirstBookingDate(99L)).thenReturn(LocalDateTime.now().minusDays(10));
        var resp = controller.getBookingStatistics();
        assertEquals(200, resp.getStatusCode().value());
    }

    @Test
    void getRecentNotifications() {
        when(notificationService.findRecentForUser(99L, 5)).thenReturn(List.of());
        var resp = controller.getRecentNotifications(5);
        assertEquals(200, resp.getStatusCode().value());
    }
}
