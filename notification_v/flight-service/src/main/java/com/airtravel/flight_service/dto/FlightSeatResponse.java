package com.airtravel.flight_service.dto;

import java.util.Map;

/**
 * Flight Seat Response DTO for seat booking operations
 */
public class FlightSeatResponse {

    private Long flightId;
    private String flightNumber;
    private String travelClass;
    private Integer seatsBooked;
    private Integer availableSeats;
    private Integer totalSeats;
    private boolean bookingSuccessful;
    private String message;

    // Seat availability breakdown by class
    private Map<String, Integer> seatAvailability;

    // Constructors
    public FlightSeatResponse() {}

    public FlightSeatResponse(Long flightId, String flightNumber, String travelClass,
                             Integer seatsBooked, Integer availableSeats, Integer totalSeats,
                             boolean bookingSuccessful, String message) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.travelClass = travelClass;
        this.seatsBooked = seatsBooked;
        this.availableSeats = availableSeats;
        this.totalSeats = totalSeats;
        this.bookingSuccessful = bookingSuccessful;
        this.message = message;
    }

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getTravelClass() { return travelClass; }
    public void setTravelClass(String travelClass) { this.travelClass = travelClass; }

    public Integer getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }

    public boolean isBookingSuccessful() { return bookingSuccessful; }
    public void setBookingSuccessful(boolean bookingSuccessful) { this.bookingSuccessful = bookingSuccessful; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Map<String, Integer> getSeatAvailability() { return seatAvailability; }
    public void setSeatAvailability(Map<String, Integer> seatAvailability) { this.seatAvailability = seatAvailability; }
}
