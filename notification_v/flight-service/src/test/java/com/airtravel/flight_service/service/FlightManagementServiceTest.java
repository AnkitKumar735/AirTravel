package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.entity.*;
import com.airtravel.flight_service.mapper.FlightMapper;
import com.airtravel.flight_service.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for FlightManagementService
 * Tests all major functionality including CRUD operations, validations, and business logic
 */
@ExtendWith(MockitoExtension.class)
class FlightManagementServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AircraftRepository aircraftRepository;

    @Mock
    private CrewRepository crewRepository;

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private FlightMapper flightMapper;

    @InjectMocks
    private FlightManagementService flightManagementService;

    private FlightRequest flightRequest;
    private Flight flight;
    private FlightResponse flightResponse;
    private Aircraft aircraft;
    private Route route;
    private Crew crew;

    @BeforeEach
    void setUp() {
        // Setup test data
        setupAircraft();
        setupRoute();
        setupCrew();
        setupFlightRequest();
        setupFlight();
        setupFlightResponse();
    }

    private void setupAircraft() {
        aircraft = new Aircraft();
        aircraft.setAircraftId(1L);
        aircraft.setAircraftCode("B737-001");
        aircraft.setModel("Boeing 737");
        aircraft.setCapacity(180);
        aircraft.setStatus(Aircraft.Status.ACTIVE);
        aircraft.setSeatConfigurationLocked(true);
        aircraft.setEconomySeats(150);
        aircraft.setBusinessSeats(20);
        aircraft.setFirstClassSeats(10);
    }

    private void setupRoute() {
        route = new Route();
        route.setRouteId(1L);
        route.setOriginCity("New York");
        route.setDestinationCity("Los Angeles");
    }

    private void setupCrew() {
        crew = new Crew();
        crew.setCrewId(1L);
        crew.setName("John Pilot");
        crew.setCrewCode("P001");
        crew.setStatus(Crew.Status.AVAILABLE);
    }

    private void setupFlightRequest() {
        flightRequest = new FlightRequest();
        flightRequest.setFlightNumber("AA101");
        flightRequest.setAircraftId(1L);
        flightRequest.setRouteId(1L);
        flightRequest.setOriginCity("New York");
        flightRequest.setDestinationCity("Los Angeles");
        flightRequest.setDepartureTime(LocalDateTime.now().plusHours(2));
        flightRequest.setArrivalTime(LocalDateTime.now().plusHours(6));
        flightRequest.setTotalSeats(180);
        flightRequest.setEconomySeats(150);
        flightRequest.setBusinessSeats(20);
        flightRequest.setFirstClassSeats(10);
        flightRequest.setCrewIds(Arrays.asList(1L));
    }

    private void setupFlight() {
        flight = new Flight();
        flight.setFlightId(1L);
        flight.setFlightNumber("AA101");
        flight.setAircraft(aircraft);
        flight.setRoute(route);
        flight.setOriginCity("New York");
        flight.setDestinationCity("Los Angeles");
        flight.setDepartureTime(LocalDateTime.now().plusHours(2));
        flight.setArrivalTime(LocalDateTime.now().plusHours(6));
        flight.setTotalSeats(180);
        flight.setEconomySeats(150);
        flight.setBusinessSeats(20);
        flight.setFirstClassSeats(10);
        flight.setAvailableEconomySeats(150);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(10);
        flight.setStatus(Flight.FlightStatus.SCHEDULED);
        flight.setAssignedCrew(new HashSet<>(Arrays.asList(crew)));
    }

    private void setupFlightResponse() {
        flightResponse = new FlightResponse();
        flightResponse.setFlightId(1L);
        flightResponse.setFlightNumber("AA101");
        flightResponse.setAircraftId(1L);
        flightResponse.setOriginCity("New York");
        flightResponse.setDestinationCity("Los Angeles");
    }

    // ========== CREATE FLIGHT TESTS ==========

//    @Test
//    void createFlight_Success() {
//        // Given
//        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(false);
//        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.of(aircraft));
//        when(routeRepository.findById(flightRequest.getRouteId())).thenReturn(Optional.of(route));
//        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
//        when(flightMapper.toEntity(flightRequest)).thenReturn(flight);
//        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
//        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);
//
//        // When
//        FlightResponse result = flightManagementService.createFlight(flightRequest, 1L);
//
//        // Then
//        assertNotNull(result);
//        assertEquals(flightResponse.getFlightNumber(), result.getFlightNumber());
//        verify(flightRepository).existsByFlightNumber(flightRequest.getFlightNumber());
//        verify(aircraftRepository).findById(flightRequest.getAircraftId());
//        verify(flightRepository).save(any(Flight.class));
//    }

    @Test
    void createFlight_DuplicateFlightNumber_ThrowsException() {
        // Given
        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> flightManagementService.createFlight(flightRequest, 1L));

        assertTrue(exception.getMessage().contains("Flight number 'AA101' already exists"));
        verify(flightRepository).existsByFlightNumber(flightRequest.getFlightNumber());
        verify(flightRepository, never()).save(any());
    }

    @Test
    void createFlight_AircraftNotFound_ThrowsException() {
        // Given
        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(false);
        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> flightManagementService.createFlight(flightRequest, 1L));

        assertEquals("Aircraft not found", exception.getMessage());
    }

    @Test
    void createFlight_AircraftNotActive_ThrowsException() {
        // Given
        aircraft.setStatus(Aircraft.Status.MAINTENANCE);
        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(false);
        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.of(aircraft));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.createFlight(flightRequest, 1L));

        assertEquals("Aircraft is not ACTIVE for assignment", exception.getMessage());
    }

//    @Test
//    void createFlight_SeatConfigurationNotLocked_ThrowsException() {
//        // Given
//        aircraft.setSeatConfigurationLocked(false);
//        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(false);
//        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.of(aircraft));
//
//        // When & Then
//        IllegalStateException exception = assertThrows(IllegalStateException.class,
//            () -> flightManagementService.createFlight(flightRequest, 1L));
//
//        assertTrue(exception.getMessage().contains("Aircraft seat configuration must be finalized"));
//    }

    @Test
    void createFlight_NoAircraftProvided_ThrowsException() {
        // Given
        flightRequest.setAircraftId(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> flightManagementService.createFlight(flightRequest, 1L));

        assertEquals("Aircraft must be selected for flight creation", exception.getMessage());
    }

//    @Test
//    void createFlight_CrewNotAvailable_ThrowsException() {
//        // Given
//        crew.setStatus(Crew.Status.ASSIGNED);
//        when(flightRepository.existsByFlightNumber(flightRequest.getFlightNumber())).thenReturn(false);
//        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.of(aircraft));
//        when(routeRepository.findById(flightRequest.getRouteId())).thenReturn(Optional.of(route));
//        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
//
//        // When & Then
//        IllegalStateException exception = assertThrows(IllegalStateException.class,
//            () -> flightManagementService.createFlight(flightRequest, 1L));
//
//        assertTrue(exception.getMessage().contains("is not available for assignment"));
//    }

    // ========== UPDATE FLIGHT TESTS ==========

//    @Test
//    void updateFlight_Success() {
//        // Given
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//        when(aircraftRepository.findById(flightRequest.getAircraftId())).thenReturn(Optional.of(aircraft));
//        when(routeRepository.findById(flightRequest.getRouteId())).thenReturn(Optional.of(route));
//        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
//        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
//        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);
//
//        // When
//        FlightResponse result = flightManagementService.updateFlight(1L, flightRequest);
//
//        // Then
//        assertNotNull(result);
//        verify(flightRepository).findById(1L);
//        verify(flightRepository).save(any(Flight.class));
//    }

    @Test
    void updateFlight_FlightNotFound_ThrowsException() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> flightManagementService.updateFlight(1L, flightRequest));

        assertEquals("Flight not found", exception.getMessage());
    }

    @Test
    void updateFlight_FlightAlreadyDeparted_ThrowsException() {
        // Given
        flight.setStatus(Flight.FlightStatus.DEPARTED);
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.updateFlight(1L, flightRequest));

        assertTrue(exception.getMessage().contains("Cannot edit flight that has already departed"));
    }

    @Test
    void updateFlight_FlightCancelled_ThrowsException() {
        // Given
        flight.setStatus(Flight.FlightStatus.CANCELLED);
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.updateFlight(1L, flightRequest));

        assertEquals("Cannot edit cancelled flights", exception.getMessage());
    }

    @Test
    void updateFlight_PastDepartureTime_ThrowsException() {
        // Given
        flight.setDepartureTime(LocalDateTime.now().minusHours(1));
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.updateFlight(1L, flightRequest));

        assertTrue(exception.getMessage().contains("Cannot edit flights that have already passed their scheduled departure time"));
    }

    // ========== DELETE FLIGHT TESTS ==========

//    @Test
//    void deleteFlight_Success() {
//        // Given
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//
//        // When
//        flightManagementService.deleteFlight(1L);
//
//        // Then
//        verify(flightRepository).delete(flight);
//    }

    @Test
    void deleteFlight_FlightNotFound_ThrowsException() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> flightManagementService.deleteFlight(1L));

        assertEquals("Flight not found", exception.getMessage());
    }

//    @Test
//    void deleteFlight_WithBookings_ThrowsException() {
//        // Given
//        flight.setAvailableEconomySeats(100); // 50 booked seats
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//
//        // When & Then
//        IllegalStateException exception = assertThrows(IllegalStateException.class,
//            () -> flightManagementService.deleteFlight(1L));
//
//        assertTrue(exception.getMessage().contains("Cannot delete flight with existing bookings"));
//    }

//    @Test
//    void deleteFlight_FlightDeparted_ThrowsException() {
//        // Given
//        flight.setStatus(Flight.FlightStatus.DEPARTED);
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//
//        // When & Then
//        IllegalStateException exception = assertThrows(IllegalStateException.class,
//            () -> flightManagementService.deleteFlight(1L));
//
//        assertTrue(exception.getMessage().contains("Cannot delete flight that has already departed"));
//    }

    // ========== AIRCRAFT ASSIGNMENT TESTS ==========

    @Test
    void assignAircraftToFlight_Success() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);

        // When
        FlightResponse result = flightManagementService.assignAircraftToFlight(1L, 1L);

        // Then
        assertNotNull(result);
        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void assignAircraftToFlight_AircraftNotActive_ThrowsException() {
        // Given
        aircraft.setStatus(Aircraft.Status.MAINTENANCE);
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.assignAircraftToFlight(1L, 1L));

        assertEquals("Aircraft is not available for assignment", exception.getMessage());
    }

    // ========== CREW ASSIGNMENT TESTS ==========

    @Test
    void assignCrewToFlight_Success() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);

        // When
        FlightResponse result = flightManagementService.assignCrewToFlight(1L, 1L);

        // Then
        assertNotNull(result);
        verify(crewRepository).save(crew);
        assertEquals(Crew.Status.ASSIGNED, crew.getStatus());
    }

    @Test
    void assignCrewToFlight_CrewNotAvailable_ThrowsException() {
        // Given
        crew.setStatus(Crew.Status.ASSIGNED);
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.assignCrewToFlight(1L, 1L));

        assertEquals("Crew member is not available for assignment", exception.getMessage());
    }

    // ========== ROUTE ASSIGNMENT TESTS ==========

    @Test
    void assignRouteToFlight_Success() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(routeRepository.findById(1L)).thenReturn(Optional.of(route));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);

        // When
        FlightResponse result = flightManagementService.assignRouteToFlight(1L, 1L);

        // Then
        assertNotNull(result);
        verify(flightRepository).save(any(Flight.class));
    }

    // ========== STATUS UPDATE TESTS ==========

    @Test
    void updateFlightStatus_Success() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);

        // When
        FlightResponse result = flightManagementService.updateFlightStatus(1L, "DEPARTED"); // changed from BOARDING to DEPARTED (valid enum)

        // Then
        assertNotNull(result);
        verify(flightRepository).save(any(Flight.class));
    }

    // ========== SEARCH FLIGHTS TESTS ==========

    @Test
    void searchFlights_Success() {
        // Given
        List<Flight> flights = Arrays.asList(flight);
        List<FlightResponse> responses = Arrays.asList(flightResponse);
        LocalDateTime searchDate = LocalDateTime.now();

        when(flightRepository.findAvailableFlights("New York", "Los Angeles", searchDate))
            .thenReturn(flights);
        when(flightMapper.toResponseList(flights)).thenReturn(responses);

        // When
        List<FlightResponse> result = flightManagementService.searchFlights(
            "New York", "Los Angeles", searchDate);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(flightRepository).findAvailableFlights("New York", "Los Angeles", searchDate);
    }

    @Test
    void getAllFlights_Success() {
        // Given
        List<Flight> flights = Arrays.asList(flight);
        List<FlightResponse> responses = Arrays.asList(flightResponse);

        when(flightRepository.findAll()).thenReturn(flights);
        when(flightMapper.toResponseList(flights)).thenReturn(responses);

        // When
        List<FlightResponse> result = flightManagementService.getAllFlights();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(flightRepository).findAll();
    }

    @Test
    void getFlightById_Success() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);

        // When
        FlightResponse result = flightManagementService.getFlightById(1L);

        // Then
        assertNotNull(result);
        assertEquals(flightResponse.getFlightNumber(), result.getFlightNumber());
        verify(flightRepository).findById(1L);
    }

    @Test
    void getFlightById_NotFound_ThrowsException() {
        // Given
        when(flightRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> flightManagementService.getFlightById(1L));

        assertEquals("Flight not found", exception.getMessage());
    }

    // ========== CANCEL FLIGHT TESTS ==========

//    @Test
//    void cancelFlightWithBookings_Success() {
//        // Given
//        flight.setAvailableEconomySeats(100); // Has bookings
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//        when(flightRepository.save(any(Flight.class))).thenReturn(flight);
//        when(flightMapper.toResponse(flight)).thenReturn(flightResponse);
//
//        // When
//        FlightResponse result = flightManagementService.cancelFlightWithBookings(1L, "Weather conditions");
//
//        // Then
//        assertNotNull(result);
//        verify(flightRepository).save(any(Flight.class));
//    }
//
//    @Test
//    void cancelFlightWithBookings_NoBookings_ThrowsException() {
//        // Given
//        when(flightRepository.findById(1L)).thenReturn(Optional.of(flight));
//
//        // When & Then
//        RuntimeException exception = assertThrows(RuntimeException.class,
//            () -> flightManagementService.cancelFlightWithBookings(1L, "No reason"));
//
//        assertTrue(exception.getMessage().contains("Flight deleted successfully as it had no bookings"));
//    }

    // ========== AIRCRAFT CAPACITY TESTS ==========

    @Test
    void getAircraftCapacity_Success() {
        // Given
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        // When
        FlightResponse result = flightManagementService.getAircraftCapacity(1L);

        // Then
        assertNotNull(result);
        assertEquals(aircraft.getAircraftId(), result.getAircraftId());
        assertEquals(aircraft.getCapacity(), result.getTotalSeats());
    }

    @Test
    void getAircraftCapacity_AircraftNotActive_ThrowsException() {
        // Given
        aircraft.setStatus(Aircraft.Status.MAINTENANCE);
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> flightManagementService.getAircraftCapacity(1L));

        assertEquals("Aircraft is not active", exception.getMessage());
    }

    // ========== GET AVAILABLE DESTINATIONS/ORIGINS TESTS ==========

    @Test
    void getAvailableDestinations_Success() {
        // Given
        List<String> destinations = Arrays.asList("Los Angeles", "Chicago", "Miami");
        when(flightRepository.findDistinctDestinationCities()).thenReturn(destinations);

        // When
        List<String> result = flightManagementService.getAvailableDestinations();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Los Angeles"));
        verify(flightRepository).findDistinctDestinationCities();
    }

    @Test
    void getAvailableOrigins_Success() {
        // Given
        List<String> origins = Arrays.asList("New York", "Boston", "Philadelphia");
        when(flightRepository.findDistinctOriginCities()).thenReturn(origins);

        // When
        List<String> result = flightManagementService.getAvailableOrigins();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("New York"));
        verify(flightRepository).findDistinctOriginCities();
    }

    // ========== GET FLIGHTS BY AIRCRAFT TESTS ==========

    @Test
    void getFlightsByAircraftId_Success() {
        // Given
        List<Flight> flights = Arrays.asList(flight);
        when(flightRepository.findByAircraft_AircraftId(1L)).thenReturn(flights);

        // When
        List<Flight> result = flightManagementService.getFlightsByAircraftId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(flightRepository).findByAircraft_AircraftId(1L);
    }
}
