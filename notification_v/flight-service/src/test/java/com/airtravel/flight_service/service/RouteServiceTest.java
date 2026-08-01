package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.entity.Route;
import com.airtravel.flight_service.mapper.RouteMapper;
import com.airtravel.flight_service.repository.RouteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for RouteService
 * Tests all CRUD operations, validation, and business logic
 */
@ExtendWith(MockitoExtension.class)
class RouteServiceTest {

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private RouteMapper routeMapper;

    @InjectMocks
    private RouteService routeService;

    private Route testRoute;
    private RouteRequest testRouteRequest;
    private RouteResponse testRouteResponse;
    private final Long testRouteId = 1L;
    private final String testRouteCode = "NYC-LAX-001";

    @BeforeEach
    void setUp() {
        setupTestData();
    }

    private void setupTestData() {
        // Setup test route entity
        testRoute = new Route();
        testRoute.setRouteId(testRouteId);
        testRoute.setRouteCode(testRouteCode);
        testRoute.setOriginCity("New York");
        testRoute.setDestinationCity("Los Angeles");
        testRoute.setOriginAirport("JFK");
        testRoute.setDestinationAirport("LAX");
        testRoute.setDistanceKm(3944);
        testRoute.setEstimatedDurationMinutes(360);

        // Setup test route request
        testRouteRequest = new RouteRequest();
        testRouteRequest.setRouteCode(testRouteCode);
        testRouteRequest.setOriginCity("New York");
        testRouteRequest.setDestinationCity("Los Angeles");
        testRouteRequest.setOriginAirport("JFK");
        testRouteRequest.setDestinationAirport("LAX");
        testRouteRequest.setDistanceKm(3944);
        testRouteRequest.setEstimatedDurationMinutes(360);

        // Setup test route response
        testRouteResponse = new RouteResponse();
        testRouteResponse.setRouteId(testRouteId);
        testRouteResponse.setRouteCode(testRouteCode);
        testRouteResponse.setOriginCity("New York");
        testRouteResponse.setDestinationCity("Los Angeles");
        testRouteResponse.setOriginAirport("JFK");
        testRouteResponse.setDestinationAirport("LAX");
        testRouteResponse.setDistanceKm(3944);
        testRouteResponse.setEstimatedDurationMinutes(360);
    }

    // ========== CREATE ROUTE TESTS ==========

    @Test
    void createRoute_ValidRequest_ReturnsRouteResponse() {
        // Given
        when(routeMapper.toEntity(testRouteRequest)).thenReturn(testRoute);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);
        when(routeRepository.save(testRoute)).thenReturn(testRoute);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        RouteResponse result = routeService.createRoute(testRouteRequest);

        // Then
        assertNotNull(result);
        assertEquals(testRouteCode, result.getRouteCode());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());

        verify(routeMapper).toEntity(testRouteRequest);
        verify(routeRepository).existsByRouteCode(testRouteCode);
        verify(routeRepository).save(testRoute);
        verify(routeMapper).toResponse(testRoute);
    }

    @Test
    void createRoute_DuplicateRouteCode_ThrowsException() {
        // Given
        when(routeMapper.toEntity(testRouteRequest)).thenReturn(testRoute);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertTrue(exception.getMessage().contains("Route code 'NYC-LAX-001' already exists"));
        verify(routeRepository).existsByRouteCode(testRouteCode);
        verify(routeRepository, never()).save(any());
    }

    @Test
    void createRoute_NullOriginCity_ThrowsException() {
        // Given
        Route routeWithNullOrigin = new Route();
        routeWithNullOrigin.setRouteCode(testRouteCode);
        routeWithNullOrigin.setOriginCity(null);
        routeWithNullOrigin.setDestinationCity("Los Angeles");

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithNullOrigin);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Origin city is required", exception.getMessage());
        verify(routeRepository, never()).save(any());
    }

    @Test
    void createRoute_EmptyOriginCity_ThrowsException() {
        // Given
        Route routeWithEmptyOrigin = new Route();
        routeWithEmptyOrigin.setRouteCode(testRouteCode);
        routeWithEmptyOrigin.setOriginCity("   ");
        routeWithEmptyOrigin.setDestinationCity("Los Angeles");

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithEmptyOrigin);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Origin city is required", exception.getMessage());
        verify(routeRepository, never()).save(any());
    }

    @Test
    void createRoute_NullDestinationCity_ThrowsException() {
        // Given
        Route routeWithNullDestination = new Route();
        routeWithNullDestination.setRouteCode(testRouteCode);
        routeWithNullDestination.setOriginCity("New York");
        routeWithNullDestination.setDestinationCity(null);

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithNullDestination);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Destination city is required", exception.getMessage());
        verify(routeRepository, never()).save(any());
    }

    @Test
    void createRoute_EmptyDestinationCity_ThrowsException() {
        // Given
        Route routeWithEmptyDestination = new Route();
        routeWithEmptyDestination.setRouteCode(testRouteCode);
        routeWithEmptyDestination.setOriginCity("New York");
        routeWithEmptyDestination.setDestinationCity("");

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithEmptyDestination);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Destination city is required", exception.getMessage());
        verify(routeRepository, never()).save(any());
    }

    @Test
    void createRoute_SameOriginAndDestination_ThrowsException() {
        // Given
        Route routeWithSameCities = new Route();
        routeWithSameCities.setRouteCode(testRouteCode);
        routeWithSameCities.setOriginCity("New York");
        routeWithSameCities.setDestinationCity("New York");

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithSameCities);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Origin and destination cities cannot be the same", exception.getMessage());
        verify(routeRepository, never()).save(any());
    }

    // ========== GET ALL ROUTES TESTS ==========

    @Test
    void getAllRoutes_Success_ReturnsAllRoutes() {
        // Given
        Route route2 = new Route();
        route2.setRouteId(2L);
        route2.setRouteCode("NYC-MIA-002");

        RouteResponse response2 = new RouteResponse();
        response2.setRouteId(2L);
        response2.setRouteCode("NYC-MIA-002");

        List<Route> routes = Arrays.asList(testRoute, route2);
        when(routeRepository.findAll()).thenReturn(routes);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);
        when(routeMapper.toResponse(route2)).thenReturn(response2);

        // When
        List<RouteResponse> result = routeService.getAllRoutes();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testRouteCode, result.get(0).getRouteCode());
        assertEquals("NYC-MIA-002", result.get(1).getRouteCode());

        verify(routeRepository).findAll();
        verify(routeMapper, times(2)).toResponse(any(Route.class));
    }

    @Test
    void getAllRoutes_EmptyRepository_ReturnsEmptyList() {
        // Given
        when(routeRepository.findAll()).thenReturn(Collections.emptyList());

        // When
        List<RouteResponse> result = routeService.getAllRoutes();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(routeRepository).findAll();
    }

    // ========== GET ROUTE BY ID TESTS ==========

    @Test
    void getRouteById_ExistingId_ReturnsRouteResponse() {
        // Given
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        Optional<RouteResponse> result = routeService.getRouteById(testRouteId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRouteCode, result.get().getRouteCode());
        verify(routeRepository).findById(testRouteId);
        verify(routeMapper).toResponse(testRoute);
    }

    @Test
    void getRouteById_NonExistingId_ReturnsEmpty() {
        // Given
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.empty());

        // When
        Optional<RouteResponse> result = routeService.getRouteById(testRouteId);

        // Then
        assertFalse(result.isPresent());
        verify(routeRepository).findById(testRouteId);
        verify(routeMapper, never()).toResponse(any());
    }

    // ========== GET ROUTE BY CODE TESTS ==========

    @Test
    void getRouteByCode_ExistingCode_ReturnsRouteResponse() {
        // Given
        when(routeRepository.findByRouteCode(testRouteCode)).thenReturn(Optional.of(testRoute));
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        Optional<RouteResponse> result = routeService.getRouteByCode(testRouteCode);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRouteCode, result.get().getRouteCode());
        verify(routeRepository).findByRouteCode(testRouteCode);
        verify(routeMapper).toResponse(testRoute);
    }

    @Test
    void getRouteByCode_NonExistingCode_ReturnsEmpty() {
        // Given
        when(routeRepository.findByRouteCode(testRouteCode)).thenReturn(Optional.empty());

        // When
        Optional<RouteResponse> result = routeService.getRouteByCode(testRouteCode);

        // Then
        assertFalse(result.isPresent());
        verify(routeRepository).findByRouteCode(testRouteCode);
        verify(routeMapper, never()).toResponse(any());
    }

    // ========== GET ORIGIN CITIES TESTS ==========

    @Test
    void getOriginCities_Success_ReturnsCities() {
        // Given
        List<String> cities = Arrays.asList("New York", "Chicago", "Miami");
        when(routeRepository.findDistinctOriginCities()).thenReturn(cities);

        // When
        List<String> result = routeService.getOriginCities();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("New York"));
        assertTrue(result.contains("Chicago"));
        assertTrue(result.contains("Miami"));
        verify(routeRepository).findDistinctOriginCities();
    }

    @Test
    void getOriginCities_EmptyResult_ReturnsEmptyList() {
        // Given
        when(routeRepository.findDistinctOriginCities()).thenReturn(Collections.emptyList());

        // When
        List<String> result = routeService.getOriginCities();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(routeRepository).findDistinctOriginCities();
    }

    // ========== GET DESTINATION CITIES TESTS ==========

    @Test
    void getDestinationCities_Success_ReturnsCities() {
        // Given
        List<String> cities = Arrays.asList("Los Angeles", "San Francisco", "Seattle");
        when(routeRepository.findDistinctDestinationCities()).thenReturn(cities);

        // When
        List<String> result = routeService.getDestinationCities();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Los Angeles"));
        assertTrue(result.contains("San Francisco"));
        assertTrue(result.contains("Seattle"));
        verify(routeRepository).findDistinctDestinationCities();
    }

    // ========== EXISTS BY ROUTE CODE TESTS ==========

    @Test
    void existsByRouteCode_ExistingCode_ReturnsTrue() {
        // Given
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(true);

        // When
        boolean result = routeService.existsByRouteCode(testRouteCode);

        // Then
        assertTrue(result);
        verify(routeRepository).existsByRouteCode(testRouteCode);
    }

    @Test
    void existsByRouteCode_NonExistingCode_ReturnsFalse() {
        // Given
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When
        boolean result = routeService.existsByRouteCode(testRouteCode);

        // Then
        assertFalse(result);
        verify(routeRepository).existsByRouteCode(testRouteCode);
    }

    // ========== SEARCH ROUTES BETWEEN CITIES TESTS ==========

    @Test
    void searchRoutesBetweenCities_ExistingRoutes_ReturnsRoutes() {
        // Given
        List<Route> routes = Arrays.asList(testRoute);
        when(routeRepository.findRoutesBetweenCities("New York", "Los Angeles")).thenReturn(routes);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        List<RouteResponse> result = routeService.searchRoutesBetweenCities("New York", "Los Angeles");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testRouteCode, result.get(0).getRouteCode());
        verify(routeRepository).findRoutesBetweenCities("New York", "Los Angeles");
        verify(routeMapper).toResponse(testRoute);
    }

    @Test
    void searchRoutesBetweenCities_NoRoutes_ReturnsEmptyList() {
        // Given
        when(routeRepository.findRoutesBetweenCities("New York", "NonExistent")).thenReturn(Collections.emptyList());

        // When
        List<RouteResponse> result = routeService.searchRoutesBetweenCities("New York", "NonExistent");

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(routeRepository).findRoutesBetweenCities("New York", "NonExistent");
    }

    // ========== GET ROUTES BY ORIGIN TESTS ==========

    @Test
    void getRoutesByOrigin_ExistingOrigin_ReturnsRoutes() {
        // Given
        List<Route> routes = Arrays.asList(testRoute);
        when(routeRepository.findByOriginCity("New York")).thenReturn(routes);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        List<RouteResponse> result = routeService.getRoutesByOrigin("New York");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("New York", result.get(0).getOriginCity());
        verify(routeRepository).findByOriginCity("New York");
        verify(routeMapper).toResponse(testRoute);
    }

    // ========== GET ROUTES BY DESTINATION TESTS ==========

    @Test
    void getRoutesByDestination_ExistingDestination_ReturnsRoutes() {
        // Given
        List<Route> routes = Arrays.asList(testRoute);
        when(routeRepository.findByDestinationCity("Los Angeles")).thenReturn(routes);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        List<RouteResponse> result = routeService.getRoutesByDestination("Los Angeles");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Los Angeles", result.get(0).getDestinationCity());
        verify(routeRepository).findByDestinationCity("Los Angeles");
        verify(routeMapper).toResponse(testRoute);
    }

    // ========== UPDATE ROUTE TESTS ==========

    @Test
    void updateRoute_ValidRequest_ReturnsUpdatedRoute() {
        // Given
        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode("NYC-LAX-002");
        updateRequest.setOriginCity("New York Updated");
        updateRequest.setDestinationCity("Los Angeles Updated");

        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        when(routeRepository.existsByRouteCode("NYC-LAX-002")).thenReturn(false);
        when(routeRepository.save(testRoute)).thenReturn(testRoute);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        RouteResponse result = routeService.updateRoute(testRouteId, updateRequest);

        // Then
        assertNotNull(result);
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository).existsByRouteCode("NYC-LAX-002");
        verify(routeMapper).updateEntityFromRequest(testRoute, updateRequest);
        verify(routeRepository).save(testRoute);
        verify(routeMapper).toResponse(testRoute);
    }

    @Test
    void updateRoute_NonExistingRoute_ThrowsException() {
        // Given
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> routeService.updateRoute(testRouteId, testRouteRequest));

        assertEquals("Route not found", exception.getMessage());
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository, never()).save(any());
    }

    @Test
    void updateRoute_DuplicateRouteCode_ThrowsException() {
        // Given
        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode("EXISTING-CODE");

        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        when(routeRepository.existsByRouteCode("EXISTING-CODE")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> routeService.updateRoute(testRouteId, updateRequest));

        assertEquals("Route code already exists", exception.getMessage());
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository).existsByRouteCode("EXISTING-CODE");
        verify(routeRepository, never()).save(any());
    }

    @Test
    void updateRoute_SameRouteCode_UpdatesSuccessfully() {
        // Given
        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode(testRouteCode); // Same route code
        updateRequest.setOriginCity("New York Updated");

        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        when(routeRepository.save(testRoute)).thenReturn(testRoute);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        RouteResponse result = routeService.updateRoute(testRouteId, updateRequest);

        // Then
        assertNotNull(result);
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository, never()).existsByRouteCode(any()); // Should not check if same code
        verify(routeRepository).save(testRoute);
    }

    // ========== DELETE ROUTE TESTS ==========

    @Test
    void deleteRoute_ExistingRoute_DeletesSuccessfully() {
        // Given
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));

        // When
        routeService.deleteRoute(testRouteId);

        // Then
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository).delete(testRoute);
    }

    @Test
    void deleteRoute_NonExistingRoute_ThrowsException() {
        // Given
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> routeService.deleteRoute(testRouteId));

        assertEquals("Route not found", exception.getMessage());
        verify(routeRepository).findById(testRouteId);
        verify(routeRepository, never()).delete(any());
    }

    // ========== GET ROUTE STATS TESTS ==========

    @Test
    void getRouteStats_Success_ReturnsStatistics() {
        // Given
        List<String> originCities = Arrays.asList("New York", "Chicago", "Miami");
        List<String> destinationCities = Arrays.asList("Los Angeles", "San Francisco", "Seattle", "Denver");

        when(routeRepository.count()).thenReturn(10L);
        when(routeRepository.findDistinctOriginCities()).thenReturn(originCities);
        when(routeRepository.findDistinctDestinationCities()).thenReturn(destinationCities);

        // When
        Map<String, Object> result = routeService.getRouteStats();

        // Then
        assertNotNull(result);
        assertEquals(10L, result.get("totalRoutes"));
        assertEquals(3, result.get("uniqueOriginCities"));
        assertEquals(4, result.get("uniqueDestinationCities"));
        assertNotNull(result.get("originCities"));
        assertNotNull(result.get("destinationCities"));

        verify(routeRepository).count();
        verify(routeRepository).findDistinctOriginCities();
        verify(routeRepository).findDistinctDestinationCities();
    }

    // ========== CONVENIENCE METHODS TESTS ==========

    @Test
    void getDistinctOriginCities_CallsGetOriginCities() {
        // Given
        List<String> cities = Arrays.asList("New York", "Chicago");
        when(routeRepository.findDistinctOriginCities()).thenReturn(cities);

        // When
        List<String> result = routeService.getDistinctOriginCities();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(routeRepository).findDistinctOriginCities();
    }

    @Test
    void getDistinctDestinationCities_CallsGetDestinationCities() {
        // Given
        List<String> cities = Arrays.asList("Los Angeles", "Miami");
        when(routeRepository.findDistinctDestinationCities()).thenReturn(cities);

        // When
        List<String> result = routeService.getDistinctDestinationCities();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(routeRepository).findDistinctDestinationCities();
    }

    @Test
    void getRoutesBetweenCities_CallsSearchRoutesBetweenCities() {
        // Given
        List<Route> routes = Arrays.asList(testRoute);
        when(routeRepository.findRoutesBetweenCities("New York", "Los Angeles")).thenReturn(routes);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        List<RouteResponse> result = routeService.getRoutesBetweenCities("New York", "Los Angeles");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(routeRepository).findRoutesBetweenCities("New York", "Los Angeles");
        verify(routeMapper).toResponse(testRoute);
    }

    // ========== INTEGRATION TESTS ==========

    @Test
    void completeWorkflow_CreateReadUpdateDelete_Success() {
        // Create
        when(routeMapper.toEntity(testRouteRequest)).thenReturn(testRoute);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);
        when(routeRepository.save(testRoute)).thenReturn(testRoute);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        RouteResponse created = routeService.createRoute(testRouteRequest);
        assertNotNull(created);

        // Read
        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        Optional<RouteResponse> found = routeService.getRouteById(testRouteId);
        assertTrue(found.isPresent());

        // Update
        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode("UPDATED-CODE");
        when(routeRepository.existsByRouteCode("UPDATED-CODE")).thenReturn(false);

        RouteResponse updated = routeService.updateRoute(testRouteId, updateRequest);
        assertNotNull(updated);

        // Delete
        routeService.deleteRoute(testRouteId);

        // Verify all operations were called
        verify(routeRepository, times(2)).save(testRoute); // Called twice: create + update
        verify(routeRepository, times(3)).findById(testRouteId); // Called three times: read + update + delete
        verify(routeRepository).delete(testRoute);
    }

    // ========== EDGE CASES TESTS ==========

    @Test
    void createRoute_WhitespaceOnlyDestination_ThrowsException() {
        // Given
        Route routeWithWhitespaceDestination = new Route();
        routeWithWhitespaceDestination.setRouteCode(testRouteCode);
        routeWithWhitespaceDestination.setOriginCity("New York");
        routeWithWhitespaceDestination.setDestinationCity("  \t\n  ");

        when(routeMapper.toEntity(testRouteRequest)).thenReturn(routeWithWhitespaceDestination);
        when(routeRepository.existsByRouteCode(testRouteCode)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> routeService.createRoute(testRouteRequest));

        assertEquals("Destination city is required", exception.getMessage());
    }

    @Test
    void updateRoute_NullRouteCode_DoesNotCheckDuplicate() {
        // Given
        RouteRequest updateRequest = new RouteRequest();
        updateRequest.setRouteCode(null);
        updateRequest.setOriginCity("Updated City");

        when(routeRepository.findById(testRouteId)).thenReturn(Optional.of(testRoute));
        when(routeRepository.save(testRoute)).thenReturn(testRoute);
        when(routeMapper.toResponse(testRoute)).thenReturn(testRouteResponse);

        // When
        RouteResponse result = routeService.updateRoute(testRouteId, updateRequest);

        // Then
        assertNotNull(result);
        verify(routeRepository, never()).existsByRouteCode(any());
        verify(routeRepository).save(testRoute);
    }
}
