package com.airtravel.booking_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Entity representing an individual passenger in a multi-passenger booking.
 * Backward compatible: single-passenger bookings still use fields on Booking.
 */
@Entity
@Table(name = "booking_passengers", indexes = {
    @Index(name = "idx_booking_passengers_booking", columnList = "booking_id")
})
public class BookingPassenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @NotBlank(message = "Passenger name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Passenger email is required")
    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "phone")
    private String phone;

    // Seat index/order within booking (0-based) for deterministic ordering.
    @Column(name = "seat_index")
    private Integer seatIndex;

    public BookingPassenger() {}
    public BookingPassenger(String name, String email, String phone, Integer seatIndex) {
        this.name = name; this.email = email; this.phone = phone; this.seatIndex = seatIndex;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getSeatIndex() { return seatIndex; }
    public void setSeatIndex(Integer seatIndex) { this.seatIndex = seatIndex; }
}

