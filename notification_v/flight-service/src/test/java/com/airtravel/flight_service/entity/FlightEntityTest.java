package com.airtravel.flight_service.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class FlightEntityTest {

    private Flight flight;

    @BeforeEach
    void setUp() {
        flight = new Flight();
        flight.setFlightNumber("FL100");
        flight.setDepartureTime(LocalDateTime.now().plusHours(3));
        flight.setArrivalTime(LocalDateTime.now().plusHours(6));
        flight.setEconomyPrice(BigDecimal.valueOf(100));
        flight.setBusinessPrice(BigDecimal.valueOf(300));
        flight.setFirstClassPrice(BigDecimal.valueOf(500));
        flight.setEconomySeats(100);
        flight.setBusinessSeats(20);
        flight.setFirstClassSeats(10);
        flight.setAvailableEconomySeats(100);
        flight.setAvailableBusinessSeats(20);
        flight.setAvailableFirstClassSeats(10);
        flight.setTotalSeats(130);
        flight.setAvailableSeats(130);
        flight.setStatus(Flight.FlightStatus.SCHEDULED);
    }

    @Test
    void assignAircraft_AppliesSeatConfigAndLocksAircraft() {
        Aircraft aircraft = new Aircraft();
        aircraft.setAircraftId(1L);
        aircraft.setCapacity(180);
        aircraft.setStatus(Aircraft.Status.ACTIVE);
        aircraft.setEconomySeats(150);
        aircraft.setBusinessSeats(20);
        aircraft.setFirstClassSeats(10);
        aircraft.setSeatConfigurationLocked(false);

        flight.assignAircraft(aircraft);

        assertEquals(150, flight.getEconomySeats());
        assertEquals(20, flight.getBusinessSeats());
        assertEquals(10, flight.getFirstClassSeats());
        assertEquals(180, flight.getTotalSeats());
        assertEquals(180, flight.getAvailableSeats());
        assertTrue(aircraft.getSeatConfigurationLocked(), "Aircraft seat configuration should be locked after assignment");
    }

    @Test
    void applyDelayedDeparture_FirstDelaySetsOriginalAndStatus() {
        LocalDateTime original = flight.getDepartureTime();
        LocalDateTime delayed = original.plusMinutes(45);

        flight.applyDelayedDeparture(delayed);

        assertEquals(delayed, flight.getDepartureTime());
        assertEquals(original, flight.getOriginalDepartureTime());
        assertEquals(45, flight.getDelayMinutes());
        assertEquals(Flight.FlightStatus.DELAYED, flight.getStatus());
    }

    @Test
    void applyDelayedDeparture_MoveEarlierResetsDelayTracking() {
        LocalDateTime original = flight.getDepartureTime();
        LocalDateTime delayed = original.plusMinutes(30);
        flight.applyDelayedDeparture(delayed); // introduce delay
        assertEquals(Flight.FlightStatus.DELAYED, flight.getStatus());

        // Move back to original (or earlier) -> should reset
        flight.applyDelayedDeparture(original);

        assertNull(flight.getOriginalDepartureTime(), "Original departure time should reset when moved back");
        assertNull(flight.getDelayMinutes(), "Delay minutes should reset when moved back to original time");
        assertEquals(Flight.FlightStatus.SCHEDULED, flight.getStatus(), "Status should revert to SCHEDULED");
    }

    @Test
    void bookSeats_ReducesAvailability() {
        flight.bookSeats(Flight.TravelClass.ECONOMY, 5);
        assertEquals(95, flight.getAvailableEconomySeats());
        assertEquals(125, flight.getAvailableSeats());
    }

    @Test
    void bookSeats_InsufficientSeatsThrows() {
        assertThrows(IllegalStateException.class, () -> flight.bookSeats(Flight.TravelClass.FIRST_CLASS, 999));
    }

    @Test
    void releaseSeats_IncreasesButNotBeyondCapacity() {
        // Book first then release more than booked to test capping
        flight.bookSeats(Flight.TravelClass.BUSINESS, 10); // 10 left
        flight.releaseSeats(Flight.TravelClass.BUSINESS, 15); // attempt to exceed
        assertEquals(20, flight.getAvailableBusinessSeats(), "Available business seats should not exceed capacity");
    }

    @Test
    void applyDelayedDeparture_SubsequentLongerDelayUpdatesCumulativeMinutes() {
        LocalDateTime original = flight.getDepartureTime();
        flight.applyDelayedDeparture(original.plusMinutes(10));
        assertEquals(10, flight.getDelayMinutes());
        flight.applyDelayedDeparture(original.plusMinutes(25));
        assertEquals(25, flight.getDelayMinutes(), "Delay minutes should reflect cumulative delay vs original time");
    }

    @Test
    void getClassAvailability_ReturnsConsistentAggregates() {
        var availability = flight.getClassAvailability();
        assertEquals(3, availability.size());
        assertTrue(availability.containsKey("economy"));
        assertTrue(availability.containsKey("business"));
        assertTrue(availability.containsKey("firstClass"));
    }

    @Test
    void getPriceForClass_ReturnsCorrectPrices() {
        assertEquals(BigDecimal.valueOf(100), flight.getPriceForClass(Flight.TravelClass.ECONOMY));
        assertEquals(BigDecimal.valueOf(300), flight.getPriceForClass(Flight.TravelClass.BUSINESS));
        assertEquals(BigDecimal.valueOf(500), flight.getPriceForClass(Flight.TravelClass.FIRST_CLASS));
    }
}

