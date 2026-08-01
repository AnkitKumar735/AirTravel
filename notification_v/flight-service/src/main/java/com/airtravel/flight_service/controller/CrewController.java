package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.service.CrewServiceInterface;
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
import java.util.Optional;

/**
 * Crew Management Controller with Complete RBAC
 */
@RestController
@RequestMapping("/api/crew")
@Tag(name = "Crew Management", description = "Crew Management APIs with Role-Based Access Control")
public class CrewController {

    @Autowired
    private CrewServiceInterface crewService;

    /**
     * Create new crew member (Admin only)
     */
    @PostMapping
    @Operation(summary = "Create crew member", description = "Admin-only: Create a new crew member")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCrew(@Valid @RequestBody CrewRequest crewRequest) {
        try {
            CrewResponse savedCrew = crewService.createCrew(crewRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Crew member created successfully",
                "crew", savedCrew
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get all crew members (Authenticated users only)
     */
    @GetMapping
    @Operation(summary = "Get all crew members", description = "Authenticated users: Get list of all crew members")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<List<CrewResponse>> getAllCrew() {
        List<CrewResponse> crew = crewService.getAllCrew();
        return ResponseEntity.ok(crew);
    }

    /**
     * Get crew member by ID (Authenticated users only)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get crew member details", description = "Authenticated users: Get crew member details by ID")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<?> getCrewById(@PathVariable Long id) {
        Optional<CrewResponse> crew = crewService.getCrewById(id);
        return crew.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get available crew members (Authenticated users only)
     */
    @GetMapping("/available")
    @Operation(summary = "Get available crew members", description = "Authenticated users: Get list of available crew members for assignment")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<List<CrewResponse>> getAvailableCrew() {
        List<CrewResponse> availableCrew = crewService.getAvailableCrew();
        return ResponseEntity.ok(availableCrew);
    }

    /**
     * Get crew members by position (Authenticated users only)
     */
    @GetMapping("/position/{position}")
    @Operation(summary = "Get crew by position", description = "Authenticated users: Get crew members by position")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<List<CrewResponse>> getCrewByPosition(@PathVariable String position) {
        try {
            List<CrewResponse> crew = crewService.getCrewByPosition(position);
            return ResponseEntity.ok(crew);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get available crew members by position (Authenticated users only)
     */
    @GetMapping("/available/position/{position}")
    @Operation(summary = "Get available crew by position", description = "Authenticated users: Get available crew members by position for assignment")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<List<CrewResponse>> getAvailableCrewByPosition(@PathVariable String position) {
        try {
            List<CrewResponse> availableCrew = crewService.getAvailableCrewByPosition(position);
            return ResponseEntity.ok(availableCrew);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update crew member (Admin only)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update crew member", description = "Admin-only: Update crew member details")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCrew(@PathVariable Long id, @Valid @RequestBody CrewRequest crewRequest) {
        try {
            CrewResponse savedCrew = crewService.updateCrew(id, crewRequest);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Crew member updated successfully",
                "crew", savedCrew
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Update crew member status (Admin only)
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update crew status", description = "Admin-only: Update crew member status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCrewStatus(@PathVariable Long id,
                                             @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null || status.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Status is required"
                ));
            }

            CrewResponse savedCrew = crewService.updateCrewStatus(id, status);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Crew status updated successfully",
                "crew", savedCrew
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Delete crew member (Admin only)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete crew member", description = "Admin-only: Delete crew member")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCrew(@PathVariable Long id) {
        try {
            crewService.deleteCrew(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Crew member deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get crew statistics (Authenticated users only)
     */
    @GetMapping("/stats")
    @Operation(summary = "Get crew statistics", description = "Authenticated users: Get crew member statistics by status and position")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<Map<String, Object>> getCrewStats() {
        Map<String, Object> stats = crewService.getCrewStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint (Public access)
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if crew service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Crew Management Service",
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}
