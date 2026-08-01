package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.FlightSeatResponse;
import com.airtravel.flight_service.entity.Flight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FlightSeatMapperTest {

    @InjectMocks
    private FlightSeatMapper flightSeatMapper;

    private Flight flight;

    @BeforeEach
    void setUp() {
        flight = new Flight();
        flight.setFlightId(1L);
        flight.setFlightNumber("FL001");
        flight.setEconomySeats(150);
        flight.setBusinessSeats(30);
        flight.setFirstClassSeats(10);
        flight.setAvailableEconomySeats(100);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(8);
    }

    @Test
    void testToSeatResponse_EconomyClass_ShouldMapCorrectly() {
        // Given
        String travelClass = "ECONOMY";
        Integer seatsBooked = 2;
        boolean bookingSuccessful = true;
        String message = "Booking successful";

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, seatsBooked, bookingSuccessful, message);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getFlightId());
        assertEquals("FL001", result.getFlightNumber());
        assertEquals("ECONOMY", result.getTravelClass());
        assertEquals(2, result.getSeatsBooked());
        assertTrue(result.isBookingSuccessful());
        assertEquals("Booking successful", result.getMessage());
        assertEquals(100, result.getAvailableSeats());
        assertEquals(150, result.getTotalSeats());

        // Check seat availability breakdown
        Map<String, Integer> seatAvailability = result.getSeatAvailability();
        assertNotNull(seatAvailability);
        assertEquals(100, seatAvailability.get("ECONOMY"));
        assertEquals(20, seatAvailability.get("BUSINESS"));
        assertEquals(8, seatAvailability.get("FIRST_CLASS"));
    }

    @Test
    void testToSeatResponse_BusinessClass_ShouldMapCorrectly() {
        // Given
        String travelClass = "BUSINESS";
        Integer seatsBooked = 1;
        boolean bookingSuccessful = true;
        String message = "Business seat booked";

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, seatsBooked, bookingSuccessful, message);

        // Then
        assertNotNull(result);
        assertEquals("BUSINESS", result.getTravelClass());
        assertEquals(1, result.getSeatsBooked());
        assertTrue(result.isBookingSuccessful());
        assertEquals("Business seat booked", result.getMessage());
        assertEquals(20, result.getAvailableSeats());
        assertEquals(30, result.getTotalSeats());
    }

    @Test
    void testToSeatResponse_FirstClass_ShouldMapCorrectly() {
        // Given
        String travelClass = "FIRST_CLASS";
        Integer seatsBooked = 1;
        boolean bookingSuccessful = true;
        String message = "First class seat booked";

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, seatsBooked, bookingSuccessful, message);

        // Then
        assertNotNull(result);
        assertEquals("FIRST_CLASS", result.getTravelClass());
        assertEquals(1, result.getSeatsBooked());
        assertTrue(result.isBookingSuccessful());
        assertEquals("First class seat booked", result.getMessage());
        assertEquals(8, result.getAvailableSeats());
        assertEquals(10, result.getTotalSeats());
    }

    @Test
    void testToSeatResponse_FailedBooking_ShouldMapCorrectly() {
        // Given
        String travelClass = "ECONOMY";
        Integer seatsBooked = 0;
        boolean bookingSuccessful = false;
        String message = "No seats available";

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, seatsBooked, bookingSuccessful, message);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getSeatsBooked());
        assertFalse(result.isBookingSuccessful());
        assertEquals("No seats available", result.getMessage());
    }

    @Test
    void testToSeatResponse_NullFlight_ShouldReturnNull() {
        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            null, "ECONOMY", 1, true, "test");

        // Then
        assertNull(result);
    }

    @Test
    void testToSeatResponse_CaseInsensitiveTravelClass_ShouldHandleCorrectly() {
        // Given
        String travelClass = "economy"; // lowercase

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, 1, true, "test");

        // Then
        assertNotNull(result);
        assertEquals("economy", result.getTravelClass());
        assertEquals(100, result.getAvailableSeats()); // Should still map to economy seats
        assertEquals(150, result.getTotalSeats());
    }

    @Test
    void testToSeatResponse_UnknownTravelClass_ShouldNotSetAvailableSeats() {
        // Given
        String travelClass = "UNKNOWN_CLASS";

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, travelClass, 1, true, "test");

        // Then
        assertNotNull(result);
        assertEquals("UNKNOWN_CLASS", result.getTravelClass());
        assertNull(result.getAvailableSeats());
        assertNull(result.getTotalSeats());

        // Seat availability breakdown should still be present
        Map<String, Integer> seatAvailability = result.getSeatAvailability();
        assertNotNull(seatAvailability);
        assertEquals(100, seatAvailability.get("ECONOMY"));
        assertEquals(20, seatAvailability.get("BUSINESS"));
        assertEquals(8, seatAvailability.get("FIRST_CLASS"));
    }

    @Test
    void testCreateErrorResponse_ShouldMapCorrectly() {
        // Given
        Long flightId = 1L;
        String flightNumber = "FL001";
        String travelClass = "ECONOMY";
        String message = "Error occurred";

        // When
        FlightSeatResponse result = flightSeatMapper.createErrorResponse(
            flightId, flightNumber, travelClass, message);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getFlightId());
        assertEquals("FL001", result.getFlightNumber());
        assertEquals("ECONOMY", result.getTravelClass());
        assertEquals(0, result.getSeatsBooked());
        assertFalse(result.isBookingSuccessful());
        assertEquals("Error occurred", result.getMessage());
    }

    @Test
    void testCreateErrorResponse_NullParameters_ShouldHandleGracefully() {
        // When
        FlightSeatResponse result = flightSeatMapper.createErrorResponse(
            null, null, null, null);

        // Then
        assertNotNull(result);
        assertNull(result.getFlightId());
        assertNull(result.getFlightNumber());
        assertNull(result.getTravelClass());
        assertEquals(0, result.getSeatsBooked());
        assertFalse(result.isBookingSuccessful());
        assertNull(result.getMessage());
    }

    @Test
    void testToSeatResponse_ZeroSeatsBooked_ShouldMapCorrectly() {
        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, "ECONOMY", 0, false, "No seats requested");

        // Then
        assertNotNull(result);
        assertEquals(0, result.getSeatsBooked());
        assertFalse(result.isBookingSuccessful());
    }

    @Test
    void testToSeatResponse_NegativeSeatsBooked_ShouldMapCorrectly() {
        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, "ECONOMY", -1, false, "Invalid seat count");

        // Then
        assertNotNull(result);
        assertEquals(-1, result.getSeatsBooked());
        assertFalse(result.isBookingSuccessful());
    }

    @Test
    void testToSeatResponse_SeatAvailabilityBreakdown_ShouldAlwaysBePresent() {
        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, "ECONOMY", 1, true, "test");

        // Then
        assertNotNull(result);
        Map<String, Integer> seatAvailability = result.getSeatAvailability();
        assertNotNull(seatAvailability);
        assertTrue(seatAvailability.containsKey("ECONOMY"));
        assertTrue(seatAvailability.containsKey("BUSINESS"));
        assertTrue(seatAvailability.containsKey("FIRST_CLASS"));
        assertEquals(3, seatAvailability.size());
    }

    @Test
    void testToSeatResponse_FlightWithZeroSeats_ShouldMapCorrectly() {
        // Given
        flight.setEconomySeats(0);
        flight.setBusinessSeats(0);
        flight.setFirstClassSeats(0);
        flight.setAvailableEconomySeats(0);
        flight.setAvailableBusinessSeats(0);
        flight.setAvailableFirstClassSeats(0);

        // When
        FlightSeatResponse result = flightSeatMapper.toSeatResponse(
            flight, "ECONOMY", 0, false, "No seats available");

        // Then
        assertNotNull(result);
        assertEquals(0, result.getAvailableSeats());
        assertEquals(0, result.getTotalSeats());

        Map<String, Integer> seatAvailability = result.getSeatAvailability();
        assertEquals(0, seatAvailability.get("ECONOMY"));
        assertEquals(0, seatAvailability.get("BUSINESS"));
        assertEquals(0, seatAvailability.get("FIRST_CLASS"));
    }
}
