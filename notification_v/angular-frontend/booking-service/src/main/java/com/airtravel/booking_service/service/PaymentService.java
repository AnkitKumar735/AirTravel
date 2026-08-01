package com.airtravel.booking_service.service;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.controller.PassengerBookingController.PaymentRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Payment Service for Epic 4 - Basic Payment Processing
 * Simulates payment gateway integration for Card and UPI payments
 */
@Service
public class PaymentService {

    /**
     * Process payment for a booking
     * This is a basic implementation that simulates payment processing
     * In a real application, this would integrate with actual payment gateways
     */
    public boolean processPayment(Booking booking, PaymentRequest paymentRequest) {
        try {
            // Minimal validation: require a payment method only
            if (paymentRequest.getPaymentMethod() == null) {
                return false;
            }
            // Auto-generate reference if missing
            if (paymentRequest.getPaymentReference() == null || paymentRequest.getPaymentReference().isBlank()) {
                paymentRequest.setPaymentReference(generatePaymentReference());
            }
            // Always succeed for now (simulation); real gateway integration would replace this
            return true;
        } catch (Exception e) {
            System.err.println("Payment processing error: " + e.getMessage());
            return false;
        }
    }

    private boolean validatePaymentRequest(PaymentRequest request) {
        // Deprecated strict validation replaced by lightweight check in processPayment
        return request.getPaymentMethod() != null;
    }

    private boolean validateCardDetails(PaymentRequest request) { return true; }
    private boolean validateUpiDetails(PaymentRequest request) { return true; }

    private boolean processCreditCardPayment(PaymentRequest request, Booking booking) {
        // Simulate credit card processing
        System.out.println("Processing credit card payment for booking: " + booking.getBookingReference());
        System.out.println("Card ending in: ****" + request.getCardNumber().substring(Math.max(0, request.getCardNumber().length() - 4)));
        System.out.println("Amount: $" + booking.getTotalAmount());

        // Simulate 95% success rate
        boolean success = ThreadLocalRandom.current().nextDouble() < 0.95;

        if (success) {
            System.out.println("Credit card payment successful");
        } else {
            System.out.println("Credit card payment failed - insufficient funds or invalid card");
        }

        return success;
    }

    private boolean processUpiPayment(PaymentRequest request, Booking booking) {
        // Simulate UPI processing
        System.out.println("Processing UPI payment for booking: " + booking.getBookingReference());
        System.out.println("UPI ID: " + request.getUpiId());
        System.out.println("Amount: $" + booking.getTotalAmount());

        // Simulate 90% success rate for UPI
        boolean success = ThreadLocalRandom.current().nextDouble() < 0.90;

        if (success) {
            System.out.println("UPI payment successful");
        } else {
            System.out.println("UPI payment failed - transaction declined");
        }

        return success;
    }

    private boolean processNetBankingPayment(PaymentRequest request, Booking booking) {
        // Simulate net banking processing
        System.out.println("Processing net banking payment for booking: " + booking.getBookingReference());
        System.out.println("Amount: $" + booking.getTotalAmount());

        // Simulate 85% success rate
        boolean success = ThreadLocalRandom.current().nextDouble() < 0.85;

        if (success) {
            System.out.println("Net banking payment successful");
        } else {
            System.out.println("Net banking payment failed - session timeout or bank error");
        }

        return success;
    }

    private boolean processDigitalWalletPayment(PaymentRequest request, Booking booking) {
        // Simulate digital wallet processing
        System.out.println("Processing digital wallet payment for booking: " + booking.getBookingReference());
        System.out.println("Amount: $" + booking.getTotalAmount());

        // Simulate 92% success rate
        boolean success = ThreadLocalRandom.current().nextDouble() < 0.92;

        if (success) {
            System.out.println("Digital wallet payment successful");
        } else {
            System.out.println("Digital wallet payment failed - insufficient wallet balance");
        }

        return success;
    }

    private String generatePaymentReference() {
        return "PAY" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10).toUpperCase();
    }

    /**
     * Simulate refund processing for cancelled bookings
     */
    public boolean processRefund(Booking booking) {
        try {
            if (booking.getPaymentMethod() == null) {
                return false;
            }

            System.out.println("Processing refund for booking: " + booking.getBookingReference());
            System.out.println("Original payment method: " + booking.getPaymentMethod().getDisplayName());
            System.out.println("Refund amount: $" + booking.getTotalAmount());

            // Simulate refund processing - typically 98% success rate
            boolean success = ThreadLocalRandom.current().nextDouble() < 0.98;

            if (success) {
                System.out.println("Refund processed successfully");
            } else {
                System.out.println("Refund processing failed - will retry later");
            }

            return success;

        } catch (Exception e) {
            System.err.println("Refund processing error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get payment methods configuration
     */
    public java.util.Map<String, Object> getPaymentMethodsConfig() {
        return java.util.Map.of(
            "creditCard", java.util.Map.of(
                "enabled", true,
                "displayName", "Credit Card",
                "description", "Visa, MasterCard, American Express",
                "processingFee", 0.0
            ),
            "debitCard", java.util.Map.of(
                "enabled", true,
                "displayName", "Debit Card",
                "description", "Bank debit cards",
                "processingFee", 0.0
            ),
            "upi", java.util.Map.of(
                "enabled", true,
                "displayName", "UPI",
                "description", "PhonePe, Google Pay, Paytm",
                "processingFee", 0.0
            ),
            "netBanking", java.util.Map.of(
                "enabled", true,
                "displayName", "Net Banking",
                "description", "All major banks supported",
                "processingFee", 0.0
            ),
            "digitalWallet", java.util.Map.of(
                "enabled", true,
                "displayName", "Digital Wallet",
                "description", "Paytm, PhonePe Wallet",
                "processingFee", 0.0
            )
        );
    }
}
