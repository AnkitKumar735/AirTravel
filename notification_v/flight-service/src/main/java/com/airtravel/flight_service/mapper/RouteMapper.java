package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.entity.Route;
import org.springframework.stereotype.Component;

/**
 * Mapper for Route entity and DTOs
 */
@Component
public class RouteMapper {

    /**
     * Convert RouteRequest DTO to Route entity
     */
    public Route toEntity(RouteRequest request) {
        if (request == null) {
            return null;
        }

        Route route = new Route();
        route.setRouteCode(request.getRouteCode());
        route.setOriginCity(request.getOriginCity());
        route.setDestinationCity(request.getDestinationCity());
        route.setOriginAirport(request.getOriginAirport());
        route.setDestinationAirport(request.getDestinationAirport());
        route.setDistanceKm(request.getDistanceKm());
        route.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());

        return route;
    }

    /**
     * Convert Route entity to RouteResponse DTO
     */
    public RouteResponse toResponse(Route route) {
        if (route == null) {
            return null;
        }

        RouteResponse response = new RouteResponse();
        response.setRouteId(route.getRouteId());
        response.setRouteCode(route.getRouteCode());
        response.setOriginCity(route.getOriginCity());
        response.setDestinationCity(route.getDestinationCity());
        response.setOriginAirport(route.getOriginAirport());
        response.setDestinationAirport(route.getDestinationAirport());
        response.setDistanceKm(route.getDistanceKm());
        response.setEstimatedDurationMinutes(route.getEstimatedDurationMinutes());
        response.setCreatedAt(route.getCreatedAt());

        return response;
    }

    /**
     * Update existing Route entity with RouteRequest data
     */
    public void updateEntityFromRequest(Route route, RouteRequest request) {
        if (route == null || request == null) {
            return;
        }

        if (request.getRouteCode() != null) {
            route.setRouteCode(request.getRouteCode());
        }
        if (request.getOriginCity() != null) {
            route.setOriginCity(request.getOriginCity());
        }
        if (request.getDestinationCity() != null) {
            route.setDestinationCity(request.getDestinationCity());
        }
        if (request.getOriginAirport() != null) {
            route.setOriginAirport(request.getOriginAirport());
        }
        if (request.getDestinationAirport() != null) {
            route.setDestinationAirport(request.getDestinationAirport());
        }
        if (request.getDistanceKm() != null) {
            route.setDistanceKm(request.getDistanceKm());
        }
        if (request.getEstimatedDurationMinutes() != null) {
            route.setEstimatedDurationMinutes(request.getEstimatedDurationMinutes());
        }
    }
}
