package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.entity.Route;
import com.airtravel.flight_service.mapper.RouteMapper;
import com.airtravel.flight_service.repository.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Route Service Implementation
 * Contains business logic for route management operations using DTOs
 */
@Service
@Transactional
public class RouteService implements RouteServiceInterface {

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private RouteMapper routeMapper;

    @Override
    public RouteResponse createRoute(RouteRequest routeRequest) {
        Route route = routeMapper.toEntity(routeRequest);

        // Enhanced validation with detailed error message
        if (routeRepository.existsByRouteCode(route.getRouteCode())) {
            throw new IllegalArgumentException("Route code '" + route.getRouteCode() +
                "' already exists. Route codes must be unique.");
        }

        // Additional validation
        if (route.getOriginCity() == null || route.getOriginCity().trim().isEmpty()) {
            throw new IllegalArgumentException("Origin city is required");
        }

        if (route.getDestinationCity() == null || route.getDestinationCity().trim().isEmpty()) {
            throw new IllegalArgumentException("Destination city is required");
        }

        if (route.getOriginCity().equals(route.getDestinationCity())) {
            throw new IllegalArgumentException("Origin and destination cities cannot be the same");
        }

        Route savedRoute = routeRepository.save(route);
        return routeMapper.toResponse(savedRoute);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteResponse> getAllRoutes() {
        List<Route> routes = routeRepository.findAll();
        return routes.stream()
                .map(routeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RouteResponse> getRouteById(Long id) {
        return routeRepository.findById(id)
                .map(routeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RouteResponse> getRouteByCode(String routeCode) {
        return routeRepository.findByRouteCode(routeCode)
                .map(routeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getOriginCities() {
        return routeRepository.findDistinctOriginCities();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDestinationCities() {
        return routeRepository.findDistinctDestinationCities();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByRouteCode(String routeCode) {
        return routeRepository.existsByRouteCode(routeCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteResponse> searchRoutesBetweenCities(String origin, String destination) {
        List<Route> routes = routeRepository.findRoutesBetweenCities(origin, destination);
        return routes.stream()
                .map(routeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteResponse> getRoutesByOrigin(String originCity) {
        List<Route> routes = routeRepository.findByOriginCity(originCity);
        return routes.stream()
                .map(routeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteResponse> getRoutesByDestination(String destinationCity) {
        List<Route> routes = routeRepository.findByDestinationCity(destinationCity);
        return routes.stream()
                .map(routeMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public RouteResponse updateRoute(Long id, RouteRequest routeRequest) {
        Route existingRoute = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        // Check if route code is being changed and if new code already exists
        if (routeRequest.getRouteCode() != null &&
            !existingRoute.getRouteCode().equals(routeRequest.getRouteCode()) &&
            routeRepository.existsByRouteCode(routeRequest.getRouteCode())) {
            throw new RuntimeException("Route code already exists");
        }

        // Use mapper to update existing route with new data
        routeMapper.updateEntityFromRequest(existingRoute, routeRequest);

        Route savedRoute = routeRepository.save(existingRoute);
        return routeMapper.toResponse(savedRoute);
    }

    @Override
    public void deleteRoute(Long id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        routeRepository.delete(route);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRouteStats() {
        long totalRoutes = routeRepository.count();
        List<String> originCities = routeRepository.findDistinctOriginCities();
        List<String> destinationCities = routeRepository.findDistinctDestinationCities();

        return Map.of(
            "totalRoutes", totalRoutes,
            "uniqueOriginCities", originCities.size(),
            "uniqueDestinationCities", destinationCities.size(),
            "originCities", originCities,
            "destinationCities", destinationCities
        );
    }

    // Additional convenience methods for DropdownController compatibility
    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctOriginCities() {
        return getOriginCities();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getDistinctDestinationCities() {
        return getDestinationCities();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RouteResponse> getRoutesBetweenCities(String originCity, String destinationCity) {
        List<Route> routes = routeRepository.findRoutesBetweenCities(originCity, destinationCity);
        return routes.stream()
                .map(routeMapper::toResponse)
                .collect(Collectors.toList());
    }
}
