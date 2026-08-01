package com.airtravel.booking_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;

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

    // NEW: Optional list of passenger details for multi-passenger booking.
    // If provided, size should match seatsRequested / seatsBooked.
    private List<PassengerInfo> passengers;

    // Constructors
    public BookingRequest() {}

    // Convenience to ensure passengers list always initialized when accessed
    public List<PassengerInfo> getPassengers() {
        if (passengers == null) passengers = new ArrayList<>();
        return passengers;
    }
    public void setPassengers(List<PassengerInfo> passengers) { this.passengers = passengers; }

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

    // Inner class representing a single passenger's detail in multi-passenger bookings
    public static class PassengerInfo {
        @NotBlank(message = "Passenger name is required")
        private String name;
        @Email(message = "Invalid email format")
        @NotBlank(message = "Passenger email is required")
        private String email;
        private String phone;
        // Optional additional fields (age, gender, etc.) can be added later.

        public PassengerInfo() {}
        public PassengerInfo(String name, String email, String phone) {
            this.name = name; this.email = email; this.phone = phone;
        }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }
}
