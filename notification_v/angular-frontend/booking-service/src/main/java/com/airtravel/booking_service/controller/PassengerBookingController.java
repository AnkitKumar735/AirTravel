package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.repository.BookingRepository;
import com.airtravel.booking_service.service.BookingService;
import com.airtravel.booking_service.service.PaymentService;
import com.airtravel.booking_service.dto.BookingRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Passenger Booking Controller for Epic 4 - Features 4.2 & 4.3
 * Handles booking, cancellation, payment, and booking history
 */
@RestController
@RequestMapping("/api/passenger/bookings")
@Tag(name = "Passenger Booking", description = "Booking APIs for passengers")
public class PassengerBookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ProvisionalBookingStore provisionalBookingStore;

    /**
     * Feature 4.2 - Story 4.2.1: Book tickets
     */
    @PostMapping("/book")
    @Operation(summary = "Start booking (provisional)",
               description = "Create a provisional booking; seats & payment processed later")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> bookFlight(@Valid @RequestBody BookingRequest request) {
        try {
            Long userId = getCurrentUserId();
            Map<String, String> validation = validateBookingRequest(request);
            if (!validation.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Validation failed",
                    "errors", validation
                ));
            }
            // Build (do NOT persist) provisional booking
            Booking provisional = bookingService.buildBooking(userId, request);
            provisionalBookingStore.put(provisional);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Provisional booking created. Proceed to payment to confirm and reserve seats.");
            response.put("provisionalId", provisional.getBookingReference()); // use generated reference as key
            response.put("bookingPreview", createBookingResponse(provisional));
            response.put("paymentRequired", true);
            response.put("nextStep", "payment");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Booking failed: " + e.getMessage()
            ));
        }
    }

    // New endpoint: pay for provisional booking (persist + confirm seats only on success)
    @PostMapping("/provisional/{provisionalId}/payment")
    @Operation(summary = "Pay & confirm provisional booking",
               description = "Process payment, then persist booking and confirm seats")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> payProvisional(
            @PathVariable String provisionalId,
            @Valid @RequestBody PaymentRequest request) {
        try {
            Long userId = getCurrentUserId();
            Booking provisional = provisionalBookingStore.get(provisionalId);
            if (provisional == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", "Provisional booking not found or already finalized"
                ));
            }
            if (!provisional.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }

            boolean paymentSuccess = paymentService.processPayment(provisional, request);
            if (!paymentSuccess) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Payment failed",
                    "paymentStatus", "FAILED"
                ));
            }

            // Persist booking now (still PENDING_PAYMENT internally until confirmPayment call)
            Booking saved = bookingRepository.save(provisional);
            // Confirm payment -> sets CONFIRMED bookingStatus & COMPLETED paymentStatus
            saved.confirmPayment(request.getPaymentMethod(), request.getPaymentReference());
            // Reserve seats only after payment success
            bookingService.confirmFlightBooking(saved);
            bookingRepository.save(saved);
            provisionalBookingStore.remove(provisionalId);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Booking confirmed and seats reserved",
                "booking", createBookingResponse(saved),
                "paymentStatus", "COMPLETED"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Payment processing error: " + e.getMessage()
            ));
        }
    }

    /**
     * Process payment for booking
     */
    @PostMapping("/{bookingId}/payment")
    @Operation(summary = "Process payment",
               description = "Process payment for a pending booking")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> processPayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody PaymentRequest request) {
        try {
            Long userId = getCurrentUserId();
            Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
            if (!booking.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }
            boolean paymentSuccess = paymentService.processPayment(booking, request);
            if (paymentSuccess) {
                booking.confirmPayment(request.getPaymentMethod(), request.getPaymentReference());
                // Now confirm seats (seat reservation happens only after successful payment)
                bookingService.confirmFlightBooking(booking);
                bookingRepository.save(booking);
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment processed & seats confirmed",
                    "booking", createBookingResponse(booking),
                    "paymentStatus", "COMPLETED"
                ));
            } else {
                booking.failPayment();
                bookingRepository.save(booking);
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Payment processing failed",
                    "paymentStatus", "FAILED"
                ));
            }

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Payment processing error: " + e.getMessage()
            ));
        }
    }

    /**
     * Feature 4.2 - Story 4.2.2: Cancel tickets
     */
    @PostMapping("/{bookingId}/cancel")
    @Operation(summary = "Cancel booking",
               description = "Cancel a confirmed booking")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> cancelBooking(@PathVariable Long bookingId) {
        try {
            Long userId = getCurrentUserId();

            Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

            // Verify booking belongs to current user
            if (!booking.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }

            // Check if booking can be cancelled
            if (!booking.canBeCancelled()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Booking cannot be cancelled. Cancellation is only allowed 24 hours before departure."
                ));
            }

            // Cancel booking
            bookingService.cancelBooking(booking);

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Booking cancelled successfully",
                "booking", createBookingResponse(booking),
                "refundStatus", booking.getPaymentStatus().toString()
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Cancellation failed: " + e.getMessage()
            ));
        }
    }

    /**
     * Feature 4.3 - Story 4.3.1: View booking history
     */
    @GetMapping("/history")
    @Operation(summary = "Get booking history",
               description = "Get passenger's booking history with pagination")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> getBookingHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "bookingDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status) {
        try {
            Long userId = getCurrentUserId();

            Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Booking> bookingsPage;
            if (status != null && !status.isEmpty()) {
                Booking.BookingStatus bookingStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
                bookingsPage = bookingRepository.findByUserIdAndBookingStatus(userId, bookingStatus, pageable);
            } else {
                bookingsPage = bookingRepository.findByUserId(userId, pageable);
            }

            List<Map<String, Object>> bookingList = bookingsPage.getContent().stream()
                .map(this::createBookingHistoryResponse)
                .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bookings", bookingList);
            response.put("totalElements", bookingsPage.getTotalElements());
            response.put("totalPages", bookingsPage.getTotalPages());
            response.put("currentPage", page);
            response.put("size", size);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Error retrieving booking history: " + e.getMessage()
            ));
        }
    }

    /**
     * Get specific booking details
     */
    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking details",
               description = "Get detailed information about a specific booking")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> getBookingDetails(@PathVariable Long bookingId) {
        try {
            Long userId = getCurrentUserId();

            Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

            // Verify booking belongs to current user
            if (!booking.getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "message", "Access denied"
                ));
            }

            return ResponseEntity.ok(Map.of(
                "success", true,
                "booking", createDetailedBookingResponse(booking)
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get booking statistics for the user
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get booking statistics",
               description = "Get passenger's booking statistics")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> getBookingStatistics() {
        try {
            Long userId = getCurrentUserId();

            long totalBookings = bookingRepository.countByUserId(userId);
            long confirmedBookings = bookingRepository.countByUserIdAndBookingStatus(userId, Booking.BookingStatus.CONFIRMED);
            long cancelledBookings = bookingRepository.countByUserIdAndBookingStatus(userId, Booking.BookingStatus.CANCELLED);

            BigDecimal totalSpent = bookingRepository.getTotalAmountSpentByUser(userId);
            if (totalSpent == null) totalSpent = BigDecimal.ZERO;

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalBookings", totalBookings);
            stats.put("confirmedBookings", confirmedBookings);
            stats.put("cancelledBookings", cancelledBookings);
            stats.put("totalAmountSpent", totalSpent);
            stats.put("memberSince", bookingRepository.getFirstBookingDate(userId));

            return ResponseEntity.ok(Map.of(
                "success", true,
                "statistics", stats
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    // Helper methods
    private Long getCurrentUserId() {
        // Extract user ID from JWT token in security context
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken) {
            var userAuth = (com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken) authentication;
            return userAuth.getUserId();
        }

        throw new RuntimeException("User not authenticated or invalid authentication token");
    }

    private Map<String, String> validateBookingRequest(BookingRequest request) {
        Map<String, String> errors = new HashMap<>();

        if (request.getFlightId() == null) {
            errors.put("flightId", "Flight ID is required");
        }
        if (request.getSeatsBooked() == null || request.getSeatsBooked() <= 0) {
            errors.put("seatsBooked", "Valid number of seats is required");
        }
        if (request.getPassengerName() == null || request.getPassengerName().trim().isEmpty()) {
            errors.put("passengerName", "Passenger name is required");
        }
        if (request.getPassengerEmail() == null || !request.getPassengerEmail().contains("@")) {
            errors.put("passengerEmail", "Valid email is required");
        }

        return errors;
    }

    private Map<String, Object> createBookingResponse(Booking booking) {
        Map<String, Object> response = new HashMap<>();
        response.put("bookingId", booking.getBookingId());
        response.put("bookingReference", booking.getBookingReference());
        response.put("flightId", booking.getFlightId());
        response.put("passengerName", booking.getPassengerName());
        response.put("seatsBooked", booking.getSeatsBooked());
        response.put("travelClass", booking.getTravelClass().getDisplayName());
        response.put("totalAmount", booking.getTotalAmount());
        response.put("bookingStatus", booking.getBookingStatus());
        response.put("paymentStatus", booking.getPaymentStatus());
        response.put("bookingDate", booking.getBookingDate());

        return response;
    }

    private Map<String, Object> createBookingHistoryResponse(Booking booking) {
        Map<String, Object> response = createBookingResponse(booking);

        // Add flight details if available
        if (booking.getFlightNumber() != null) {
            response.put("flightDetails", Map.of(
                "flightNumber", booking.getFlightNumber(),
                "route", booking.getOriginCity() + " → " + booking.getDestinationCity(),
                "departureTime", booking.getDepartureTime(),
                "arrivalTime", booking.getArrivalTime()
            ));
        }

        response.put("canCancel", booking.canBeCancelled());

        return response;
    }

    private Map<String, Object> createDetailedBookingResponse(Booking booking) {
        Map<String, Object> response = createBookingHistoryResponse(booking);

        // Add payment details
        if (booking.getPaymentMethod() != null) {
            response.put("paymentDetails", Map.of(
                "method", booking.getPaymentMethod().getDisplayName(),
                "reference", booking.getPaymentReference() != null ? booking.getPaymentReference() : "N/A",
                "completedAt", booking.getPaymentCompletedAt()
            ));
        }

        // Add cancellation details if cancelled
        if (booking.getCancelledAt() != null) {
            response.put("cancellationDetails", Map.of(
                "cancelledAt", booking.getCancelledAt(),
                "refundStatus", booking.getPaymentStatus()
            ));
        }

        return response;
    }

    // Inner classes for request DTOs

    public static class PaymentRequest {
        private Booking.PaymentMethod paymentMethod;
        private String cardNumber;
        private String expiryDate;
        private String cvv;
        private String cardHolderName;
        private String upiId;
        private String paymentReference;

        // Getters and setters
        public Booking.PaymentMethod getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(Booking.PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

        public String getCardNumber() { return cardNumber; }
        public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

        public String getExpiryDate() { return expiryDate; }
        public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

        public String getCvv() { return cvv; }
        public void setCvv(String cvv) { this.cvv = cvv; }

        public String getCardHolderName() { return cardHolderName; }
        public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

        public String getUpiId() { return upiId; }
        public void setUpiId(String upiId) { this.upiId = upiId; }

        public String getPaymentReference() { return paymentReference; }
        public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    }
}
