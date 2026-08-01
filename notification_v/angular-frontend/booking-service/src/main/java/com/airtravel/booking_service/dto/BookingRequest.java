package com.airtravel.booking_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Booking request DTO for passenger flight bookings
 */
public class BookingRequest {

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotBlank(message = "Passenger name is required")
    private String passengerName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Passenger email is required")
    private String passengerEmail;

    private String passengerPhone;

    @NotNull(message = "Seats requested is required")
    @Positive(message = "Seats requested must be positive")
    private Integer seatsRequested = 1;

    // Additional fields to support frontend requirements
    private Integer seatsBooked; // Same as seatsRequested, for compatibility
    private String travelClass = "ECONOMY"; // Travel class for the booking

    // Constructors
    public BookingRequest() {}

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }

    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }

    public Integer getSeatsRequested() { return seatsRequested; }
    public void setSeatsRequested(Integer seatsRequested) {
        this.seatsRequested = seatsRequested;
        this.seatsBooked = seatsRequested; // Keep them in sync
    }

    public Integer getSeatsBooked() { return seatsBooked != null ? seatsBooked : seatsRequested; }
    public void setSeatsBooked(Integer seatsBooked) {
        this.seatsBooked = seatsBooked;
        this.seatsRequested = seatsBooked; // Keep them in sync
    }

    public String getTravelClass() { return travelClass; }
    public void setTravelClass(String travelClass) { this.travelClass = travelClass; }
}
