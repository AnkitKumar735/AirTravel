package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.service.RouteServiceInterface;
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
 * Route Management Controller for Admin Operations
 */
@RestController
@RequestMapping("/api/routes")
@Tag(name = "Route Management", description = "Route Management APIs for Admin")
public class RouteController {

    @Autowired
    private RouteServiceInterface routeService;

    /**
     * Create new route (Admin only)
     */
    @PostMapping
    @Operation(summary = "Create route", description = "Admin-only: Create a new route")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRoute(@Valid @RequestBody RouteRequest routeRequest) {
        try {
            RouteResponse savedRoute = routeService.createRoute(routeRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true,
                "message", "Route created successfully",
                "route", savedRoute
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get all routes (Public access)
     */
    @GetMapping
    @Operation(summary = "Get all routes", description = "Get list of all routes")
    public ResponseEntity<List<RouteResponse>> getAllRoutes() {
        List<RouteResponse> routes = routeService.getAllRoutes();
        return ResponseEntity.ok(routes);
    }

    /**
     * Get route by ID (Public access)
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get route details", description = "Get route details by ID")
    public ResponseEntity<?> getRouteById(@PathVariable Long id) {
        Optional<RouteResponse> route = routeService.getRouteById(id);
        return route.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get route by code (Public access)
     */
    @GetMapping("/code/{routeCode}")
    @Operation(summary = "Get route by code", description = "Get route details by route code")
    public ResponseEntity<?> getRouteByCode(@PathVariable String routeCode) {
        Optional<RouteResponse> route = routeService.getRouteByCode(routeCode);
        return route.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Search routes between cities (Public access)
     */
    @GetMapping("/search")
    @Operation(summary = "Search routes", description = "Search routes between origin and destination cities")
    public ResponseEntity<List<RouteResponse>> searchRoutes(
            @RequestParam String origin,
            @RequestParam String destination) {
        List<RouteResponse> routes = routeService.searchRoutesBetweenCities(origin, destination);
        return ResponseEntity.ok(routes);
    }

    /**
     * Get routes by origin city (Public access)
     */
    @GetMapping("/origin/{originCity}")
    @Operation(summary = "Get routes by origin", description = "Get routes by origin city")
    public ResponseEntity<List<RouteResponse>> getRoutesByOrigin(@PathVariable String originCity) {
        List<RouteResponse> routes = routeService.getRoutesByOrigin(originCity);
        return ResponseEntity.ok(routes);
    }

    /**
     * Get routes by destination city (Public access)
     */
    @GetMapping("/destination/{destinationCity}")
    @Operation(summary = "Get routes by destination", description = "Get routes by destination city")
    public ResponseEntity<List<RouteResponse>> getRoutesByDestination(@PathVariable String destinationCity) {
        List<RouteResponse> routes = routeService.getRoutesByDestination(destinationCity);
        return ResponseEntity.ok(routes);
    }

    /**
     * Get distinct origin cities (Public access)
     */
    @GetMapping("/origins")
    @Operation(summary = "Get origin cities", description = "Get list of distinct origin cities")
    public ResponseEntity<List<String>> getOriginCities() {
        List<String> origins = routeService.getOriginCities();
        return ResponseEntity.ok(origins);
    }

    /**
     * Get distinct destination cities (Public access)
     */
    @GetMapping("/destinations")
    @Operation(summary = "Get destination cities", description = "Get list of distinct destination cities")
    public ResponseEntity<List<String>> getDestinationCities() {
        List<String> destinations = routeService.getDestinationCities();
        return ResponseEntity.ok(destinations);
    }

    /**
     * Update route (Admin only)
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update route", description = "Admin-only: Update route details")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRoute(@PathVariable Long id, @Valid @RequestBody RouteRequest routeRequest) {
        try {
            RouteResponse savedRoute = routeService.updateRoute(id, routeRequest);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Route updated successfully",
                "route", savedRoute
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Delete route (Admin only)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete route", description = "Admin-only: Delete route")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRoute(@PathVariable Long id) {
        try {
            routeService.deleteRoute(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Route deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    /**
     * Get route statistics (Public access)
     */
    @GetMapping("/stats")
    @Operation(summary = "Get route statistics", description = "Get route statistics")
    public ResponseEntity<Map<String, Object>> getRouteStats() {
        Map<String, Object> stats = routeService.getRouteStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint (Public access)
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if route service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Route Management Service",
            "timestamp", LocalDateTime.now().toString()
        ));
    }
}
