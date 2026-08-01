package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.PassengerFlightResponse;
import com.airtravel.flight_service.entity.Aircraft;
import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.entity.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PassengerFlightMapperTest {

    @InjectMocks
    private PassengerFlightMapper passengerFlightMapper;

    private Flight flight;
    private Route route;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        // Setup aircraft
        aircraft = new Aircraft();
        aircraft.setModel("Boeing 737-800");
        aircraft.setAircraftCode("B738");

        // Setup route
        route = new Route();
        route.setOriginAirport("JFK");
        route.setDestinationAirport("LAX");

        // Setup flight
        flight = new Flight();
        flight.setFlightId(1L);
        flight.setFlightNumber("FL001");
        flight.setOriginCity("New York");
        flight.setDestinationCity("Los Angeles");
        flight.setDepartureTime(LocalDateTime.of(2024, 1, 15, 10, 0));
        flight.setArrivalTime(LocalDateTime.of(2024, 1, 15, 16, 30));
        flight.setStatus(Flight.FlightStatus.SCHEDULED);
        flight.setEconomyPrice(BigDecimal.valueOf(299.99));
        flight.setBusinessPrice(BigDecimal.valueOf(899.99));
        flight.setFirstClassPrice(BigDecimal.valueOf(1499.99));
        flight.setAvailableEconomySeats(100);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(8);
        flight.setEconomySeats(150);
        flight.setBusinessSeats(30);
        flight.setFirstClassSeats(10);
        flight.setRoute(route);
        flight.setAircraft(aircraft);
    }

    @Test
    void testToPassengerResponse_ValidFlight_ShouldMapCorrectly() {
        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getFlightId());
        assertEquals("FL001", result.getFlightNumber());
        assertEquals("New York", result.getOriginCity());
        assertEquals("Los Angeles", result.getDestinationCity());
        assertEquals(LocalDateTime.of(2024, 1, 15, 10, 0), result.getDepartureTime());
        assertEquals(LocalDateTime.of(2024, 1, 15, 16, 30), result.getArrivalTime());
        assertEquals("SCHEDULED", result.getStatus());
        assertEquals("JFK", result.getOriginAirport());
        assertEquals("LAX", result.getDestinationAirport());
        assertEquals("Boeing 737-800", result.getAircraftModel());
        assertEquals("B738", result.getAircraftCode());
        assertEquals(BigDecimal.valueOf(299.99), result.getEconomyPrice());
        assertEquals(BigDecimal.valueOf(899.99), result.getBusinessPrice());
        assertEquals(BigDecimal.valueOf(1499.99), result.getFirstClassPrice());
        assertEquals(100, result.getEconomySeatsAvailable());
        assertEquals(20, result.getBusinessSeatsAvailable());
        assertEquals(8, result.getFirstClassSeatsAvailable());
        assertEquals("6h 30m", result.getDuration());
    }

    @Test
    void testToPassengerResponse_NullFlight_ShouldReturnNull() {
        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToPassengerResponse_FlightWithoutRoute_ShouldMapWithoutAirports() {
        // Given
        flight.setRoute(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getOriginAirport());
        assertNull(result.getDestinationAirport());
    }

    @Test
    void testToPassengerResponse_FlightWithoutAircraft_ShouldMapWithoutAircraftInfo() {
        // Given
        flight.setAircraft(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getAircraftModel());
        assertNull(result.getAircraftCode());
    }

    @Test
    void testToPassengerResponse_NullStatus_ShouldReturnNullStatus() {
        // Given
        flight.setStatus(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getStatus());
    }

    @Test
    void testToPassengerResponse_ClassDetails_ShouldMapCorrectly() {
        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        Map<String, Object> classDetails = result.getClassDetails();
        assertNotNull(classDetails);

        // Check economy class details
        @SuppressWarnings("unchecked")
        Map<String, Object> economyDetails = (Map<String, Object>) classDetails.get("ECONOMY");
        assertNotNull(economyDetails);
        assertEquals(BigDecimal.valueOf(299.99), economyDetails.get("price"));
        assertEquals(100, economyDetails.get("available"));
        assertEquals(150, economyDetails.get("total"));

        // Check business class details
        @SuppressWarnings("unchecked")
        Map<String, Object> businessDetails = (Map<String, Object>) classDetails.get("BUSINESS");
        assertNotNull(businessDetails);
        assertEquals(BigDecimal.valueOf(899.99), businessDetails.get("price"));
        assertEquals(20, businessDetails.get("available"));
        assertEquals(30, businessDetails.get("total"));

        // Check first class details
        @SuppressWarnings("unchecked")
        Map<String, Object> firstClassDetails = (Map<String, Object>) classDetails.get("FIRST_CLASS");
        assertNotNull(firstClassDetails);
        assertEquals(BigDecimal.valueOf(1499.99), firstClassDetails.get("price"));
        assertEquals(8, firstClassDetails.get("available"));
        assertEquals(10, firstClassDetails.get("total"));
    }

    @Test
    void testToPassengerResponse_DurationCalculation_ShouldBeCorrect() {
        // Given - 2 hours 45 minutes flight
        flight.setDepartureTime(LocalDateTime.of(2024, 1, 15, 14, 0));
        flight.setArrivalTime(LocalDateTime.of(2024, 1, 15, 16, 45));

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertEquals("2h 45m", result.getDuration());
    }

    @Test
    void testToPassengerResponse_NullDeparture_ShouldNotSetDuration() {
        // Given
        flight.setDepartureTime(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getDuration());
    }

    @Test
    void testToPassengerResponse_NullArrival_ShouldNotSetDuration() {
        // Given
        flight.setArrivalTime(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getDuration());
    }

    @Test
    void testToPassengerResponse_ZeroDuration_ShouldMapCorrectly() {
        // Given - same departure and arrival time
        LocalDateTime time = LocalDateTime.of(2024, 1, 15, 10, 0);
        flight.setDepartureTime(time);
        flight.setArrivalTime(time);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertEquals("0h 0m", result.getDuration());
    }

    @Test
    void testToPassengerResponse_LongDuration_ShouldMapCorrectly() {
        // Given - 15 hours 30 minutes flight
        flight.setDepartureTime(LocalDateTime.of(2024, 1, 15, 8, 0));
        flight.setArrivalTime(LocalDateTime.of(2024, 1, 15, 23, 30));

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertEquals("15h 30m", result.getDuration());
    }

    @Test
    void testToPassengerResponseList_ValidFlights_ShouldMapAll() {
        // Given
        Flight flight2 = new Flight();
        flight2.setFlightId(2L);
        flight2.setFlightNumber("FL002");
        flight2.setOriginCity("Chicago");
        flight2.setDestinationCity("Miami");
        flight2.setStatus(Flight.FlightStatus.SCHEDULED);

        List<Flight> flights = Arrays.asList(flight, flight2);

        // When
        List<PassengerFlightResponse> result = passengerFlightMapper.toPassengerResponseList(flights);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("FL001", result.get(0).getFlightNumber());
        assertEquals("FL002", result.get(1).getFlightNumber());
    }

    @Test
    void testToPassengerResponseList_NullList_ShouldReturnNull() {
        // When
        List<PassengerFlightResponse> result = passengerFlightMapper.toPassengerResponseList(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToPassengerResponseList_EmptyList_ShouldReturnEmptyList() {
        // Given
        List<Flight> flights = Arrays.asList();

        // When
        List<PassengerFlightResponse> result = passengerFlightMapper.toPassengerResponseList(flights);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testToPassengerResponse_ZeroSeatsAvailable_ShouldMapCorrectly() {
        // Given
        flight.setAvailableEconomySeats(0);
        flight.setAvailableBusinessSeats(0);
        flight.setAvailableFirstClassSeats(0);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getEconomySeatsAvailable());
        assertEquals(0, result.getBusinessSeatsAvailable());
        assertEquals(0, result.getFirstClassSeatsAvailable());
    }

    @Test
    void testToPassengerResponse_NullPrices_ShouldMapNullPrices() {
        // Given
        flight.setEconomyPrice(null);
        flight.setBusinessPrice(null);
        flight.setFirstClassPrice(null);

        // When
        PassengerFlightResponse result = passengerFlightMapper.toPassengerResponse(flight);

        // Then
        assertNotNull(result);
        assertNull(result.getEconomyPrice());
        assertNull(result.getBusinessPrice());
        assertNull(result.getFirstClassPrice());

        // Check class details also have null prices
        Map<String, Object> classDetails = result.getClassDetails();
        @SuppressWarnings("unchecked")
        Map<String, Object> economyDetails = (Map<String, Object>) classDetails.get("ECONOMY");
        assertNull(economyDetails.get("price"));
    }
}
