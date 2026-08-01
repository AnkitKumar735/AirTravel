package com.airtravel.flight_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Aircraft Request DTO for creating and updating aircraft
 */
public class AircraftRequest {

    private String aircraftNumber;

    @NotBlank(message = "Aircraft code is required")
    private String aircraftCode;

    @NotBlank(message = "Model is required")
    private String model;

    private String manufacturer;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    private Integer capacity;

    private String status = "ACTIVE";

    // Seat configuration fields
    private Integer economySeats;
    private Integer businessSeats;
    private Integer firstClassSeats;

    // Constructors
    public AircraftRequest() {}

    public AircraftRequest(String aircraftCode, String model, String manufacturer, Integer capacity) {
        this.aircraftCode = aircraftCode;
        this.model = model;
        this.manufacturer = manufacturer;
        this.capacity = capacity;
    }

    // Getters and Setters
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

    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }

    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }

    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) { this.firstClassSeats = firstClassSeats; }
}
