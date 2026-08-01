package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Aircraft;
import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Comprehensive unit tests for PassengerFlightService
 * Tests all passenger flight search and booking operations
 */
@ExtendWith(MockitoExtension.class)
class PassengerFlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private PassengerFlightService passengerFlightService;

    private Flight testFlight;
    private Aircraft testAircraft;
    private final Long testFlightId = 1L;

    @BeforeEach
    void setUp() {
        setupTestData();
    }

    private void setupTestData() {
        // Setup test aircraft
        testAircraft = new Aircraft();
        testAircraft.setAircraftId(1L);
        testAircraft.setModel("Boeing 737");
        testAircraft.setManufacturer("Boeing");
        testAircraft.setCapacity(180);

        // Setup test flight
        testFlight = new Flight();
        testFlight.setFlightId(testFlightId);
        testFlight.setFlightNumber("AA101");
        testFlight.setOriginCity("NEW YORK");
        testFlight.setDestinationCity("LOS ANGELES");
        testFlight.setDepartureTime(LocalDateTime.of(2025, 10, 15, 10, 0));
        testFlight.setArrivalTime(LocalDateTime.of(2025, 10, 15, 15, 30));
        testFlight.setStatus(Flight.FlightStatus.SCHEDULED);
        testFlight.setAircraft(testAircraft);

        // Set seat configuration
        testFlight.setEconomySeats(150);
        testFlight.setBusinessSeats(20);
        testFlight.setFirstClassSeats(10);
        testFlight.setAvailableEconomySeats(150);
        testFlight.setAvailableBusinessSeats(20);
        testFlight.setAvailableFirstClassSeats(10);

        // Set pricing
        testFlight.setEconomyPrice(new BigDecimal("200.00"));
        testFlight.setBusinessPrice(new BigDecimal("500.00"));
        testFlight.setFirstClassPrice(new BigDecimal("800.00"));
    }

    // ========== SEARCH FLIGHTS TESTS ==========

//    @Test
//    void searchFlights_ValidRequest_ReturnsFlights() {
//        // Given
//        LocalDate departureDate = LocalDate.of(2025, 10, 15);
//        List<Flight> flights = Arrays.asList(testFlight);
//        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);
//
//        when(flightRepository.findAvailableFlights(
//            eq("NEW YORK"), eq("LOS ANGELES"), any(LocalDateTime.class),
//            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
//            .thenReturn(flightsPage);
//
//        // When
//        Map<String, Object> result = passengerFlightService.searchFlights(
//            "New York", "Los Angeles", departureDate, null, 2, "ECONOMY", 0, 10, "departureTime");
//
//        // Then
//        assertTrue((Boolean) result.get("success"));
//        assertNotNull(result.get("flights"));
//        assertEquals(1L, result.get("totalElements"));
//        assertEquals(0, result.get("currentPage"));
//
//        @SuppressWarnings("unchecked")
//        List<Map<String, Object>> flightResults = (List<Map<String, Object>>) result.get("flights");
//        assertEquals(1, flightResults.size());
//
//        Map<String, Object> flightResult = flightResults.get(0);
//        assertEquals(testFlightId, flightResult.get("flightId"));
//        assertEquals("AA101", flightResult.get("flightNumber"));
//        assertEquals("NEW YORK", flightResult.get("origin"));
//        assertEquals("LOS ANGELES", flightResult.get("destination"));
//    }

    @Test
    void searchFlights_InvalidPassengerCount_Zero_ReturnsError() {
        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Los Angeles", LocalDate.now(), null, 0, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Number of passengers must be between 1 and 9", result.get("message"));
    }

    @Test
    void searchFlights_InvalidPassengerCount_TooMany_ReturnsError() {
        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Los Angeles", LocalDate.now(), null, 10, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Number of passengers must be between 1 and 9", result.get("message"));
    }

//    @Test
//    void searchFlights_NoAvailableFlights_ReturnsEmptyResults() {
//        // Given
//        LocalDate departureDate = LocalDate.of(2025, 10, 15);
//        Page<Flight> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
//
//        when(flightRepository.findAvailableFlights(
//            any(String.class), any(String.class), any(LocalDateTime.class),
//            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
//            .thenReturn(emptyPage);
//
//        // When
//        Map<String, Object> result = passengerFlightService.searchFlights(
//            "New York", "Boston", departureDate, null, 2, "ECONOMY", 0, 10, "departureTime");
//
//        // Then
//        assertTrue((Boolean) result.get("success"));
//        @SuppressWarnings("unchecked")
//        List<Map<String, Object>> flights = (List<Map<String, Object>>) result.get("flights");
//        assertTrue(flights.isEmpty());
//        assertEquals(0L, result.get("totalElements"));
//    }

    @Test
    void searchFlights_InsufficientSeats_FiltersOutFlight() {
        // Given
        testFlight.setAvailableEconomySeats(1); // Only 1 seat available, but requesting 2
        LocalDate departureDate = LocalDate.of(2025, 10, 15);
        List<Flight> flights = Arrays.asList(testFlight);
        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);

        when(flightRepository.findAvailableFlights(
            any(String.class), any(String.class), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
            .thenReturn(flightsPage);

        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Los Angeles", departureDate, null, 2, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> flightResults = (List<Map<String, Object>>) result.get("flights");
        assertTrue(flightResults.isEmpty()); // Flight should be filtered out due to insufficient seats
    }

    @Test
    void searchFlights_BusinessClassRequest_ReturnsBusinessClassPricing() {
        // Given
        LocalDate departureDate = LocalDate.of(2025, 10, 15);
        List<Flight> flights = Arrays.asList(testFlight);
        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);

        when(flightRepository.findAvailableFlights(
            any(String.class), any(String.class), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
            .thenReturn(flightsPage);

        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Los Angeles", departureDate, null, 2, "BUSINESS", 0, 10, "departureTime");

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> flightResults = (List<Map<String, Object>>) result.get("flights");
        assertEquals(1, flightResults.size());

        Map<String, Object> flightResult = flightResults.get(0);
        assertEquals("Business", flightResult.get("selectedClass"));
        assertEquals(new BigDecimal("500.00"), flightResult.get("pricePerSeat"));
        assertEquals(new BigDecimal("1000.00"), flightResult.get("totalPrice")); // 2 passengers * 500
    }

    @Test
    void searchFlights_ExceptionThrown_ReturnsErrorResponse() {
        // Given
        when(flightRepository.findAvailableFlights(
            any(String.class), any(String.class), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
            .thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Los Angeles", LocalDate.now(), null, 2, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Error searching flights: Database error"));
    }

    // ========== GET FLIGHT DETAILS TESTS ==========

    @Test
    void getFlightDetails_ValidFlightId_ReturnsFlightDetails() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.of(testFlight));

        // When
        Map<String, Object> result = passengerFlightService.getFlightDetails(testFlightId);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertNotNull(result.get("flight"));

        @SuppressWarnings("unchecked")
        Map<String, Object> flightDetails = (Map<String, Object>) result.get("flight");
        assertEquals(testFlightId, flightDetails.get("flightId"));
        assertEquals("AA101", flightDetails.get("flightNumber"));
        assertEquals("NEW YORK", flightDetails.get("origin"));
        assertEquals("LOS ANGELES", flightDetails.get("destination"));
        assertEquals(Flight.FlightStatus.SCHEDULED, flightDetails.get("status"));

        // Verify aircraft details
        @SuppressWarnings("unchecked")
        Map<String, Object> aircraftDetails = (Map<String, Object>) flightDetails.get("aircraft");
        assertEquals("Boeing 737", aircraftDetails.get("model"));
        assertEquals("Boeing", aircraftDetails.get("manufacturer"));
        assertEquals(180, aircraftDetails.get("capacity"));
    }

    @Test
    void getFlightDetails_FlightNotFound_ReturnsError() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.empty());

        // When
        Map<String, Object> result = passengerFlightService.getFlightDetails(testFlightId);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Flight not found", result.get("message"));
    }

//    @Test
//    void getFlightDetails_FlightNotScheduled_ReturnsError() {
//        // Given
//        testFlight.setStatus(Flight.FlightStatus.CANCELLED);
//        when(flightRepository.findById(testFlightId)).thenReturn(Optional.of(testFlight));
//
//        // When
//        Map<String, Object> result = passengerFlightService.getFlightDetails(testFlightId);
//
//        // Then
//        assertFalse((Boolean) result.get("success"));
//        assertEquals("Flight is not available for booking", result.get("message"));
//    }

    @Test
    void getFlightDetails_FlightWithoutAircraft_ReturnsDetailsWithoutAircraft() {
        // Given
        testFlight.setAircraft(null);
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.of(testFlight));

        // When
        Map<String, Object> result = passengerFlightService.getFlightDetails(testFlightId);

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        Map<String, Object> flightDetails = (Map<String, Object>) result.get("flight");
        assertNull(flightDetails.get("aircraft"));
    }

    // ========== GET POPULAR DESTINATIONS TESTS ==========

    @Test
    void getPopularDestinations_Success_ReturnsDestinations() {
        // Given
        Object[] dest1 = {"Los Angeles", 15L};
        Object[] dest2 = {"Miami", 10L};
        List<Object[]> popularDestinations = Arrays.asList(dest1, dest2);

        when(flightRepository.findPopularDestinations()).thenReturn(popularDestinations);

        // When
        Map<String, Object> result = passengerFlightService.getPopularDestinations();

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> destinations = (List<Map<String, Object>>) result.get("destinations");
        assertEquals(2, destinations.size());

        assertEquals("Los Angeles", destinations.get(0).get("city"));
        assertEquals(15L, destinations.get(0).get("flightCount"));
        assertEquals("Miami", destinations.get(1).get("city"));
        assertEquals(10L, destinations.get(1).get("flightCount"));
    }

    @Test
    void getPopularDestinations_EmptyResults_ReturnsEmptyList() {
        // Given
        when(flightRepository.findPopularDestinations()).thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = passengerFlightService.getPopularDestinations();

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> destinations = (List<Map<String, Object>>) result.get("destinations");
        assertTrue(destinations.isEmpty());
    }

    @Test
    void getPopularDestinations_ExceptionThrown_ReturnsError() {
        // Given
        when(flightRepository.findPopularDestinations()).thenThrow(new RuntimeException("Database connection error"));

        // When
        Map<String, Object> result = passengerFlightService.getPopularDestinations();

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Database connection error", result.get("message"));
    }

    // ========== GET FLIGHT CLASSES TESTS ==========

    @Test
    void getFlightClasses_ValidFlightId_ReturnsClassInfo() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.of(testFlight));

        // When
        Map<String, Object> result = passengerFlightService.getFlightClasses(testFlightId);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals(testFlightId, result.get("flightId"));
        assertEquals("AA101", result.get("flightNumber"));
        assertNotNull(result.get("classes"));
    }

    @Test
    void getFlightClasses_FlightNotFound_ReturnsError() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.empty());

        // When
        Map<String, Object> result = passengerFlightService.getFlightClasses(testFlightId);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Flight not found", result.get("message"));
    }

    // ========== GET FLIGHT BY ID TESTS ==========

    @Test
    void getFlightById_ExistingFlight_ReturnsFlight() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.of(testFlight));

        // When
        Optional<Flight> result = passengerFlightService.getFlightById(testFlightId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testFlight, result.get());
    }

    @Test
    void getFlightById_NonExistingFlight_ReturnsEmpty() {
        // Given
        when(flightRepository.findById(testFlightId)).thenReturn(Optional.empty());

        // When
        Optional<Flight> result = passengerFlightService.getFlightById(testFlightId);

        // Then
        assertFalse(result.isPresent());
    }

    // ========== FIND AVAILABLE FLIGHTS TESTS ==========

    @Test
    void findAvailableFlights_ValidParameters_ReturnsPagedResults() {
        // Given
        LocalDateTime startTime = LocalDateTime.of(2025, 10, 15, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2025, 10, 15, 23, 59);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("departureTime"));
        Page<Flight> expectedPage = new PageImpl<>(Arrays.asList(testFlight));

        when(flightRepository.findAvailableFlights("NYC", "LAX", startTime, endTime,
                Flight.FlightStatus.SCHEDULED, pageable)).thenReturn(expectedPage);

        // When
        Page<Flight> result = passengerFlightService.findAvailableFlights("NYC", "LAX",
                startTime, endTime, Flight.FlightStatus.SCHEDULED, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testFlight, result.getContent().get(0));
    }

    // ========== HAS AVAILABLE SEATS TESTS ==========

    @Test
    void hasAvailableSeats_ValidClassSufficientSeats_ReturnsTrue() {
        // When
        boolean result = passengerFlightService.hasAvailableSeats(testFlight, "ECONOMY", 5);

        // Then
        assertTrue(result);
    }

    @Test
    void hasAvailableSeats_ValidClassInsufficientSeats_ReturnsFalse() {
        // Given
        testFlight.setAvailableEconomySeats(2);

        // When
        boolean result = passengerFlightService.hasAvailableSeats(testFlight, "ECONOMY", 5);

        // Then
        assertFalse(result);
    }

    @Test
    void hasAvailableSeats_InvalidClass_DefaultsToEconomy() {
        // When
        boolean result = passengerFlightService.hasAvailableSeats(testFlight, "INVALID_CLASS", 5);

        // Then
        assertTrue(result); // Should default to economy and return true since we have 150 economy seats
    }

    @Test
    void hasAvailableSeats_BusinessClass_ReturnsCorrectResult() {
        // When
        boolean result = passengerFlightService.hasAvailableSeats(testFlight, "BUSINESS", 15);

        // Then
        assertTrue(result); // 20 business seats available, requesting 15
    }

    @Test
    void hasAvailableSeats_FirstClass_ReturnsCorrectResult() {
        // When
        boolean result = passengerFlightService.hasAvailableSeats(testFlight, "FIRST_CLASS", 12);

        // Then
        assertFalse(result); // Only 10 first class seats available, requesting 12
    }

    // ========== GET AVAILABLE SEATS FOR CLASS TESTS ==========

    @Test
    void getAvailableSeatsForClass_EconomyClass_ReturnsEconomySeats() {
        // When
        int result = passengerFlightService.getAvailableSeatsForClass(testFlight, Flight.TravelClass.ECONOMY);

        // Then
        assertEquals(150, result);
    }

    @Test
    void getAvailableSeatsForClass_BusinessClass_ReturnsBusinessSeats() {
        // When
        int result = passengerFlightService.getAvailableSeatsForClass(testFlight, Flight.TravelClass.BUSINESS);

        // Then
        assertEquals(20, result);
    }

    @Test
    void getAvailableSeatsForClass_FirstClass_ReturnsFirstClassSeats() {
        // When
        int result = passengerFlightService.getAvailableSeatsForClass(testFlight, Flight.TravelClass.FIRST_CLASS);

        // Then
        assertEquals(10, result);
    }

    // ========== CALCULATE DURATION TESTS ==========

    @Test
    void calculateDuration_ValidTimes_ReturnsFormattedDuration() {
        // Given
        LocalDateTime departure = LocalDateTime.of(2025, 10, 15, 10, 0);
        LocalDateTime arrival = LocalDateTime.of(2025, 10, 15, 15, 30);

        // When
        String result = passengerFlightService.calculateDuration(departure, arrival);

        // Then
        assertEquals("5h 30m", result);
    }

    @Test
    void calculateDuration_SameDayShortFlight_ReturnsCorrectDuration() {
        // Given
        LocalDateTime departure = LocalDateTime.of(2025, 10, 15, 14, 15);
        LocalDateTime arrival = LocalDateTime.of(2025, 10, 15, 16, 45);

        // When
        String result = passengerFlightService.calculateDuration(departure, arrival);

        // Then
        assertEquals("2h 30m", result);
    }

    @Test
    void calculateDuration_OnlyMinutes_ReturnsCorrectDuration() {
        // Given
        LocalDateTime departure = LocalDateTime.of(2025, 10, 15, 14, 15);
        LocalDateTime arrival = LocalDateTime.of(2025, 10, 15, 14, 45);

        // When
        String result = passengerFlightService.calculateDuration(departure, arrival);

        // Then
        assertEquals("0h 30m", result);
    }

    @Test
    void calculateDuration_NullDeparture_ReturnsNA() {
        // Given
        LocalDateTime arrival = LocalDateTime.of(2025, 10, 15, 15, 30);

        // When
        String result = passengerFlightService.calculateDuration(null, arrival);

        // Then
        assertEquals("N/A", result);
    }

    @Test
    void calculateDuration_NullArrival_ReturnsNA() {
        // Given
        LocalDateTime departure = LocalDateTime.of(2025, 10, 15, 10, 0);

        // When
        String result = passengerFlightService.calculateDuration(departure, null);

        // Then
        assertEquals("N/A", result);
    }

    @Test
    void calculateDuration_BothNull_ReturnsNA() {
        // When
        String result = passengerFlightService.calculateDuration(null, null);

        // Then
        assertEquals("N/A", result);
    }

    // ========== INTEGRATION TESTS ==========

//    @Test
//    void searchFlights_CompleteWorkflow_AllClassesAvailable() {
//        // Given
//        LocalDate departureDate = LocalDate.of(2025, 10, 15);
//        List<Flight> flights = Arrays.asList(testFlight);
//        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);
//
//        when(flightRepository.findAvailableFlights(
//            any(String.class), any(String.class), any(LocalDateTime.class),
//            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
//            .thenReturn(flightsPage);
//
//        // When
//        Map<String, Object> result = passengerFlightService.searchFlights(
//            "New York", "Los Angeles", departureDate, null, 1, "ECONOMY", 0, 10, "departureTime");
//
//        // Then
//        assertTrue((Boolean) result.get("success"));
//        @SuppressWarnings("unchecked")
//        List<Map<String, Object>> flightResults = (List<Map<String, Object>>) result.get("flights");
//        assertEquals(1, flightResults.size());
//
//        Map<String, Object> flightResult = flightResults.get(0);
//        assertTrue((Boolean) flightResult.get("canBook"));
//        assertEquals("5h 30m", flightResult.get("duration"));
//        assertNotNull(flightResult.get("classOptions"));
//
//        // Verify search criteria are included
//        @SuppressWarnings("unchecked")
//        Map<String, Object> searchCriteria = (Map<String, Object>) result.get("searchCriteria");
//        assertEquals("New York", searchCriteria.get("origin"));
//        assertEquals("Los Angeles", searchCriteria.get("destination"));
//        assertEquals(1, searchCriteria.get("passengers"));
//        assertEquals("ECONOMY", searchCriteria.get("travelClass"));
//    }

    @Test
    void passengerFlightService_ErrorHandling_AllMethodsHandleExceptions() {
        // Test that all methods handle exceptions gracefully
        when(flightRepository.findById(any())).thenThrow(new RuntimeException("DB Error"));
        when(flightRepository.findPopularDestinations()).thenThrow(new RuntimeException("DB Error"));

        // getFlightDetails handles exceptions
        Map<String, Object> detailsResult = passengerFlightService.getFlightDetails(1L);
        assertFalse((Boolean) detailsResult.get("success"));

        // getPopularDestinations handles exceptions
        Map<String, Object> popularResult = passengerFlightService.getPopularDestinations();
        assertFalse((Boolean) popularResult.get("success"));

        // getFlightClasses handles exceptions
        Map<String, Object> classesResult = passengerFlightService.getFlightClasses(1L);
        assertFalse((Boolean) classesResult.get("success"));
    }

    // ========== EDGE CASES TESTS ==========

    @Test
    void searchFlights_LongFlightDuration_CalculatesCorrectly() {
        // Given - International flight with long duration
        testFlight.setDepartureTime(LocalDateTime.of(2025, 10, 15, 8, 0));
        testFlight.setArrivalTime(LocalDateTime.of(2025, 10, 16, 14, 30)); // Next day arrival

        LocalDate departureDate = LocalDate.of(2025, 10, 15);
        List<Flight> flights = Arrays.asList(testFlight);
        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);

        when(flightRepository.findAvailableFlights(
            any(String.class), any(String.class), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
            .thenReturn(flightsPage);

        // When
        Map<String, Object> result = passengerFlightService.searchFlights(
            "New York", "Tokyo", departureDate, null, 1, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertTrue((Boolean) result.get("success"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> flightResults = (List<Map<String, Object>>) result.get("flights");
        Map<String, Object> flightResult = flightResults.get(0);
        assertEquals("30h 30m", flightResult.get("duration"));
    }

    @Test
    void searchFlights_CaseInsensitiveOriginDestination_WorksCorrectly() {
        // Given
        LocalDate departureDate = LocalDate.of(2025, 10, 15);
        List<Flight> flights = Arrays.asList(testFlight);
        Page<Flight> flightsPage = new PageImpl<>(flights, PageRequest.of(0, 10), 1);

        when(flightRepository.findAvailableFlights(
            eq("NEW YORK"), eq("LOS ANGELES"), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class)))
            .thenReturn(flightsPage);

        // When - Using mixed case input
        Map<String, Object> result = passengerFlightService.searchFlights(
            "new york", "los angeles", departureDate, null, 1, "ECONOMY", 0, 10, "departureTime");

        // Then
        assertTrue((Boolean) result.get("success"));
        verify(flightRepository).findAvailableFlights(
            eq("NEW YORK"), eq("LOS ANGELES"), any(LocalDateTime.class),
            any(LocalDateTime.class), eq(Flight.FlightStatus.SCHEDULED), any(Pageable.class));
    }
}
