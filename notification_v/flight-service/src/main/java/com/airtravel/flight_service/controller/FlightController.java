package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.service.FlightManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Flight Management Controller for Epic 2 - Complete Flight Operations
 */
@RestController
@RequestMapping("/api/flights")
@Tag(name = "Flight Management", description = "Epic 2: Flight Management APIs for Admin")
public class FlightController {

    @Autowired
    private FlightManagementService flightManagementService;

    /**
     * Story 2.1.1: Create new flight (Admin only)
     */
    @PostMapping
    @Operation(summary = "Create flight", description = "Admin-only: Create a new flight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createFlight(@Valid @RequestBody FlightRequest request,
                                        @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            // Custom datetime validation
            validateFlightTimes(request);

            Long adminId = userId != null ? userId : 1L; // Default for testing
            FlightResponse response = flightManagementService.createFlight(request, adminId);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Flight created successfully",
                "flight", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "VALIDATION_ERROR"
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "BUSINESS_RULE_VIOLATION"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "GENERAL_ERROR"
            ));
        }
    }

    /**
     * Get all flights (Public read access)
     */
    @GetMapping
    @Operation(summary = "Get all flights", description = "Get list of all flights")
    public ResponseEntity<List<FlightResponse>> getAllFlights() {
        List<FlightResponse> flights = flightManagementService.getAllFlights();
        return ResponseEntity.ok(flights);
    }

    /**
     * Get flight by ID (Public read access)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get flight details", description = "Get flight details by ID")
    public ResponseEntity<?> getFlightById(@PathVariable Long id) {
        try {
            FlightResponse flight = flightManagementService.getFlightById(id);
            return ResponseEntity.ok(flight);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Story 2.1.1: Update flight (Admin only)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update flight", description = "Admin-only: Update flight details")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateFlight(@PathVariable Long id,
                                        @Valid @RequestBody FlightRequest request,
                                        @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            // Additional validation for flight updates
            validateFlightTimes(request);

            FlightResponse response = flightManagementService.updateFlight(id, request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Flight updated successfully",
                "flight", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "VALIDATION_ERROR"
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "BUSINESS_RULE_VIOLATION"
            ));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "GENERAL_ERROR"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage(),
                "error", "GENERAL_ERROR"
            ));
        }
    }

    /**
     * Story 2.1.1: Delete flight (Admin only)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete flight", description = "Admin-only: Delete flight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFlight(@PathVariable Long id) {
        try {
            flightManagementService.deleteFlight(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Flight deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Story 2.3.1: Update flight status (Admin only)
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update flight status", description = "Admin-only: Update flight status and notify passengers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateFlightStatus(@PathVariable Long id,
                                              @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            FlightResponse response = flightManagementService.updateFlightStatus(id, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Flight status updated successfully",
                "flight", response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * NEW: Cancel flight with bookings (Admin only)
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel flight with bookings", description = "Admin-only: Cancel flight that has existing bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cancelFlightWithBookings(@PathVariable Long id,
                                                     @RequestBody(required = false) Map<String, String> request) {
        try {
            String reason = (request != null) ? request.getOrDefault("reason", "Flight cancelled by admin") : "Flight cancelled by admin";
            FlightResponse response = flightManagementService.cancelFlightWithBookings(id, reason);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Flight cancelled successfully",
                "reason", reason,
                "flight", response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Story 2.2.1: Assign aircraft to flight (Admin only)
     */
    @PutMapping("/{id}/aircraft/{aircraftId}")
    @Operation(summary = "Assign aircraft to flight", description = "Admin-only: Assign aircraft to flight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignAircraftToFlight(@PathVariable Long id,
                                                   @PathVariable Long aircraftId) {
        try {
            FlightResponse response = flightManagementService.assignAircraftToFlight(id, aircraftId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Aircraft assigned successfully",
                "flight", response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Story 2.2.1: Assign crew to flight (Admin only)
     */
    @PutMapping("/{id}/crew/{crewId}")
    @Operation(summary = "Assign crew to flight", description = "Admin-only: Assign crew member to flight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignCrewToFlight(@PathVariable Long id,
                                               @PathVariable Long crewId) {
        try {
            FlightResponse response = flightManagementService.assignCrewToFlight(id, crewId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Crew assigned successfully",
                "flight", response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Story 2.2.1: Assign route to flight (Admin only)
     */
    @PutMapping("/{id}/route/{routeId}")
    @Operation(summary = "Assign route to flight", description = "Admin-only: Assign route to flight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRouteToFlight(@PathVariable Long id,
                                                @PathVariable Long routeId) {
        try {
            FlightResponse response = flightManagementService.assignRouteToFlight(id, routeId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Route assigned successfully",
                "flight", response
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Flight search for passengers (Public access)
     */
    @GetMapping("/search")
    @Operation(summary = "Search flights", description = "Search available flights by origin, destination, and date")
    public ResponseEntity<List<FlightResponse>> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam(required = false) String departureDate) {

        LocalDateTime searchDate = null;
        if (departureDate != null) {
            try {
                // Try to parse as LocalDate first (YYYY-MM-DD format)
                if (departureDate.length() == 10 && departureDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    LocalDate date = LocalDate.parse(departureDate, DateTimeFormatter.ISO_LOCAL_DATE);
                    searchDate = date.atStartOfDay(); // Convert to start of day LocalDateTime
                } else {
                    // Try to parse as LocalDateTime (YYYY-MM-DDTHH:MM:SS format)
                    searchDate = LocalDateTime.parse(departureDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            } catch (DateTimeParseException e) {
                // If both fail, try parsing with different formats
                try {
                    // Handle format like "2025-10-02T00:00:00"
                    if (departureDate.contains("T")) {
                        searchDate = LocalDateTime.parse(departureDate);
                    } else {
                        // Handle simple date format "2025-10-02"
                        LocalDate date = LocalDate.parse(departureDate);
                        searchDate = date.atStartOfDay();
                    }
                } catch (DateTimeParseException ex) {
                    return ResponseEntity.badRequest().build();
                }
            }
        }

        List<FlightResponse> flights = flightManagementService.searchFlights(origin, destination, searchDate);
        return ResponseEntity.ok(flights);
    }

    /**
     * Get available destinations (Public access)
     */
    @GetMapping("/destinations")
    @Operation(summary = "Get destinations", description = "Get list of available destination cities")
    public ResponseEntity<List<String>> getAvailableDestinations() {
        List<String> destinations = flightManagementService.getAvailableDestinations();
        return ResponseEntity.ok(destinations);
    }

    /**
     * Get available origins (Public access)
     */
    @GetMapping("/origins")
    @Operation(summary = "Get origins", description = "Get list of available origin cities")
    public ResponseEntity<List<String>> getAvailableOrigins() {
        List<String> origins = flightManagementService.getAvailableOrigins();
        return ResponseEntity.ok(origins);
    }

    /**
     * Health check endpoint (Public access)
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if flight service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Flight Management Service",
            "timestamp", LocalDateTime.now().toString()
        ));
    }

    /**
     * Get aircraft capacity for flight creation/editing (Admin access)
     */
    @GetMapping("/aircraft/{aircraftId}/capacity")
    @Operation(summary = "Get aircraft capacity", description = "Get aircraft capacity to set total seats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAircraftCapacity(@PathVariable Long aircraftId) {
        try {
            // This will be implemented via aircraft service call or repository
            FlightResponse aircraftInfo = flightManagementService.getAircraftCapacity(aircraftId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "aircraftId", aircraftId,
                "capacity", aircraftInfo.getTotalSeats(),
                "aircraftCode", aircraftInfo.getAircraftCode(),
                "model", aircraftInfo.getAircraftModel()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Custom validation for flight departure and arrival times
     */
    private void validateFlightTimes(FlightRequest request) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime departureTime = request.getDepartureTime();
        LocalDateTime arrivalTime = request.getArrivalTime();

        // Allow departure time from current time onwards
        // Only reject if departure time is clearly in the past (more than 5 minutes ago)
        LocalDateTime minimumDepartureTime = now.minusMinutes(5);

        if (departureTime != null && departureTime.isBefore(minimumDepartureTime)) {
            throw new IllegalArgumentException("Departure time cannot be in the past");
        }

        // Ensure arrival time is after departure time
        if (departureTime != null && arrivalTime != null) {
            if (!arrivalTime.isAfter(departureTime)) {
                throw new IllegalArgumentException("Arrival time must be after departure time");
            }

            // Optional: Add minimum flight duration validation (e.g., at least 30 minutes)
            if (arrivalTime.isBefore(departureTime.plusMinutes(30))) {
                throw new IllegalArgumentException("Flight duration must be at least 30 minutes");
            }
        }
    }
}
