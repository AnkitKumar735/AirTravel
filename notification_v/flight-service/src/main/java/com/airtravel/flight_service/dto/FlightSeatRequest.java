package com.airtravel.flight_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Flight Seat Request DTO for seat booking operations
 */
public class FlightSeatRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Travel class is required")
    private String travelClass; // ECONOMY, BUSINESS, FIRST_CLASS

    @NotNull(message = "Number of seats to book is required")
    @Positive(message = "Number of seats must be positive")
    private Integer seatsToBook;

    private Long bookingId; // Optional for tracking

    // Constructors
    public FlightSeatRequest() {}

    public FlightSeatRequest(Long flightId, String travelClass, Integer seatsToBook) {
        this.flightId = flightId;
        this.travelClass = travelClass;
        this.seatsToBook = seatsToBook;
    }

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getTravelClass() { return travelClass; }
    public void setTravelClass(String travelClass) { this.travelClass = travelClass; }

    public Integer getSeatsToBook() { return seatsToBook; }
    public void setSeatsToBook(Integer seatsToBook) { this.seatsToBook = seatsToBook; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
}
