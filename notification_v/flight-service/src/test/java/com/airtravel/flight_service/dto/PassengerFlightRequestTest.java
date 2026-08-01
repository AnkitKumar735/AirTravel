// language: java
package com.airtravel.flight_service.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PassengerFlightRequestTest {

    @Test
    void defaultConstructor_setsDefaultValues() {
        PassengerFlightRequest req = new PassengerFlightRequest();

        assertNull(req.getOrigin(), "origin should be null by default");
        assertNull(req.getDestination(), "destination should be null by default");
        assertNull(req.getDepartureDate(), "departureDate should be null by default");
        assertNull(req.getReturnDate(), "returnDate should be null by default");

        assertEquals(1, req.getPassengers(), "default passengers should be 1");
        assertEquals("ECONOMY", req.getTravelClass(), "default travelClass should be ECONOMY");
        assertEquals(0, req.getPage(), "default page should be 0");
        assertEquals(10, req.getSize(), "default size should be 10");
        assertEquals("departureTime", req.getSortBy(), "default sortBy should be departureTime");
        assertEquals("ASC", req.getSortDirection(), "default sortDirection should be ASC");
    }

    @Test
    void threeArgConstructor_setsProvidedFields_andKeepsDefaultsForOthers() {
        LocalDate departure = LocalDate.of(2025, 12, 24);
        PassengerFlightRequest req = new PassengerFlightRequest("JFK", "LAX", departure);

        assertEquals("JFK", req.getOrigin());
        assertEquals("LAX", req.getDestination());
        assertEquals(departure, req.getDepartureDate());

        // defaults remain unchanged
        assertNull(req.getReturnDate());
        assertEquals(1, req.getPassengers());
        assertEquals("ECONOMY", req.getTravelClass());
        assertEquals(0, req.getPage());
        assertEquals(10, req.getSize());
        assertEquals("departureTime", req.getSortBy());
        assertEquals("ASC", req.getSortDirection());
    }

    @Test
    void settersAndGetters_workForAllFields() {
        PassengerFlightRequest req = new PassengerFlightRequest();

        LocalDate depart = LocalDate.of(2026, 1, 1);
        LocalDate ret = LocalDate.of(2026, 1, 7);

        req.setOrigin("SFO");
        req.setDestination("SEA");
        req.setDepartureDate(depart);
        req.setReturnDate(ret);
        req.setPassengers(4);
        req.setTravelClass("FIRST_CLASS");
        req.setPage(2);
        req.setSize(25);
        req.setSortBy("price");
        req.setSortDirection("DESC");

        assertEquals("SFO", req.getOrigin());
        assertEquals("SEA", req.getDestination());
        assertEquals(depart, req.getDepartureDate());
        assertEquals(ret, req.getReturnDate());
        assertEquals(4, req.getPassengers());
        assertEquals("FIRST_CLASS", req.getTravelClass());
        assertEquals(2, req.getPage());
        assertEquals(25, req.getSize());
        assertEquals("price", req.getSortBy());
        assertEquals("DESC", req.getSortDirection());
    }
}
