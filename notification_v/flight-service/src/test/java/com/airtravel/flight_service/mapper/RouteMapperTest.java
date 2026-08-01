package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.entity.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RouteMapperTest {

    @InjectMocks
    private RouteMapper routeMapper;

    private RouteRequest routeRequest;
    private Route route;

    @BeforeEach
    void setUp() {
        // Setup test data
        routeRequest = new RouteRequest();
        routeRequest.setRouteCode("NYC-LAX");
        routeRequest.setOriginCity("New York");
        routeRequest.setDestinationCity("Los Angeles");
        routeRequest.setOriginAirport("JFK");
        routeRequest.setDestinationAirport("LAX");
        routeRequest.setDistanceKm(3944);
        routeRequest.setEstimatedDurationMinutes(360);

        route = new Route();
        route.setRouteId(1L);
        route.setRouteCode("NYC-LAX");
        route.setOriginCity("New York");
        route.setDestinationCity("Los Angeles");
        route.setOriginAirport("JFK");
        route.setDestinationAirport("LAX");
        route.setDistanceKm(3944);
        route.setEstimatedDurationMinutes(360);
        route.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testToEntity_ValidRequest_ShouldMapCorrectly() {
        // When
        Route result = routeMapper.toEntity(routeRequest);

        // Then
        assertNotNull(result);
        assertEquals("NYC-LAX", result.getRouteCode());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());
        assertEquals("JFK", result.getOriginAirport());
        assertEquals("LAX", result.getDestinationAirport());
        assertEquals(Integer.valueOf(3944), result.getDistanceKm());
        assertEquals(360, result.getEstimatedDurationMinutes());
    }

    @Test
    void testToEntity_NullRequest_ShouldReturnNull() {
        // When
        Route result = routeMapper.toEntity(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToEntity_MinimalRequest_ShouldMapNonNullFields() {
        // Given
        RouteRequest minimalRequest = new RouteRequest();
        minimalRequest.setRouteCode("TEST-ROUTE");
        minimalRequest.setOriginCity("Origin");
        minimalRequest.setDestinationCity("Destination");
        // Other fields are null

        // When
        Route result = routeMapper.toEntity(minimalRequest);

        // Then
        assertNotNull(result);
        assertEquals("TEST-ROUTE", result.getRouteCode());
        assertEquals("Origin", result.getOriginCity());
        assertEquals("Destination", result.getDestinationCity());
        assertNull(result.getOriginAirport());
        assertNull(result.getDestinationAirport());
        assertNull(result.getDistanceKm());
        assertNull(result.getEstimatedDurationMinutes());
    }

    @Test
    void testToResponse_ValidEntity_ShouldMapCorrectly() {
        // When
        RouteResponse result = routeMapper.toResponse(route);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getRouteId());
        assertEquals("NYC-LAX", result.getRouteCode());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());
        assertEquals("JFK", result.getOriginAirport());
        assertEquals("LAX", result.getDestinationAirport());
        assertEquals(Integer.valueOf(3944), result.getDistanceKm());
        assertEquals(360, result.getEstimatedDurationMinutes());
        assertNotNull(result.getCreatedAt());
    }

    @Test
    void testToResponse_NullEntity_ShouldReturnNull() {
        // When
        RouteResponse result = routeMapper.toResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponse_EntityWithNullFields_ShouldMapNullFields() {
        // Given
        Route routeWithNulls = new Route();
        routeWithNulls.setRouteId(1L);
        routeWithNulls.setRouteCode("TEST");
        // Other fields are null

        // When
        RouteResponse result = routeMapper.toResponse(routeWithNulls);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getRouteId());
        assertEquals("TEST", result.getRouteCode());
        assertNull(result.getOriginCity());
        assertNull(result.getDestinationCity());
        assertNull(result.getOriginAirport());
        assertNull(result.getDestinationAirport());
        assertNull(result.getDistanceKm());
        assertNull(result.getEstimatedDurationMinutes());
    }

    @Test
    void testUpdateEntityFromRequest_ValidInputs_ShouldUpdateEntity() {
        // Given
        Route existingRoute = new Route();
        existingRoute.setRouteCode("OLD-ROUTE");
        existingRoute.setOriginCity("Old Origin");
        existingRoute.setDistanceKm(1000);

        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode("NEW-ROUTE");
        updateRequest.setOriginCity("New Origin");
        updateRequest.setDestinationCity("New Destination");
        updateRequest.setDistanceKm(2000);

        // When
        routeMapper.updateEntityFromRequest(existingRoute, updateRequest);

        // Then
        assertEquals("NEW-ROUTE", existingRoute.getRouteCode());
        assertEquals("New Origin", existingRoute.getOriginCity());
        assertEquals("New Destination", existingRoute.getDestinationCity());
        assertEquals(Integer.valueOf(2000), existingRoute.getDistanceKm());
    }

    @Test
    void testUpdateEntityFromRequest_NullEntity_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> routeMapper.updateEntityFromRequest(null, routeRequest));
    }

    @Test
    void testUpdateEntityFromRequest_NullRequest_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> routeMapper.updateEntityFromRequest(route, null));
    }

    @Test
    void testUpdateEntityFromRequest_NullFields_ShouldNotUpdateNullFields() {
        // Given
        Route existingRoute = new Route();
        existingRoute.setRouteCode("ORIGINAL");
        existingRoute.setOriginCity("Original City");
        existingRoute.setDistanceKm(1500);

        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode("UPDATED");
        // originCity and distanceKm are null - should not be updated

        // When
        routeMapper.updateEntityFromRequest(existingRoute, updateRequest);

        // Then
        assertEquals("UPDATED", existingRoute.getRouteCode());
        assertEquals("Original City", existingRoute.getOriginCity()); // Should remain unchanged
        assertEquals(Integer.valueOf(1500), existingRoute.getDistanceKm()); // Should remain unchanged
    }

    @Test
    void testUpdateEntityFromRequest_PartialUpdate_ShouldOnlyUpdateProvidedFields() {
        // Given
        Route existingRoute = new Route();
        existingRoute.setRouteCode("OLD");
        existingRoute.setOriginCity("Old Origin");
        existingRoute.setDestinationCity("Old Destination");
        existingRoute.setOriginAirport("OLD");
        existingRoute.setDestinationAirport("OLD");
        existingRoute.setDistanceKm(1000);
        existingRoute.setEstimatedDurationMinutes(120);

        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setOriginCity("New Origin");
        updateRequest.setDistanceKm(2000);
        // Only updating some fields

        // When
        routeMapper.updateEntityFromRequest(existingRoute, updateRequest);

        // Then
        assertEquals("OLD", existingRoute.getRouteCode()); // Unchanged
        assertEquals("New Origin", existingRoute.getOriginCity()); // Updated
        assertEquals("Old Destination", existingRoute.getDestinationCity()); // Unchanged
        assertEquals("OLD", existingRoute.getOriginAirport()); // Unchanged
        assertEquals("OLD", existingRoute.getDestinationAirport()); // Unchanged
        assertEquals(Integer.valueOf(2000), existingRoute.getDistanceKm()); // Updated
        assertEquals(120, existingRoute.getEstimatedDurationMinutes()); // Unchanged
    }

    @Test
    void testToEntity_LongRouteCode_ShouldMapCorrectly() {
        // Given
        routeRequest.setRouteCode("VERY-LONG-ROUTE-CODE-FOR-TESTING");

        // When
        Route result = routeMapper.toEntity(routeRequest);

        // Then
        assertNotNull(result);
        assertEquals("VERY-LONG-ROUTE-CODE-FOR-TESTING", result.getRouteCode());
    }

    @Test
    void testToEntity_ZeroDistance_ShouldMapCorrectly() {
        // Given
        routeRequest.setDistanceKm(0);

        // When
        Route result = routeMapper.toEntity(routeRequest);

        // Then
        assertNotNull(result);
        assertEquals(Integer.valueOf(0), result.getDistanceKm());
    }

    @Test
    void testToEntity_ZeroDuration_ShouldMapCorrectly() {
        // Given
        routeRequest.setEstimatedDurationMinutes(0);

        // When
        Route result = routeMapper.toEntity(routeRequest);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getEstimatedDurationMinutes());
    }
}
