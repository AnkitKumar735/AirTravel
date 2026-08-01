package com.airtravel.flight_service.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FlightSeatRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void gettersAndSetters_workForAllFields() {
        FlightSeatRequest req = new FlightSeatRequest();
        req.setFlightId(42L);
        req.setTravelClass("FIRST_CLASS");
        req.setSeatsToBook(3);
        req.setBookingId(null); // optional, ensure nullable

        assertEquals(42L, req.getFlightId());
        assertEquals("FIRST_CLASS", req.getTravelClass());
        assertEquals(3, req.getSeatsToBook());
        assertNull(req.getBookingId());
    }

    @Test
    void defaultConstructor_thenSetters_producesValidObject() {
        FlightSeatRequest req = new FlightSeatRequest();
        req.setFlightId(7L);
        req.setTravelClass("ECONOMY");
        req.setSeatsToBook(1);
        // leave bookingId null to verify optional behavior

        Set<ConstraintViolation<FlightSeatRequest>> violations = validator.validate(req);
        assertTrue(violations.isEmpty(), "Expected no validation violations when required fields are set and bookingId is null");
    }

    @Test
    void zeroSeats_triggersPositiveViolation() {
        FlightSeatRequest req = new FlightSeatRequest(10L, "ECONOMY", 0);

        Set<ConstraintViolation<FlightSeatRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty(), "Zero seats should violate @Positive");

        boolean found = violations.stream()
                .anyMatch(v -> "seatsToBook".equals(v.getPropertyPath().toString())
                        && v.getMessage().toLowerCase().contains("positive"));
        assertTrue(found, "Expected a positive constraint violation message for seatsToBook when value is zero");
    }

    @Test
    void notNullValidation_messagesMatchAnnotations() {
        FlightSeatRequest req = new FlightSeatRequest(); // all required null

        Set<ConstraintViolation<FlightSeatRequest>> violations = validator.validate(req);
        assertEquals(3, violations.size(), "Expected three NotNull violations");

        // Check specific messages supplied in annotations
        assertTrue(violations.stream().anyMatch(v ->
                "flightId".equals(v.getPropertyPath().toString())
                        && v.getMessage().contains("Flight ID is required")));

        assertTrue(violations.stream().anyMatch(v ->
                "travelClass".equals(v.getPropertyPath().toString())
                        && v.getMessage().contains("Travel class is required")));

        assertTrue(violations.stream().anyMatch(v ->
                "seatsToBook".equals(v.getPropertyPath().toString())
                        && v.getMessage().contains("Number of seats to book is required")));
    }
}