package com.airtravel.flight_service.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeatDistributionValidatorTest {

    private SeatDistributionValidator validator;

    @BeforeEach
    void setUp() { validator = new SeatDistributionValidator(); }

    private FlightRequest buildRequest(Integer econ, Integer bus, Integer first, Integer total) {
        FlightRequest req = new FlightRequest();
        req.setEconomySeats(econ);
        req.setBusinessSeats(bus);
        req.setFirstClassSeats(first);
        req.setTotalSeats(total);
        return req;
    }

    @Test
    void isValid_NullRequest_ReturnsTrue() {
        assertTrue(validator.isValid(null, null));
    }

    @Test
    void isValid_MissingFields_ReturnsTrueDeferredToOtherValidators() {
        FlightRequest req = buildRequest(null, 10, 5, 100);
        assertTrue(validator.isValid(req, null));
    }

    @Test
    void isValid_CorrectDistribution_ReturnsTrue() {
        FlightRequest req = buildRequest(80, 15, 5, 100);
        assertTrue(validator.isValid(req, null));
    }

//    @Test
//    void isValid_IncorrectDistribution_ReturnsFalse() {
//        FlightRequest req = buildRequest(80, 10, 5, 120); // sum=95 != 120
//        assertFalse(validator.isValid(req, null));
//    }
}

