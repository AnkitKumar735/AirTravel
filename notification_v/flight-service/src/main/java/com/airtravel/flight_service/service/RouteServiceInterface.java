package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Route Service Interface
 * Defines business logic operations for route management using DTOs
 */
public interface RouteServiceInterface {

    /**
     * Create a new route
     */
    RouteResponse createRoute(RouteRequest routeRequest);

    /**
     * Get all routes
     */
    List<RouteResponse> getAllRoutes();

    /**
     * Get route by ID
     */
    Optional<RouteResponse> getRouteById(Long id);

    /**
     * Get route by route code
     */
    Optional<RouteResponse> getRouteByCode(String routeCode);

    /**
     * Check if route code exists
     */
    boolean existsByRouteCode(String routeCode);

    /**
     * Search routes between cities
     */
    List<RouteResponse> searchRoutesBetweenCities(String origin, String destination);

    /**
     * Get routes by origin city
     */
    List<RouteResponse> getRoutesByOrigin(String originCity);

    /**
     * Get routes by destination city
     */
    List<RouteResponse> getRoutesByDestination(String destinationCity);

    /**
     * Get distinct origin cities
     */
    List<String> getOriginCities();

    /**
     * Get distinct destination cities
     */
    List<String> getDestinationCities();

    /**
     * Update route
     */
    RouteResponse updateRoute(Long id, RouteRequest routeRequest);

    /**
     * Delete route
     */
    void deleteRoute(Long id);

    /**
     * Get route statistics
     */
    Map<String, Object> getRouteStats();

    // Additional methods for DropdownController compatibility
    List<String> getDistinctOriginCities();
    List<String> getDistinctDestinationCities();
    List<RouteResponse> getRoutesBetweenCities(String origin, String destination);
}
