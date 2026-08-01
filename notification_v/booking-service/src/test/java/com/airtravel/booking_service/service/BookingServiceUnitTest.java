package com.airtravel.booking_service.service;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.notification.NotificationPublisher;
import com.airtravel.booking_service.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BookingServiceUnitTest {
    private BookingService bookingService;
    private BookingRepository bookingRepository;
    private RestTemplate restTemplate;
    private NotificationPublisher notificationPublisher;

    @BeforeEach
    void setup() {
        bookingService = new BookingService();
        bookingRepository = Mockito.mock(BookingRepository.class);
        restTemplate = Mockito.mock(RestTemplate.class);
        notificationPublisher = Mockito.mock(NotificationPublisher.class);
        try { // inject
            var f1 = BookingService.class.getDeclaredField("bookingRepository"); f1.setAccessible(true); f1.set(bookingService, bookingRepository);
            var f2 = BookingService.class.getDeclaredField("restTemplate"); f2.setAccessible(true); f2.set(bookingService, restTemplate);
            var f3 = BookingService.class.getDeclaredField("notificationPublisher"); f3.setAccessible(true); f3.set(bookingService, notificationPublisher);
        } catch (Exception e) { throw new RuntimeException(e); }
        SecurityContextHolder.clearContext();
    }

    private Map<String,Object> flightDetailsMap() {
        Map<String,Object> classInfo = new HashMap<>();
        classInfo.put("available", 50);
        classInfo.put("price", 120.0);
        Map<String,Object> classAvailability = new HashMap<>();
        classAvailability.put("economy", classInfo);
        Map<String,Object> flight = new HashMap<>();
        flight.put("flightNumber", "FL100");
        flight.put("origin", "AAA");
        flight.put("destination", "BBB");
        flight.put("departureTime", LocalDateTime.now().plusDays(5).toString());
        flight.put("arrivalTime", LocalDateTime.now().plusDays(5).plusHours(2).toString());
        flight.put("classAvailability", classAvailability);
        flight.put("success", true);
        return flight;
    }

    @Test
    void createAndConfirmBookingSuccessFlow() {
        Map<String,Object> flight = flightDetailsMap();
        Map<String,Object> responseBody = Map.of("success", true, "flight", flight);
        when(restTemplate.exchange(contains("/details"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(responseBody));
        when(restTemplate.exchange(contains("/availability"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("available", true)));
        when(restTemplate.postForEntity(contains("/book-seats"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(a -> a.getArgument(0));

        BookingRequest req = new BookingRequest();
        req.setFlightId(10L);req.setPassengerName("Zed");req.setPassengerEmail("z@e.com");req.setSeatsRequested(2);
        Booking booking = bookingService.createBooking(9L, req);
        assertNotNull(booking.getBookingReference());
        booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "REF");
        bookingService.confirmFlightBooking(booking);
        verify(notificationPublisher).bookingConfirmed(any());
    }

    @Test
    void createBookingInsufficientSeatsSnapshotThrows() {
        Map<String,Object> flight = flightDetailsMap();
        // set available less than requested
        ((Map<String,Object>)((Map<String,Object>)flight.get("classAvailability")).get("economy")).put("available", 0);
        Map<String,Object> responseBody = Map.of("success", true, "flight", flight);
        when(restTemplate.exchange(contains("/details"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(responseBody));
        BookingRequest req = new BookingRequest();
        req.setFlightId(10L);req.setPassengerName("Zed");req.setPassengerEmail("z@e.com");req.setSeatsRequested(2);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> bookingService.createBooking(9L, req));
        assertTrue(ex.getMessage().contains("Not enough seats"));
    }

    @Test
    void getFlightDetailsFallbackPath() {
        // First response not success -> triggers fallback second success
        when(restTemplate.exchange(contains("/details"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.status(500).body(Map.of("success", false)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true, "flight", flightDetailsMap())));
        Map<String,Object> details = bookingService.getFlightDetails(55L);
        assertNotNull(details);
    }

    @Test
    void confirmFlightBookingFallbackThenSuccess() {
        Booking b = new Booking(1L, 2L, "A", "a@b.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.TEN);
        b.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "REF");
        when(restTemplate.postForEntity(contains("/book-seats"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.status(500).body(Map.of("x",1)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(bookingRepository.save(any())).thenAnswer(a->a.getArgument(0));
        bookingService.confirmFlightBooking(b);
        verify(notificationPublisher).bookingConfirmed(any());
    }

    @Test
    void cancelBookingPublishesAndReleases() {
        Map<String,Object> flight = flightDetailsMap();
        Map<String,Object> responseBody = Map.of("success", true, "flight", flight);
        when(restTemplate.exchange(contains("/details"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(responseBody));
        when(restTemplate.exchange(contains("/availability"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("available", true)));
        when(restTemplate.postForEntity(contains("/book-seats"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(restTemplate.postForEntity(contains("/release-seats"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(a -> a.getArgument(0));
        BookingRequest req = new BookingRequest();
        req.setFlightId(10L);req.setPassengerName("Zed");req.setPassengerEmail("z@e.com");req.setSeatsRequested(1);
        Booking booking = bookingService.createBooking(1L, req);
        booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "X");
        bookingService.confirmFlightBooking(booking);
        // set departure time far in future to allow cancellation
        booking.setDepartureTime(LocalDateTime.now().plusDays(3));
        bookingService.cancelBooking(booking);
        verify(notificationPublisher).bookingCancelled(any());
    }

    @Test
    void bookFlightLegacyFlow() {
        when(restTemplate.exchange(contains("/details"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true, "flight", flightDetailsMap())));
        when(restTemplate.exchange(contains("/availability"), eq(HttpMethod.GET), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("available", true)));
        when(restTemplate.postForEntity(contains("/book-seats"), any(), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(Map.of("success", true)));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(a -> a.getArgument(0));
        BookingRequest req = new BookingRequest();
        req.setFlightId(1L);req.setPassengerName("P");req.setPassengerEmail("p@e.com");req.setSeatsRequested(1);
        var response = bookingService.bookFlight(req, 2L);
        assertNotNull(response.getBookingReference());
    }
}

