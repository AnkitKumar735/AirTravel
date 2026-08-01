package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.service.FlightSeatServiceInterface;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Flight Seat Management Controller for Epic 4
 * Handles seat booking and release operations for booking service integration
 */
@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flight Seat Management", description = "Seat management APIs for booking integration")
public class FlightSeatController {

    @Autowired
    private FlightSeatServiceInterface flightSeatService;

    /**
     * Book seats for a specific travel class
     */
    @PostMapping("/{flightId}/book-seats")
    @Operation(summary = "Book seats", description = "Book seats for a specific travel class")
    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER')")
    public ResponseEntity<Map<String, Object>> bookSeats(
            @PathVariable Long flightId,
            @RequestBody Map<String, Object> request) {

        String travelClassStr = (String) request.get("travelClass");
        Integer seatsToBook = (Integer) request.get("seatsToBook");

        Map<String, Object> result = flightSeatService.bookSeats(flightId, travelClassStr, seatsToBook);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Release seats for a specific travel class (for cancellations)
     */
    @PostMapping("/{flightId}/release-seats")
    @Operation(summary = "Release seats", description = "Release seats for a specific travel class")
    @PreAuthorize("hasAnyRole('ADMIN', 'PASSENGER')")
    public ResponseEntity<Map<String, Object>> releaseSeats(
            @PathVariable Long flightId,
            @RequestBody Map<String, Object> request) {

        String travelClassStr = (String) request.get("travelClass");
        Integer seatsToRelease = (Integer) request.get("seatsToRelease");

        Map<String, Object> result = flightSeatService.releaseSeats(flightId, travelClassStr, seatsToRelease);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Get detailed flight information for booking service
     */
    @GetMapping("/{flightId}/details")
    @Operation(summary = "Get flight details", description = "Get detailed flight information for booking")
    public ResponseEntity<Map<String, Object>> getFlightDetailsForBooking(@PathVariable Long flightId) {
        Map<String, Object> result = flightSeatService.getFlightDetailsForBooking(flightId);

        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * Check seat availability for a specific travel class
     */
    @GetMapping("/{flightId}/availability")
    @Operation(summary = "Check seat availability", description = "Check seat availability for a specific travel class")
    public ResponseEntity<Map<String, Object>> checkSeatAvailability(
            @PathVariable Long flightId,
            @RequestParam String travelClass,
            @RequestParam Integer seatsNeeded) {

        boolean available = flightSeatService.checkSeatAvailability(flightId, travelClass, seatsNeeded);
        int availableSeats = flightSeatService.getAvailableSeatsForClass(flightId, travelClass);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "flightId", flightId,
                "travelClass", travelClass,
                "seatsNeeded", seatsNeeded,
                "available", available,
                "availableSeats", availableSeats
        ));
    }
}
