package com.airtravel.flight_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ManufacturerSeatConfigRequest {
    @NotBlank(message = "Manufacturer name is required")
    @Size(max = 100, message = "Manufacturer name must not exceed 100 characters")
    private String manufacturer;

    @NotNull(message = "Economy seats count is required")
    @Min(value = 0, message = "Economy seats must be at least 0")
    private Integer economySeats;

    @NotNull(message = "Business seats count is required")
    @Min(value = 0, message = "Business seats must be at least 0")
    private Integer businessSeats;

    @NotNull(message = "First class seats count is required")
    @Min(value = 0, message = "First class seats must be at least 0")
    private Integer firstClassSeats;

    public ManufacturerSeatConfigRequest() {}

    public ManufacturerSeatConfigRequest(String manufacturer, Integer economySeats, Integer businessSeats, Integer firstClassSeats) {
        this.manufacturer = manufacturer;
        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstClassSeats = firstClassSeats;
    }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }
    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }
    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) { this.firstClassSeats = firstClassSeats; }
}
