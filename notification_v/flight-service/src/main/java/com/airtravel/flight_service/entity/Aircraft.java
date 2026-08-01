package com.airtravel.flight_service.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Aircraft Entity - represents physical aircraft in the fleet
 */
@Entity
@Table(name = "aircraft")
public class Aircraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aircraft_id")
    private Long aircraftId;

    @Column(name = "aircraft_number", unique = true, nullable = false)
    private String aircraftNumber;

    @Column(name = "manufacturer", nullable = false)
    private String manufacturer;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "economy_seats")
    private Integer economySeats;

    @Column(name = "business_seats")
    private Integer businessSeats;

    @Column(name = "first_class_seats")
    private Integer firstClassSeats;

    @Column(name = "aircraft_code", unique = true)
    private String aircraftCode;

    @Column(name = "seat_configuration_locked", nullable = false)
    private Boolean seatConfigurationLocked = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.INACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Status {
        ACTIVE, INACTIVE, MAINTENANCE
    }

    // Constructors
    public Aircraft() {}

    public Aircraft(String aircraftNumber, String manufacturer, String model, Integer capacity) {
        this.aircraftNumber = aircraftNumber;
        this.manufacturer = manufacturer;
        this.model = model;
        this.capacity = capacity;
    }

    // Getters and Setters
    public Long getAircraftId() { return aircraftId; }
    public void setAircraftId(Long aircraftId) { this.aircraftId = aircraftId; }

    public String getAircraftNumber() { return aircraftNumber; }
    public void setAircraftNumber(String aircraftNumber) { this.aircraftNumber = aircraftNumber; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }

    public String getAircraftCode() { return aircraftCode; }
    public void setAircraftCode(String aircraftCode) { this.aircraftCode = aircraftCode; }

    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }

    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) {
        this.firstClassSeats = firstClassSeats;
    }

    // Business methods for seat configuration
    public void configureSeatLayout(Integer economySeats, Integer businessSeats, Integer firstClassSeats) {
        if (this.seatConfigurationLocked) {
            throw new IllegalStateException("Seat configuration is locked. Cannot modify after flights have been created.");
        }

        int totalConfiguredSeats = economySeats + businessSeats + firstClassSeats;
        if (totalConfiguredSeats != this.capacity) {
            throw new IllegalArgumentException("Total configured seats (" + totalConfiguredSeats +
                ") must equal aircraft capacity (" + this.capacity + ")");
        }

        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstClassSeats = firstClassSeats;

        // Automatically lock the seat configuration after it's been configured
        this.seatConfigurationLocked = true;
    }

    public void lockSeatConfiguration() {
        this.seatConfigurationLocked = true;
    }

    public boolean canModifySeatConfiguration() {
        return !this.seatConfigurationLocked;
    }

    public Boolean getSeatConfigurationLocked() { return seatConfigurationLocked; }
    public void setSeatConfigurationLocked(Boolean seatConfigurationLocked) {
        this.seatConfigurationLocked = seatConfigurationLocked;
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
