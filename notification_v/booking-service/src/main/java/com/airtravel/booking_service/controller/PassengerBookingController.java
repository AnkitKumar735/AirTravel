package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.repository.BookingRepository;
import com.airtravel.booking_service.service.BookingService;
import com.airtravel.booking_service.service.PaymentService;
import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.notification.NotificationService;
import com.airtravel.booking_service.notification.Notification;
import com.airtravel.booking_service.service.JwtService;
import com.airtravel.booking_service.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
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

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TicketService ticketService;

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

            // Defensive page/size bounds
            if (page < 0) page = 0;
            if (size <= 0 || size > 100) size = 10;

            // Allow-listed sortable fields to prevent invalid property errors
            java.util.Set<String> allowedSort = java.util.Set.of(
                    "bookingDate", "totalAmount", "bookingStatus", "paymentStatus", "departureTime");
            if (!allowedSort.contains(sortBy)) {
                System.out.println("[BookingHistory] Invalid sortBy=" + sortBy + ", falling back to bookingDate");
                sortBy = "bookingDate";
            }

            Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Booking> bookingsPage;
            if (status != null && !status.isEmpty()) {
                try {
                    Booking.BookingStatus bookingStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
                    bookingsPage = bookingRepository.findByUserIdAndBookingStatus(userId, bookingStatus, pageable);
                } catch (IllegalArgumentException iae) {
                    System.out.println("[BookingHistory] Invalid status parameter '" + status + "', ignoring.");
                    bookingsPage = bookingRepository.findByUserId(userId, pageable);
                }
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
            response.put("sortBy", sortBy);
            response.put("sortDir", sortDir);
            if (page == 0) {
                // Build recent notifications safely (Map.of rejects nulls)
                var recent = notificationService.findRecentForUser(userId, 20).stream().map(n -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("type", n.getType() != null ? n.getType().name() : null);
                    m.put("title", n.getTitle());
                    m.put("message", n.getMessage());
                    if (n.getFlightId() != null) m.put("flightId", n.getFlightId());
                    if (n.getBookingId() != null) m.put("bookingId", n.getBookingId());
                    m.put("createdAt", n.getCreatedAt());
                    return m;
                }).toList();
                response.put("recentNotifications", recent);
            }
            return ResponseEntity.ok(response);

        } catch (RuntimeException re) {
            String msg = re.getMessage();
            if (msg != null && msg.contains("User not authenticated")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "success", false,
                        "message", msg
                ));
            }
            System.err.println("[BookingHistory] Runtime error: " + msg);
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Error retrieving booking history: " + msg
            ));
        } catch (Exception e) {
            System.err.println("[BookingHistory] Unexpected error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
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

            var recent = notificationService.findRecentForUser(userId, 10).stream().map(n -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("type", n.getType() != null ? n.getType().name() : null);
                    m.put("title", n.getTitle());
                    m.put("message", n.getMessage());
                    if (n.getFlightId() != null) m.put("flightId", n.getFlightId());
                    if (n.getBookingId() != null) m.put("bookingId", n.getBookingId());
                    m.put("createdAt", n.getCreatedAt());
                    return m;
            }).toList();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "statistics", stats,
                "recentNotifications", recent
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/notifications/recent")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> getRecentNotifications(@RequestParam(defaultValue = "20") int limit) {
        try {
            Long userId = getCurrentUserId();
            if (limit <= 0 || limit > 100) limit = 20;
            var recent = notificationService.findRecentForUser(userId, limit).stream().map(n -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", n.getId());
                    m.put("type", n.getType() != null ? n.getType().name() : null);
                    m.put("title", n.getTitle());
                    m.put("message", n.getMessage());
                    if (n.getFlightId() != null) m.put("flightId", n.getFlightId());
                    if (n.getBookingId() != null) m.put("bookingId", n.getBookingId());
                    m.put("createdAt", n.getCreatedAt());
                    return m;
            }).toList();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "count", recent.size(),
                    "notifications", recent
            ));
        } catch (RuntimeException re) {
            String msg = re.getMessage();
            if (msg != null && msg.contains("User not authenticated")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "success", false,
                        "message", msg
                ));
            }
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", msg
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
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof com.airtravel.booking_service.config.JwtAuthenticationFilter.UserAuthenticationToken token) {
            return token.getUserId();
        }
        // Fallback parse direct JWT (handles rare filter miss cases)
        try {
            var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                String auth = req.getHeader("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    Long uid = jwtService.extractUserId(auth.substring(7));
                    if (uid != null) return uid;
                }
            }
        } catch (Exception ignored) {}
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
        response.put("userId", booking.getUserId());
        response.put("flightId", booking.getFlightId());
        response.put("passengerName", booking.getPassengerName());
        response.put("passengerEmail", booking.getPassengerEmail());
        if (booking.getPassengerPhone() != null) response.put("passengerPhone", booking.getPassengerPhone());
        response.put("seatsBooked", booking.getSeatsBooked());
        // NEW multi-passenger fields
        int passengerCount = (booking.getPassengers()!=null && !booking.getPassengers().isEmpty()) ? booking.getPassengers().size() : booking.getSeatsBooked();
        response.put("passengerCount", passengerCount);
        if (booking.getPassengers()!=null && !booking.getPassengers().isEmpty()) {
            var pax = new java.util.ArrayList<Map<String,Object>>();
            for (var bp : booking.getPassengers()) {
                Map<String,Object> m = new HashMap<>();
                m.put("name", bp.getName());
                m.put("email", bp.getEmail());
                if (bp.getPhone()!=null) m.put("phone", bp.getPhone());
                if (bp.getSeatIndex()!=null) m.put("seatIndex", bp.getSeatIndex());
                pax.add(m);
            }
            response.put("passengers", pax);
        }
        if (booking.getTravelClass() != null) {
            response.put("travelClass", booking.getTravelClass().name());
            response.put("travelClassDisplay", booking.getTravelClass().getDisplayName());
        }
        if (booking.getUnitPrice() != null) response.put("unitPrice", booking.getUnitPrice());
        response.put("totalAmount", booking.getTotalAmount());
        // Added transparent pricing components
        response.put("convenienceFee", booking.getConvenienceFee());
        response.put("gstAmount", booking.getGstAmount());
        response.put("bookingStatus", booking.getBookingStatus());
        response.put("paymentStatus", booking.getPaymentStatus());
        response.put("bookingDate", booking.getBookingDate());
        if (booking.getCancelledAt() != null) response.put("cancelledAt", booking.getCancelledAt());
        if (booking.getPaymentReference() != null) response.put("paymentReference", booking.getPaymentReference());
        if (booking.getPaymentMethod() != null) response.put("paymentMethod", booking.getPaymentMethod());
        if (booking.getPaymentCompletedAt() != null) response.put("paymentCompletedAt", booking.getPaymentCompletedAt());
        return response;
    }

    private Map<String, Object> createBookingHistoryResponse(Booking booking) {
        Map<String, Object> response = createBookingResponse(booking);

        // Add flight details if available (avoid Map.of null value NPE)
        if (booking.getFlightNumber() != null) {
            Map<String, Object> flightDetails = new HashMap<>();
            flightDetails.put("flightNumber", booking.getFlightNumber());
            String origin = booking.getOriginCity() != null ? booking.getOriginCity() : "?";
            String dest = booking.getDestinationCity() != null ? booking.getDestinationCity() : "?";
            flightDetails.put("route", origin + " → " + dest);
            if (booking.getDepartureTime() != null) flightDetails.put("departureTime", booking.getDepartureTime());
            if (booking.getArrivalTime() != null) flightDetails.put("arrivalTime", booking.getArrivalTime());
            if (booking.getOriginalDepartureTime() != null) flightDetails.put("originalDepartureTime", booking.getOriginalDepartureTime());
            if (booking.getDelayMinutes() != null) flightDetails.put("delayMinutes", booking.getDelayMinutes());
            response.put("flightDetails", flightDetails);
        }

        response.put("canCancel", booking.canBeCancelled());

        return response;
    }

    private Map<String, Object> createDetailedBookingResponse(Booking booking) {
        Map<String, Object> response = createBookingHistoryResponse(booking);

        // Attempt live flight refresh to show updated delay/time info
        try {
            Map<String, Object> liveFlight = bookingService.getFlightDetails(booking.getFlightId());
            if (liveFlight != null) {
                Object dep = liveFlight.get("departureTime");
                Object arr = liveFlight.get("arrivalTime");
                Object orig = liveFlight.get("originalDepartureTime");
                Object delay = liveFlight.get("delayMinutes");
                Map<String, Object> existing = (Map<String, Object>) response.get("flightDetails");
                if (existing != null) {
                    existing = new java.util.HashMap<>(existing); // copy
                    if (dep != null) existing.put("departureTime", dep);
                    if (arr != null) existing.put("arrivalTime", arr);
                    if (orig != null) existing.put("originalDepartureTime", orig);
                    if (delay != null) existing.put("delayMinutes", delay);
                    response.put("flightDetails", existing);
                } else if (booking.getFlightNumber() != null) {
                    Map<String, Object> flightDetails = new HashMap<>();
                    flightDetails.put("flightNumber", booking.getFlightNumber());
                    String origin = booking.getOriginCity() != null ? booking.getOriginCity() : "?";
                    String dest = booking.getDestinationCity() != null ? booking.getDestinationCity() : "?";
                    flightDetails.put("route", origin + " → " + dest);
                    if (dep != null) flightDetails.put("departureTime", dep);
                    if (arr != null) flightDetails.put("arrivalTime", arr);
                    if (orig != null) flightDetails.put("originalDepartureTime", orig);
                    if (delay != null) flightDetails.put("delayMinutes", delay);
                    response.put("flightDetails", flightDetails);
                }
            }
        } catch (Exception ignored) {}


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

    @GetMapping("/{bookingId}/ticket")
    @PreAuthorize("hasRole('PASSENGER')")
    public ResponseEntity<?> downloadTicket(@PathVariable Long bookingId) {
        try {
            Long userId = getCurrentUserId();
            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found"));
            // Initialize passengers collection (multi-passenger) safely
            try { if (booking.getPassengers() != null) booking.getPassengers().size(); } catch (Exception ignored) {}
            if (!booking.getUserId().equals(userId)) {
                System.out.println("[Ticket] User " + userId + " attempted access to booking " + bookingId + " (owner=" + booking.getUserId() + ")");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "success", false,
                        "message", "Access denied for this booking"
                ));
            }
            if (booking.getBookingStatus() != Booking.BookingStatus.CONFIRMED) {
                System.out.println("[Ticket] Booking " + bookingId + " status=" + booking.getBookingStatus() + " not confirmed yet");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                        "success", false,
                        "message", "Booking not confirmed yet. Complete payment before downloading the e-ticket.",
                        "bookingStatus", booking.getBookingStatus().name(),
                        "paymentStatus", booking.getPaymentStatus().name()
                ));
            }
            byte[] pdf = ticketService.generateTicket(booking);
            String filename = "E-Ticket-" + booking.getBookingReference() + ".pdf";
            System.out.println("[Ticket] Generated e-ticket for booking " + bookingId + " (reference=" + booking.getBookingReference() + ") size=" + pdf.length + " bytes");
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentLength(pdf.length)
                    .body(pdf);
        } catch (RuntimeException re) {
            String msg = re.getMessage() != null ? re.getMessage() : "Unable to generate ticket";
            if (msg.contains("User not authenticated")) {
                System.out.println("[Ticket] Auth failure: " + msg);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "success", false,
                        "message", "User not authenticated. Please login again."
                ));
            }
            HttpStatus status = msg.contains("not found") ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
            System.out.println("[Ticket] Error status=" + status + " message=" + msg);
            return ResponseEntity.status(status).body(Map.of(
                    "success", false,
                    "message", msg
            ));
        } catch (Exception e) {
            System.out.println("[Ticket] Unexpected error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "success", false,
                    "message", "Ticket generation failed: " + e.getMessage()
            ));
        }
    }
}
