package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for FlightSeatService
 * Tests all seat management functionality including booking, releasing, and availability checks
 */
@ExtendWith(MockitoExtension.class)
class FlightSeatServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightSeatService flightSeatService;

    private Flight flight;
    private final Long flightId = 1L;

    @BeforeEach
    void setUp() {
        setupFlight();
    }

    private void setupFlight() {
        flight = new Flight();
        flight.setFlightId(flightId);
        flight.setFlightNumber("AA101");
        flight.setOriginCity("New York");
        flight.setDestinationCity("Los Angeles");
        flight.setDepartureTime(LocalDateTime.now().plusHours(2));
        flight.setArrivalTime(LocalDateTime.now().plusHours(6));
        flight.setStatus(Flight.FlightStatus.SCHEDULED);

        // Set up seat configuration
        flight.setEconomySeats(150);
        flight.setBusinessSeats(20);
        flight.setFirstClassSeats(10);
        flight.setAvailableEconomySeats(150);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(10);
        flight.setTotalSeats(180);
        flight.setAvailableSeats(180);

        // Set up pricing
        flight.setEconomyPrice(new BigDecimal("200.00"));
        flight.setBusinessPrice(new BigDecimal("500.00"));
        flight.setFirstClassPrice(new BigDecimal("800.00"));
        flight.setPrice(new BigDecimal("200.00"));
    }

    // ========== BOOK SEATS TESTS ==========

    @Test
    void bookSeats_EconomyClass_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", 5);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Seats booked successfully", result.get("message"));
        assertEquals(flightId, result.get("flightId"));
        assertEquals("Economy", result.get("travelClass"));
        assertEquals(5, result.get("seatsBooked"));
        assertEquals(145, result.get("remainingSeats"));
        assertEquals(145, flight.getAvailableEconomySeats());

        verify(flightRepository).findById(flightId);
        verify(flightRepository).save(flight);
    }

    @Test
    void bookSeats_BusinessClass_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "BUSINESS", 3);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Seats booked successfully", result.get("message"));
        assertEquals("Business", result.get("travelClass"));
        assertEquals(3, result.get("seatsBooked"));
        assertEquals(17, result.get("remainingSeats"));
        assertEquals(17, flight.getAvailableBusinessSeats());
    }

    @Test
    void bookSeats_FirstClass_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "FIRST_CLASS", 2);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Seats booked successfully", result.get("message"));
        assertEquals("First Class", result.get("travelClass"));
        assertEquals(2, result.get("seatsBooked"));
        assertEquals(8, result.get("remainingSeats"));
        assertEquals(8, flight.getAvailableFirstClassSeats());
    }

    @Test
    void bookSeats_FlightNotFound_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Flight not found"));
        verify(flightRepository).findById(flightId);
        verify(flightRepository, never()).save(any());
    }

    @Test
    void bookSeats_InvalidTravelClass_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "PREMIUM", 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid travel class: PREMIUM"));
    }

    @Test
    void bookSeats_NullTravelClass_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, null, 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    @Test
    void bookSeats_NullSeatsToBook_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", null);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    @Test
    void bookSeats_ZeroSeats_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", 0);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    @Test
    void bookSeats_NegativeSeats_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", -5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    @Test
    void bookSeats_NotEnoughSeatsAvailable_ReturnsError() {
        // Given
        flight.setAvailableEconomySeats(3); // Only 3 seats available
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "ECONOMY", 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Not enough seats available in Economy"));
    }

    @Test
    void bookSeats_CaseInsensitiveTravelClass_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.bookSeats(flightId, "economy", 2);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Economy", result.get("travelClass"));
    }

    // ========== RELEASE SEATS TESTS ==========

    @Test
    void releaseSeats_EconomyClass_Success() {
        // Given
        flight.setAvailableEconomySeats(145); // Some seats already booked
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, "ECONOMY", 5);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Seats released successfully", result.get("message"));
        assertEquals(flightId, result.get("flightId"));
        assertEquals("Economy", result.get("travelClass"));
        assertEquals(5, result.get("seatsReleased"));
        assertEquals(150, result.get("availableSeats"));
        assertEquals(150, flight.getAvailableEconomySeats());

        verify(flightRepository).findById(flightId);
        verify(flightRepository).save(flight);
    }

    @Test
    void releaseSeats_BusinessClass_Success() {
        // Given
        flight.setAvailableBusinessSeats(17); // Some seats already booked
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, "BUSINESS", 3);

        // Then
        assertTrue((Boolean) result.get("success"));
        assertEquals("Business", result.get("travelClass"));
        assertEquals(3, result.get("seatsReleased"));
        assertEquals(20, result.get("availableSeats"));
        assertEquals(20, flight.getAvailableBusinessSeats());
    }

    @Test
    void releaseSeats_FlightNotFound_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, "ECONOMY", 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Flight not found"));
    }

    @Test
    void releaseSeats_InvalidTravelClass_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, "INVALID", 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid travel class: INVALID"));
    }

    @Test
    void releaseSeats_NullParameters_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, null, 5);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    @Test
    void releaseSeats_ZeroSeats_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.releaseSeats(flightId, "ECONOMY", 0);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Invalid request parameters"));
    }

    // ========== GET FLIGHT DETAILS FOR BOOKING TESTS ==========

    @Test
    void getFlightDetailsForBooking_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.getFlightDetailsForBooking(flightId);

        // Then
        assertTrue((Boolean) result.get("success"));

        @SuppressWarnings("unchecked")
        Map<String, Object> flightDetails = (Map<String, Object>) result.get("flight");
        assertEquals(flightId, flightDetails.get("flightId"));
        assertEquals("AA101", flightDetails.get("flightNumber"));
        assertEquals("New York", flightDetails.get("origin"));
        assertEquals("Los Angeles", flightDetails.get("destination"));
        assertEquals("SCHEDULED", flightDetails.get("status"));
        assertNotNull(flightDetails.get("departureTime"));
        assertNotNull(flightDetails.get("arrivalTime"));
        assertNotNull(flightDetails.get("classAvailability"));

        verify(flightRepository).findById(flightId);
    }

    @Test
    void getFlightDetailsForBooking_FlightNotFound_ReturnsError() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        Map<String, Object> result = flightSeatService.getFlightDetailsForBooking(flightId);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertTrue(result.get("message").toString().contains("Flight not found"));
    }

    @Test
    void getFlightDetailsForBooking_FlightNotScheduled_ReturnsError() {
        // Given
        flight.setStatus(Flight.FlightStatus.CANCELLED);
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.getFlightDetailsForBooking(flightId);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Flight is not available for booking", result.get("message"));
    }

    @Test
    void getFlightDetailsForBooking_FlightDeparted_ReturnsError() {
        // Given
        flight.setStatus(Flight.FlightStatus.DEPARTED);
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Map<String, Object> result = flightSeatService.getFlightDetailsForBooking(flightId);

        // Then
        assertFalse((Boolean) result.get("success"));
        assertEquals("Flight is not available for booking", result.get("message"));
    }

    // ========== GET FLIGHT BY ID TESTS ==========

    @Test
    void getFlightById_Success() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        Optional<Flight> result = flightSeatService.getFlightById(flightId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(flight, result.get());
        verify(flightRepository).findById(flightId);
    }

    @Test
    void getFlightById_NotFound() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        Optional<Flight> result = flightSeatService.getFlightById(flightId);

        // Then
        assertFalse(result.isPresent());
        verify(flightRepository).findById(flightId);
    }

    // ========== CHECK SEAT AVAILABILITY TESTS ==========

    @Test
    void checkSeatAvailability_EconomyClass_Available() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "ECONOMY", 10);

        // Then
        assertTrue(result);
        verify(flightRepository).findById(flightId);
    }

    @Test
    void checkSeatAvailability_EconomyClass_NotAvailable() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "ECONOMY", 200);

        // Then
        assertFalse(result);
    }

    @Test
    void checkSeatAvailability_FlightNotFound() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "ECONOMY", 10);

        // Then
        assertFalse(result);
    }

    @Test
    void checkSeatAvailability_InvalidTravelClass() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "INVALID", 10);

        // Then
        assertFalse(result);
    }

    @Test
    void checkSeatAvailability_BusinessClass_Available() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "BUSINESS", 5);

        // Then
        assertTrue(result);
    }

    @Test
    void checkSeatAvailability_FirstClass_Available() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        boolean result = flightSeatService.checkSeatAvailability(flightId, "FIRST_CLASS", 3);

        // Then
        assertTrue(result);
    }

    // ========== GET AVAILABLE SEATS FOR CLASS TESTS ==========

    @Test
    void getAvailableSeatsForClass_EconomyClass() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "ECONOMY");

        // Then
        assertEquals(150, result);
        verify(flightRepository).findById(flightId);
    }

    @Test
    void getAvailableSeatsForClass_BusinessClass() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "BUSINESS");

        // Then
        assertEquals(20, result);
    }

    @Test
    void getAvailableSeatsForClass_FirstClass() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "FIRST_CLASS");

        // Then
        assertEquals(10, result);
    }

    @Test
    void getAvailableSeatsForClass_FlightNotFound() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.empty());

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "ECONOMY");

        // Then
        assertEquals(0, result);
    }

    @Test
    void getAvailableSeatsForClass_InvalidTravelClass() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "INVALID");

        // Then
        assertEquals(0, result);
    }

    @Test
    void getAvailableSeatsForClass_CaseInsensitive() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));

        // When
        int result = flightSeatService.getAvailableSeatsForClass(flightId, "economy");

        // Then
        assertEquals(150, result);
    }

    // ========== INTEGRATION TESTS ==========

    @Test
    void bookAndReleaseSeats_IntegrationTest() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When - Book seats
        Map<String, Object> bookResult = flightSeatService.bookSeats(flightId, "ECONOMY", 10);

        // Then - Verify booking
        assertTrue((Boolean) bookResult.get("success"));
        assertEquals(140, bookResult.get("remainingSeats"));
        assertEquals(140, flight.getAvailableEconomySeats());

        // When - Release seats
        Map<String, Object> releaseResult = flightSeatService.releaseSeats(flightId, "ECONOMY", 5);

        // Then - Verify release
        assertTrue((Boolean) releaseResult.get("success"));
        assertEquals(145, releaseResult.get("availableSeats"));
        assertEquals(145, flight.getAvailableEconomySeats());

        // Verify repository interactions
        verify(flightRepository, times(2)).findById(flightId);
        verify(flightRepository, times(2)).save(flight);
    }

    @Test
    void multiClassBooking_IntegrationTest() {
        // Given
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(flight));
        when(flightRepository.save(any(Flight.class))).thenReturn(flight);

        // When - Book different classes
        Map<String, Object> economyResult = flightSeatService.bookSeats(flightId, "ECONOMY", 5);
        Map<String, Object> businessResult = flightSeatService.bookSeats(flightId, "BUSINESS", 2);
        Map<String, Object> firstClassResult = flightSeatService.bookSeats(flightId, "FIRST_CLASS", 1);

        // Then - Verify all bookings succeeded
        assertTrue((Boolean) economyResult.get("success"));
        assertTrue((Boolean) businessResult.get("success"));
        assertTrue((Boolean) firstClassResult.get("success"));

        assertEquals(145, economyResult.get("remainingSeats"));
        assertEquals(18, businessResult.get("remainingSeats"));
        assertEquals(9, firstClassResult.get("remainingSeats"));

        // Verify actual seat counts
        assertEquals(145, flight.getAvailableEconomySeats());
        assertEquals(18, flight.getAvailableBusinessSeats());
        assertEquals(9, flight.getAvailableFirstClassSeats());

        // Verify repository interactions
        verify(flightRepository, times(3)).findById(flightId);
        verify(flightRepository, times(3)).save(flight);
    }
}

