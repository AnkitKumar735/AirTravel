package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FlightMapperTest {

    @InjectMocks
    private FlightMapper flightMapper;

    private FlightRequest flightRequest;
    private Flight flight;
    private Aircraft aircraft;
    private Route route;
    private Crew crew1;
    private Crew crew2;

    @BeforeEach
    void setUp() {
        // Setup flight request
        flightRequest = new FlightRequest();
        flightRequest.setFlightNumber("FL001");
        flightRequest.setOriginCity("New York");
        flightRequest.setDestinationCity("Los Angeles");
        flightRequest.setDepartureTime(LocalDateTime.of(2024, 1, 15, 10, 0));
        flightRequest.setArrivalTime(LocalDateTime.of(2024, 1, 15, 16, 30));
        flightRequest.setPrice(BigDecimal.valueOf(299.99));
        flightRequest.setEconomyPrice(BigDecimal.valueOf(299.99));
        flightRequest.setBusinessPrice(BigDecimal.valueOf(899.99));
        flightRequest.setFirstClassPrice(BigDecimal.valueOf(1499.99));
        flightRequest.setTotalSeats(180);
        flightRequest.setEconomySeats(150);
        flightRequest.setBusinessSeats(20);
        flightRequest.setFirstClassSeats(10);
        flightRequest.setStatus("SCHEDULED");

        // Setup aircraft
        aircraft = new Aircraft();
        aircraft.setAircraftId(1L);
        aircraft.setAircraftCode("B738");
        aircraft.setModel("Boeing 737-800");

        // Setup route
        route = new Route();
        route.setRouteId(1L);
        route.setRouteCode("NYC-LAX");
        route.setOriginAirport("JFK");
        route.setDestinationAirport("LAX");

        // Setup crew members
        crew1 = new Crew();
        crew1.setCrewId(1L);
        crew1.setCrewCode("CREW001");
        crew1.setName("Captain Smith");
        crew1.setPosition(Crew.Position.PILOT);

        crew2 = new Crew();
        crew2.setCrewId(2L);
        crew2.setCrewCode("CREW002");
        crew2.setName("Jane Doe");
        crew2.setPosition(Crew.Position.FLIGHT_ATTENDANT);

        // Setup flight entity
        flight = new Flight();
        flight.setFlightId(1L);
        flight.setFlightNumber("FL001");
        flight.setOriginCity("New York");
        flight.setDestinationCity("Los Angeles");
        flight.setDepartureTime(LocalDateTime.of(2024, 1, 15, 10, 0));
        flight.setArrivalTime(LocalDateTime.of(2024, 1, 15, 16, 30));
        flight.setPrice(BigDecimal.valueOf(299.99));
        flight.setEconomyPrice(BigDecimal.valueOf(299.99));
        flight.setBusinessPrice(BigDecimal.valueOf(899.99));
        flight.setFirstClassPrice(BigDecimal.valueOf(1499.99));
        flight.setTotalSeats(180);
        flight.setAvailableSeats(180);
        flight.setEconomySeats(150);
        flight.setBusinessSeats(20);
        flight.setFirstClassSeats(10);
        flight.setAvailableEconomySeats(150);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(10);
        flight.setStatus(Flight.FlightStatus.SCHEDULED);
        flight.setCreatedAt(LocalDateTime.now());
        flight.setUpdatedAt(LocalDateTime.now());
        flight.setAircraft(aircraft);
        flight.setRoute(route);

        Set<Crew> assignedCrew = new HashSet<>();
        assignedCrew.add(crew1);
        assignedCrew.add(crew2);
        flight.setAssignedCrew(assignedCrew);
    }

    @Test
    void testToEntity_ValidRequest_ShouldMapCorrectly() {
        // When
        Flight result = flightMapper.toEntity(flightRequest);

        // Then
        assertNotNull(result);
        assertEquals("FL001", result.getFlightNumber());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());
        assertEquals(LocalDateTime.of(2024, 1, 15, 10, 0), result.getDepartureTime());
        assertEquals(LocalDateTime.of(2024, 1, 15, 16, 30), result.getArrivalTime());
        assertEquals(BigDecimal.valueOf(299.99), result.getPrice());
        assertEquals(BigDecimal.valueOf(299.99), result.getEconomyPrice());
        assertEquals(BigDecimal.valueOf(899.99), result.getBusinessPrice());
        assertEquals(BigDecimal.valueOf(1499.99), result.getFirstClassPrice());
        assertEquals(180, result.getTotalSeats());
        assertEquals(180, result.getAvailableSeats());
        assertEquals(150, result.getEconomySeats());
        assertEquals(20, result.getBusinessSeats());
        assertEquals(10, result.getFirstClassSeats());
        assertEquals(150, result.getAvailableEconomySeats());
        assertEquals(20, result.getAvailableBusinessSeats());
        assertEquals(10, result.getAvailableFirstClassSeats());
        assertEquals(Flight.FlightStatus.SCHEDULED, result.getStatus());
    }

    @Test
    void testToEntity_NullRequest_ShouldReturnNull() {
        // When
        Flight result = flightMapper.toEntity(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToEntity_MinimalRequest_ShouldMapNonNullFields() {
        // Given
        FlightRequest minimalRequest = new FlightRequest();
        minimalRequest.setFlightNumber("FL002");
        minimalRequest.setStatus("SCHEDULED");
        // Other fields are null

        // When
        Flight result = flightMapper.toEntity(minimalRequest);

        // Then
        assertNotNull(result);
        assertEquals("FL002", result.getFlightNumber());
        assertEquals(Flight.FlightStatus.SCHEDULED, result.getStatus());
        assertNull(result.getOriginCity());
        assertNull(result.getPrice());
        assertNull(result.getTotalSeats());
    }

    @Test
    void testToResponse_ValidFlight_ShouldMapCorrectly() {
        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getFlightId());
        assertEquals("FL001", result.getFlightNumber());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());
        assertEquals(LocalDateTime.of(2024, 1, 15, 10, 0), result.getDepartureTime());
        assertEquals(LocalDateTime.of(2024, 1, 15, 16, 30), result.getArrivalTime());
        assertEquals(BigDecimal.valueOf(299.99), result.getPrice());
        assertEquals(BigDecimal.valueOf(299.99), result.getEconomyPrice());
        assertEquals(BigDecimal.valueOf(899.99), result.getBusinessPrice());
        assertEquals(BigDecimal.valueOf(1499.99), result.getFirstClassPrice());
        assertEquals(180, result.getTotalSeats());
        assertEquals(150, result.getEconomySeats());
        assertEquals(20, result.getBusinessSeats());
        assertEquals(10, result.getFirstClassSeats());
        assertEquals(180, result.getAvailableSeats());
        assertEquals("SCHEDULED", result.getStatus());
        assertNotNull(result.getCreatedAt());
        assertNotNull(result.getUpdatedAt());
    }

    @Test
    void testToResponse_NullFlight_ShouldReturnNull() {
        // When
        FlightResponse result = flightMapper.toResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponse_FlightWithAircraft_ShouldMapAircraftInfo() {
        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getAircraftId());
        assertEquals("B738", result.getAircraftCode());
        assertEquals("Boeing 737-800", result.getAircraftModel());
    }

    @Test
    void testToResponse_FlightWithoutAircraft_ShouldNotMapAircraftInfo() {
        // Given
        flight.setAircraft(null);

        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getAircraftId());
        assertNull(result.getAircraftCode());
        assertNull(result.getAircraftModel());
    }

    @Test
    void testToResponse_FlightWithRoute_ShouldMapRouteInfo() {
        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getRouteId());
        assertEquals("NYC-LAX", result.getRouteCode());
        assertEquals("JFK", result.getOriginAirport());
        assertEquals("LAX", result.getDestinationAirport());
    }

    @Test
    void testToResponse_FlightWithoutRoute_ShouldNotMapRouteInfo() {
        // Given
        flight.setRoute(null);

        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getRouteId());
        assertNull(result.getRouteCode());
        assertNull(result.getOriginAirport());
        assertNull(result.getDestinationAirport());
    }

    @Test
    void testToResponse_FlightWithCrew_ShouldMapCrewInfo() {
        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        List<FlightResponse.CrewInfo> assignedCrew = result.getAssignedCrew();
        assertNotNull(assignedCrew);
        assertEquals(2, assignedCrew.size());

        // Check if crew members are mapped correctly
        boolean foundCaptain = false;
        boolean foundAttendant = false;

        for (FlightResponse.CrewInfo crewInfo : assignedCrew) {
            if ("CREW001".equals(crewInfo.getCrewCode())) {
                assertEquals("Captain Smith", crewInfo.getName());
                assertEquals("PILOT", crewInfo.getPosition());
                foundCaptain = true;
            } else if ("CREW002".equals(crewInfo.getCrewCode())) {
                assertEquals("Jane Doe", crewInfo.getName());
                assertEquals("FLIGHT_ATTENDANT", crewInfo.getPosition());
                foundAttendant = true;
            }
        }

        assertTrue(foundCaptain);
        assertTrue(foundAttendant);
    }

    @Test
    void testToResponse_FlightWithoutCrew_ShouldMapEmptyCrewList() {
        // Given
        flight.setAssignedCrew(new HashSet<>());

        // When
        FlightResponse result = flightMapper.toResponse(flight);

        // Then
        assertNotNull(result);
        List<FlightResponse.CrewInfo> assignedCrew = result.getAssignedCrew();
        assertNotNull(assignedCrew);
        assertTrue(assignedCrew.isEmpty());
    }

    @Test
    void testUpdateEntityFromRequest_ValidInputs_ShouldUpdateEntity() {
        // Given
        Flight existingFlight = new Flight();
        existingFlight.setFlightNumber("OLD001");
        existingFlight.setPrice(BigDecimal.valueOf(100.00));

        FlightRequest updateRequest = new FlightRequest();
        updateRequest.setFlightNumber("NEW001");
        updateRequest.setOriginCity("Chicago");
        updateRequest.setPrice(BigDecimal.valueOf(350.00));
        updateRequest.setEconomyPrice(BigDecimal.valueOf(300.00));
        updateRequest.setBusinessPrice(BigDecimal.valueOf(800.00));
        updateRequest.setFirstClassPrice(BigDecimal.valueOf(1200.00));

        // When
        flightMapper.updateEntityFromRequest(existingFlight, updateRequest);

        // Then
        assertEquals("NEW001", existingFlight.getFlightNumber());
        assertEquals("Chicago", existingFlight.getOriginCity());
        assertEquals(BigDecimal.valueOf(300.00), existingFlight.getPrice()); // Price syncs with economy price in Flight entity
        assertEquals(BigDecimal.valueOf(300.00), existingFlight.getEconomyPrice());
        assertEquals(BigDecimal.valueOf(800.00), existingFlight.getBusinessPrice());
        assertEquals(BigDecimal.valueOf(1200.00), existingFlight.getFirstClassPrice());
    }

    @Test
    void testUpdateEntityFromRequest_NullEntity_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> flightMapper.updateEntityFromRequest(null, flightRequest));
    }

    @Test
    void testUpdateEntityFromRequest_NullRequest_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> flightMapper.updateEntityFromRequest(flight, null));
    }

    @Test
    void testUpdateEntityFromRequest_NullPriceFields_ShouldNotUpdateNullFields() {
        // Given
        Flight existingFlight = new Flight();
        existingFlight.setEconomyPrice(BigDecimal.valueOf(200.00));
        existingFlight.setBusinessPrice(BigDecimal.valueOf(600.00));

        FlightRequest updateRequest = new FlightRequest();
        updateRequest.setFlightNumber("UPDATED");
        // Price fields are null - should not be updated

        // When
        flightMapper.updateEntityFromRequest(existingFlight, updateRequest);

        // Then
        assertEquals("UPDATED", existingFlight.getFlightNumber());
        assertEquals(BigDecimal.valueOf(200.00), existingFlight.getEconomyPrice()); // Should remain unchanged
        assertEquals(BigDecimal.valueOf(600.00), existingFlight.getBusinessPrice()); // Should remain unchanged
    }

//    @Test
//    void testToResponseList_ValidFlights_ShouldMapAll() {
//        // Given
//        Flight flight2 = new Flight();
//        flight2.setFlightId(2L);
//        flight2.setFlightNumber("FL002");
//        flight2.setStatus(Flight.FlightStatus.CANCELLED);
//        flight2.setAssignedCrew(new HashSet<>());
//
//        List<Flight> flights = Arrays.asList(flight, flight2);
//
//        // When
//        List<FlightResponse> result = flightMapper.toResponseList(flights);
//
//        // Then
//        assertNotNull(result);
//        assertEquals(2, result.size());
//        assertEquals("FL001", result.get(0).getFlightNumber());
//        assertEquals("FL002", result.get(1).getFlightNumber());
//        assertEquals("SCHEDULED", result.get(0).getStatus());
//        assertEquals("CANCELLED", result.get(1).getStatus());
//    }

    @Test
    void testToResponseList_NullList_ShouldReturnNull() {
        // When
        List<FlightResponse> result = flightMapper.toResponseList(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponseList_EmptyList_ShouldReturnEmptyList() {
        // Given
        List<Flight> flights = Arrays.asList();

        // When
        List<FlightResponse> result = flightMapper.toResponseList(flights);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testToEntity_AllFlightStatuses_ShouldMapCorrectly() {
        // Test SCHEDULED status
        flightRequest.setStatus("SCHEDULED");
        Flight result = flightMapper.toEntity(flightRequest);
        assertEquals(Flight.FlightStatus.SCHEDULED, result.getStatus());

        // Test CANCELLED status
        flightRequest.setStatus("CANCELLED");
        result = flightMapper.toEntity(flightRequest);
        assertEquals(Flight.FlightStatus.CANCELLED, result.getStatus());

        // Test ARRIVED status
        flightRequest.setStatus("ARRIVED");
        result = flightMapper.toEntity(flightRequest);
        assertEquals(Flight.FlightStatus.ARRIVED, result.getStatus());

        // Test DELAYED status
        flightRequest.setStatus("DELAYED");
        result = flightMapper.toEntity(flightRequest);
        assertEquals(Flight.FlightStatus.DELAYED, result.getStatus());
    }

    @Test
    void testUpdateEntityFromRequest_SeatCounts_ShouldUpdateCorrectly() {
        // Given
        Flight existingFlight = new Flight();
        existingFlight.setEconomySeats(100);
        existingFlight.setBusinessSeats(15);
        existingFlight.setFirstClassSeats(5);

        FlightRequest updateRequest = new FlightRequest();
        updateRequest.setEconomySeats(120);
        updateRequest.setBusinessSeats(25);
        updateRequest.setFirstClassSeats(8);

        // When
        flightMapper.updateEntityFromRequest(existingFlight, updateRequest);

        // Then
        assertEquals(120, existingFlight.getEconomySeats());
        assertEquals(25, existingFlight.getBusinessSeats());
        assertEquals(8, existingFlight.getFirstClassSeats());
    }

    @Test
    void testToEntity_ZeroPricesAndSeats_ShouldMapCorrectly() {
        // Given
        flightRequest.setPrice(BigDecimal.ZERO);
        flightRequest.setEconomyPrice(BigDecimal.ZERO);
        flightRequest.setTotalSeats(0);
        flightRequest.setEconomySeats(0);

        // When
        Flight result = flightMapper.toEntity(flightRequest);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getPrice());
        assertEquals(BigDecimal.ZERO, result.getEconomyPrice());
        assertEquals(0, result.getTotalSeats());
        assertEquals(0, result.getEconomySeats());
    }
}
