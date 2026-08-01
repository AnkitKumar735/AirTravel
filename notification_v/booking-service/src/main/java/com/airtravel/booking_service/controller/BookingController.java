package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.mapper.BookingMapper;
import com.airtravel.booking_service.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Booking Controller for Passenger Operations
 */
@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking Management", description = "Passenger booking operations")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /**
     * Search flights for passengers
     */
    @GetMapping("/search/flights")
    @Operation(summary = "Search flights", description = "Search available flights")
    public ResponseEntity<List<Map<String, Object>>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String departureDate) {

        List<Map<String, Object>> flights = bookingService.searchFlights(origin, destination, departureDate);
        return ResponseEntity.ok(flights);
    }

    /**
     * Get available destinations
     */
    @GetMapping("/destinations")
    @Operation(summary = "Get destinations", description = "Get available destination cities")
    public ResponseEntity<List<String>> getAvailableDestinations() {
        List<String> destinations = bookingService.getAvailableDestinations();
        return ResponseEntity.ok(destinations);
    }

    /**
     * Get available origins
     */
    @GetMapping("/origins")
    @Operation(summary = "Get origins", description = "Get available origin cities")
    public ResponseEntity<List<String>> getAvailableOrigins() {
        List<String> origins = bookingService.getAvailableOrigins();
        return ResponseEntity.ok(origins);
    }

    /**
     * Book flight ticket (Passenger only)
     */
    @PostMapping
    @Operation(summary = "Book flight", description = "Book a flight ticket")
    public ResponseEntity<?> bookFlight(@Valid @RequestBody BookingRequest request,
                                       @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            Long passengerId = userId != null ? userId : 2L; // Default for testing
            BookingMapper.BookingResponse booking = bookingService.bookFlight(request, passengerId);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Flight booked successfully",
                "bookingReference", booking.getBookingReference(),
                "totalAmount", booking.getTotalAmount(),
                "booking", booking
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get booking details
     */
    @GetMapping("/{bookingReference}")
    @Operation(summary = "Get booking details", description = "Get booking details by reference")
    public ResponseEntity<?> getBookingDetails(@PathVariable String bookingReference,
                                             @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            Long passengerId = userId != null ? userId : 2L;
            BookingMapper.BookingResponse booking = bookingService.getBookingByReference(bookingReference, passengerId);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Cancel booking
     */
    @PutMapping("/{bookingReference}/cancel")
    @Operation(summary = "Cancel booking", description = "Cancel existing booking")
    public ResponseEntity<?> cancelBooking(@PathVariable String bookingReference,
                                         @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            Long passengerId = userId != null ? userId : 2L;
            BookingMapper.BookingResponse cancelledBooking = bookingService.cancelBooking(bookingReference, passengerId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Booking cancelled successfully",
                "bookingReference", cancelledBooking.getBookingReference(),
                "cancelledAt", cancelledBooking.getCancelledAt(),
                "booking", cancelledBooking
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get booking history
     */
    @GetMapping("/history")
    @Operation(summary = "Get booking history", description = "Get user's booking history")
    public ResponseEntity<List<BookingMapper.BookingHistoryResponse>> getBookingHistory(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        Long passengerId = userId != null ? userId : 2L;
        List<BookingMapper.BookingHistoryResponse> bookings = bookingService.getPassengerBookingHistory(passengerId);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if booking service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Booking Service",
            "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Admin: Get all bookings for a specific flight
     */
    @GetMapping("/admin/flight/{flightId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin - Flight bookings", description = "Get all bookings for a flight (admin only)")
    public ResponseEntity<?> getAllBookingsForFlight(@PathVariable Long flightId) {
        try {
            var bookings = bookingService.getBookingsByFlightForAdmin(flightId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "flightId", flightId,
                "count", bookings.size(),
                "bookings", bookings
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
}
