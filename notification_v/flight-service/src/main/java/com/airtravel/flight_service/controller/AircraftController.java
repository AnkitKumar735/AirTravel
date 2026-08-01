package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.service.AircraftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Enhanced Aircraft Controller with seat configuration management
 * Supports industry-standard aircraft management practices
 */
@RestController
@RequestMapping("/api/aircraft")
public class AircraftController {

    @Autowired
    private AircraftService aircraftService;

    /**
     * Create new aircraft with duplicate validation
     */
    @PostMapping
    public ResponseEntity<?> createAircraft(@RequestBody AircraftRequest aircraftRequest) {
        try {
            AircraftResponse createdAircraft = aircraftService.createAircraft(aircraftRequest);
            return ResponseEntity.ok(createdAircraft);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Configure aircraft seat layout - industry standard approach
     */
    @PostMapping("/{aircraftId}/configure-seats")
    public ResponseEntity<?> configureSeatLayout(
            @PathVariable Long aircraftId,
            @RequestBody Map<String, Integer> seatConfiguration) {
        try {
            Integer economySeats = seatConfiguration.get("economySeats");
            Integer businessSeats = seatConfiguration.get("businessSeats");
            Integer firstClassSeats = seatConfiguration.get("firstClassSeats");

            AircraftResponse aircraft = aircraftService.configureSeatLayout(aircraftId, economySeats, businessSeats, firstClassSeats);
            return ResponseEntity.ok(aircraft);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Lock seat configuration (prevent further modifications)
     */
    @PostMapping("/{aircraftId}/lock-configuration")
    public ResponseEntity<?> lockSeatConfiguration(@PathVariable Long aircraftId) {
        try {
            AircraftResponse aircraft = aircraftService.lockSeatConfiguration(aircraftId);
            return ResponseEntity.ok(Map.of("message", "Seat configuration locked successfully", "aircraft", aircraft));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get aircraft available for seat configuration
     */
    @GetMapping("/available-for-configuration")
    public ResponseEntity<List<AircraftResponse>> getAircraftForConfiguration() {
        List<AircraftResponse> aircraft = aircraftService.getAvailableAircraftForConfiguration();
        return ResponseEntity.ok(aircraft);
    }

    /**
     * Get aircraft available for flight creation (configured and locked)
     */
    @GetMapping("/available-for-flights")
    public ResponseEntity<List<AircraftResponse>> getAircraftForFlights() {
        List<AircraftResponse> aircraft = aircraftService.getAvailableAircraftForFlights();
        return ResponseEntity.ok(aircraft);
    }

    /**
     * Get aircraft with optional status filter. If status not provided returns ALL aircraft (any status).
     * Frontend previously showed only ACTIVE due to service restriction; this broadens visibility.
     */
    @GetMapping
    public ResponseEntity<List<AircraftResponse>> getAircraft(@RequestParam(value = "status", required = false) String status) {
        if (status != null && !status.isBlank()) {
            try {
                // Validate status string before passing to service
                validateStatusString(status);
                return ResponseEntity.ok(aircraftService.getAircraftByStatusString(status));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        return ResponseEntity.ok(aircraftService.getAllAircraft());
    }

    /**
     * (Legacy) Get all active aircraft - kept for compatibility if any other component relies on only ACTIVE list.
     */
    @GetMapping("/active")
    public ResponseEntity<List<AircraftResponse>> getAllActiveAircraftLegacy() {
        return ResponseEntity.ok(aircraftService.getAllActiveAircraft());
    }

    /**
     * Get aircraft by ID
     */
    @GetMapping("/{aircraftId}")
    public ResponseEntity<?> getAircraftById(@PathVariable Long aircraftId) {
        try {
            AircraftResponse aircraft = aircraftService.getAircraftById(aircraftId);
            return ResponseEntity.ok(aircraft);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update aircraft (with seat configuration protection)
     */
    @PutMapping("/{aircraftId}")
    public ResponseEntity<?> updateAircraft(@PathVariable Long aircraftId, @RequestBody AircraftRequest aircraftRequest) {
        try {
            AircraftResponse updatedAircraft = aircraftService.updateAircraft(aircraftId, aircraftRequest);
            return ResponseEntity.ok(updatedAircraft);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Update aircraft status only
     */
    @PutMapping("/{aircraftId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long aircraftId, @RequestBody Map<String, String> payload) {
        String statusVal = payload.get("status");
        if (statusVal == null) return ResponseEntity.badRequest().body(Map.of("error", "Status is required"));
        try {
            validateStatusString(statusVal);
            AircraftResponse updated = aircraftService.updateAircraftStatusString(aircraftId, statusVal);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid status value"));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete aircraft (only if no flights assigned)
     */
    @DeleteMapping("/{aircraftId}")
    public ResponseEntity<?> deleteAircraft(@PathVariable Long aircraftId) {
        try {
            aircraftService.deleteAircraft(aircraftId);
            return ResponseEntity.ok(Map.of("message", "Aircraft deleted successfully"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get aircraft by code
     */
    @GetMapping("/code/{aircraftCode}")
    public ResponseEntity<?> getAircraftByCode(@PathVariable String aircraftCode) {
        try {
            AircraftResponse aircraft = aircraftService.getAircraftByCode(aircraftCode);
            return ResponseEntity.ok(aircraft);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Validate status string against allowed values
     */
    private void validateStatusString(String status) {
        String[] validStatuses = {"ACTIVE", "INACTIVE", "MAINTENANCE", "RETIRED"};
        boolean isValid = false;
        for (String validStatus : validStatuses) {
            if (validStatus.equalsIgnoreCase(status)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
    }
}
