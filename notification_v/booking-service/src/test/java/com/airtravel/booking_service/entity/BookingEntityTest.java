package com.airtravel.booking_service.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookingEntityTest {
    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking(1L, 10L, "John Doe", "john@example.com", 2,
                Booking.TravelClass.ECONOMY, BigDecimal.valueOf(100));
        booking.updateFlightDetails("FL123", "NYC", "LAX", LocalDateTime.now().plusDays(3), LocalDateTime.now().plusDays(3).plusHours(6));
    }

    @Test
    void testConfirmPayment() {
        booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "PAYREF123");
        assertEquals(Booking.BookingStatus.CONFIRMED, booking.getBookingStatus());
        assertEquals(Booking.PaymentStatus.COMPLETED, booking.getPaymentStatus());
        assertNotNull(booking.getPaymentCompletedAt());
    }

    @Test
    void testFailPayment() {
        booking.failPayment();
        assertEquals(Booking.PaymentStatus.FAILED, booking.getPaymentStatus());
        assertEquals(Booking.BookingStatus.PENDING_PAYMENT, booking.getBookingStatus());
    }

    @Test
    void testCancelBookingSuccessAndRefundFlow() {
        booking.confirmPayment(Booking.PaymentMethod.UPI, "ABC");
        assertTrue(booking.canBeCancelled());
        booking.cancelBooking();
        assertEquals(Booking.BookingStatus.CANCELLED, booking.getBookingStatus());
        assertEquals(Booking.PaymentStatus.REFUND_PENDING, booking.getPaymentStatus());
        assertNotNull(booking.getCancelledAt());
        booking.processRefund();
        assertEquals(Booking.PaymentStatus.REFUNDED, booking.getPaymentStatus());
    }

    @Test
    void testCancelBookingInvalidState() {
        // Initially PENDING_PAYMENT -> cannot cancel
        assertThrows(IllegalStateException.class, () -> booking.cancelBooking());
    }

    @Test
    void testCanBeCancelledFalseWithin24h() {
        booking.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "REF");
        booking.updateFlightDetails("FL1", "A", "B", LocalDateTime.now().plusHours(10), LocalDateTime.now().plusHours(15));
        assertFalse(booking.canBeCancelled());
    }

    @Test
    void testUpdateFlightDetailsWithDelay() {
        booking.updateFlightDetails("FLX", "C", "D", LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(2).plusHours(5), LocalDateTime.now().plusDays(2), 60);
        assertEquals("FLX", booking.getFlightNumber());
        assertEquals(60, booking.getDelayMinutes());
    }

    @Test
    void testReferenceGenerated() throws Exception {
        // bookingReference generated in constructor via private method; ensure length 10
        assertNotNull(booking.getBookingReference());
        assertEquals(10, booking.getBookingReference().length());
        // call private generateBookingReference via reflection to cover it
        Method m = Booking.class.getDeclaredMethod("generateBookingReference");
        m.setAccessible(true);
        m.invoke(booking);
        assertEquals(10, booking.getBookingReference().length());
    }
}

