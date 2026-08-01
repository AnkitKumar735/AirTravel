package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.mapper.BookingMapper;
import com.airtravel.booking_service.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class BookingControllerTest {
    private BookingController controller;
    private BookingService bookingService;

    @BeforeEach
    void setup() {
        bookingService = Mockito.mock(BookingService.class);
        controller = new BookingController();
        try { var f = BookingController.class.getDeclaredField("bookingService"); f.setAccessible(true); f.set(controller, bookingService);} catch (Exception e) { throw new RuntimeException(e);}    }

    @Test
    void searchFlights() {
        when(bookingService.searchFlights("A","B",null)).thenReturn(List.of(Map.of("id",1)));
        var resp = controller.searchFlights("A","B",null);
        assertEquals(1, resp.getBody().size());
    }

    @Test
    void getDestinationsAndOrigins() {
        when(bookingService.getAvailableDestinations()).thenReturn(List.of("X"));
        when(bookingService.getAvailableOrigins()).thenReturn(List.of("Y"));
        assertEquals(1, controller.getAvailableDestinations().getBody().size());
        assertEquals(1, controller.getAvailableOrigins().getBody().size());
    }

    @Test
    void bookFlightAndGetAndCancel() {
        Booking booking = new Booking(2L, 5L, "N", "n@e.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.TEN);
        booking.updateFlightDetails("FN1","O","D", LocalDateTime.now().plusDays(5), LocalDateTime.now().plusDays(5).plusHours(2));
        booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "R");
        booking.cancelBooking(); // ensure cancelledAt not null for Map.of usage in controller
        BookingMapper.BookingResponse respObj = BookingMapper.toBookingResponse(booking);
        when(bookingService.bookFlight(any(), anyLong())).thenReturn(respObj);
        when(bookingService.getBookingByReference(anyString(), anyLong())).thenReturn(respObj);
        when(bookingService.cancelBooking(anyString(), anyLong())).thenReturn(respObj);
        BookingRequest req = new BookingRequest();
        req.setFlightId(5L);req.setPassengerName("N");req.setPassengerEmail("n@e.com");req.setSeatsRequested(1);
        var bookResp = controller.bookFlight(req, 2L);
        assertTrue(((Map)bookResp.getBody()).containsKey("bookingReference"));
        var getResp = controller.getBookingDetails(respObj.getBookingReference(), 2L);
        assertEquals(respObj.getBookingReference(), ((BookingMapper.BookingResponse)getResp.getBody()).getBookingReference());
        var cancelResp = controller.cancelBooking(respObj.getBookingReference(), 2L);
        assertEquals(200, cancelResp.getStatusCode().value());
    }

    @Test
    void health() { assertEquals("UP", controller.healthCheck().getBody().get("status")); }
}
