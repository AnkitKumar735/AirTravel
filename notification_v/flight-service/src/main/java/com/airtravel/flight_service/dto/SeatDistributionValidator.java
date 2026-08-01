package com.airtravel.flight_service.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator to ensure that economy + business + first class seats equal total seats
 */
public class SeatDistributionValidator implements ConstraintValidator<FlightRequest.ValidSeatDistribution, FlightRequest> {

    @Override
    public void initialize(FlightRequest.ValidSeatDistribution constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(FlightRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true; // Let other validators handle null checks
        }

        Integer economySeats = request.getEconomySeats();
        Integer businessSeats = request.getBusinessSeats();
        Integer firstClassSeats = request.getFirstClassSeats();
        Integer totalSeats = request.getTotalSeats();

        // If any required fields are null, let other validators handle it
        if (economySeats == null || businessSeats == null || firstClassSeats == null || totalSeats == null) {
            return true;
        }

        int seatSum = economySeats + businessSeats + firstClassSeats;

        if (seatSum != totalSeats) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                String.format("Seat distribution must equal total capacity. Current: Economy(%d) + Business(%d) + First(%d) = %d, but aircraft capacity is %d",
                    economySeats, businessSeats, firstClassSeats, seatSum, totalSeats))
                .addConstraintViolation();
            return false;
        }

        return true;
    }
}
