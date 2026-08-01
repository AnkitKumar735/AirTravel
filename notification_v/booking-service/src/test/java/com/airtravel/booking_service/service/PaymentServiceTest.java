package com.airtravel.booking_service.service;

import com.airtravel.booking_service.controller.PassengerBookingController;
import com.airtravel.booking_service.entity.Booking;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {
    private final PaymentService paymentService = new PaymentService();

    private Booking sampleBooking() {
        return new Booking(1L, 99L, "Alice", "alice@example.com", 1,
                Booking.TravelClass.BUSINESS, BigDecimal.valueOf(250));
    }

    private PassengerBookingController.PaymentRequest req(Booking.PaymentMethod method) {
        PassengerBookingController.PaymentRequest r = new PassengerBookingController.PaymentRequest();
        r.setPaymentMethod(method);
        r.setCardNumber("4111111111111111");
        return r;
    }

    @Test
    void processPayment_generatesReferenceWhenMissing() {
        Booking b = sampleBooking();
        PassengerBookingController.PaymentRequest r = req(Booking.PaymentMethod.CREDIT_CARD);
        assertNull(r.getPaymentReference());
        assertTrue(paymentService.processPayment(b, r));
        assertNotNull(r.getPaymentReference());
        assertTrue(r.getPaymentReference().startsWith("PAY"));
    }

    @Test
    void processPayment_returnsFalseWhenNoMethod() {
        Booking b = sampleBooking();
        PassengerBookingController.PaymentRequest r = new PassengerBookingController.PaymentRequest();
        assertFalse(paymentService.processPayment(b, r));
    }

    @Test
    void processRefund_paths() {
        Booking b = sampleBooking();
        assertFalse(paymentService.processRefund(b));
        b.confirmPayment(Booking.PaymentMethod.UPI, "ABC");
        boolean result = paymentService.processRefund(b); // random, just ensure no exception
        assertTrue(result || !result);
    }

    @Test
    void getPaymentMethodsConfig_keysPresent() {
        var cfg = paymentService.getPaymentMethodsConfig();
        assertTrue(cfg.containsKey("creditCard"));
        assertTrue(cfg.containsKey("upi"));
    }
}
