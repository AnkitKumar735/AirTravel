package com.airtravel.flight_service.dto;

import java.time.LocalDateTime;

public class ManufacturerSeatConfigResponse {
    private Long manufacturerId;
    private String manufacturer;
    private Integer economySeats;
    private Integer businessSeats;
    private Integer firstClassSeats;
    private Integer totalCapacity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ManufacturerSeatConfigResponse() {}

    public ManufacturerSeatConfigResponse(Long manufacturerId, String manufacturer, Integer economySeats, Integer businessSeats, Integer firstClassSeats, Integer totalCapacity, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.manufacturerId = manufacturerId;
        this.manufacturer = manufacturer;
        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstClassSeats = firstClassSeats;
        this.totalCapacity = totalCapacity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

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
}
