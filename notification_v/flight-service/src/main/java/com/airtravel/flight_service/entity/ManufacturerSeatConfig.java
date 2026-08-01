package com.airtravel.flight_service.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "manufacturer_seat_configs")
public class ManufacturerSeatConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "manufacturer_id")
    private Long manufacturerId;

    @Column(name = "manufacturer", nullable = false, unique = true, length = 100)
    private String manufacturer;

    @Column(name = "economy_seats", nullable = false)
    private Integer economySeats;

    @Column(name = "business_seats", nullable = false)
    private Integer businessSeats;

    @Column(name = "first_class_seats", nullable = false)
    private Integer firstClassSeats;

    @Column(name = "total_capacity", nullable = false)
    private Integer totalCapacity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ManufacturerSeatConfig() {}

    public ManufacturerSeatConfig(Long manufacturerId, String manufacturer, Integer economySeats, Integer businessSeats, Integer firstClassSeats, Integer totalCapacity, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.manufacturerId = manufacturerId;
        this.manufacturer = manufacturer;
        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstClassSeats = firstClassSeats;
        this.totalCapacity = totalCapacity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and setters
    public Long getManufacturerId() { return manufacturerId; }
    public void setManufacturerId(Long manufacturerId) { this.manufacturerId = manufacturerId; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }
    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }
    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) { this.firstClassSeats = firstClassSeats; }
    public Integer getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(Integer totalCapacity) { this.totalCapacity = totalCapacity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PrePersist
    @PreUpdate
    public void calculateTotalCapacity() {
        this.totalCapacity = (economySeats != null ? economySeats : 0) +
                (businessSeats != null ? businessSeats : 0) +
                (firstClassSeats != null ? firstClassSeats : 0);
    }
}
