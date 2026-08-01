package com.airtravel.flight_service.dto;

import java.time.LocalDateTime;

/**
 * Aircraft Response DTO for returning aircraft information
 */
public class AircraftResponse {

    private Long aircraftId;
    private String aircraftNumber;
    private String aircraftCode;
    private String model;
    private String manufacturer;
    private Integer capacity;
    private String status;
    private LocalDateTime createdAt;

    // Seat configuration fields
    private Integer economySeats;
    private Integer businessSeats;
    private Integer firstClassSeats;
    private Boolean seatConfigurationLocked;

    // Constructors
    public AircraftResponse() {}

    public AircraftResponse(Long aircraftId, String aircraftCode, String model, String manufacturer,
                           Integer capacity, String status, LocalDateTime createdAt) {
        this.aircraftId = aircraftId;
        this.aircraftCode = aircraftCode;
        this.model = model;
        this.manufacturer = manufacturer;
        this.capacity = capacity;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getAircraftId() { return aircraftId; }
    public void setAircraftId(Long aircraftId) { this.aircraftId = aircraftId; }

    public String getAircraftNumber() { return aircraftNumber; }
    public void setAircraftNumber(String aircraftNumber) { this.aircraftNumber = aircraftNumber; }

    public String getAircraftCode() { return aircraftCode; }
    public void setAircraftCode(String aircraftCode) { this.aircraftCode = aircraftCode; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }

    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }

    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) { this.firstClassSeats = firstClassSeats; }

    public Boolean getSeatConfigurationLocked() { return seatConfigurationLocked; }
    public void setSeatConfigurationLocked(Boolean seatConfigurationLocked) { this.seatConfigurationLocked = seatConfigurationLocked; }
}
