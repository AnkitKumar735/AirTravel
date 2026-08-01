package com.airtravel.flight_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Flight response DTO for Epic 2 - Flight Management
 */
public class FlightResponse {

    private Long flightId;
    private String flightNumber;
    private String originCity;
    private String destinationCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private BigDecimal price;
    private BigDecimal economyPrice;
    private BigDecimal businessPrice;
    private BigDecimal firstClassPrice;
    private Integer economySeats;
    private Integer businessSeats;
    private Integer firstClassSeats;
    private Integer totalSeats;
    private Integer availableSeats;
    private String status;

    // Aircraft information
    private Long aircraftId;
    private String aircraftCode;
    private String aircraftModel;

    // Route information
    private Long routeId;
    private String routeCode;
    private String originAirport;
    private String destinationAirport;

    // Crew information
    private List<CrewInfo> assignedCrew;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private LocalDateTime originalDepartureTime; // newly added
    private Integer delayMinutes; // cumulative delay

    private Integer availableEconomySeats; // newly added
    private Integer availableBusinessSeats; // newly added
    private Integer availableFirstClassSeats; // newly added
    private Map<String,Object> classAvailability; // aggregated availability map

    public static class CrewInfo {
        private Long crewId;
        private String crewCode;
        private String name;
        private String position;

        public CrewInfo() {}

        public CrewInfo(Long crewId, String crewCode, String name, String position) {
            this.crewId = crewId;
            this.crewCode = crewCode;
            this.name = name;
            this.position = position;
        }

        // Getters and Setters
        public Long getCrewId() { return crewId; }
        public void setCrewId(Long crewId) { this.crewId = crewId; }

        public String getCrewCode() { return crewCode; }
        public void setCrewCode(String crewCode) { this.crewCode = crewCode; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
    }

    // Constructors
    public FlightResponse() {}

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getTotalSeats() { return totalSeats; }
    public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }

    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getAircraftId() { return aircraftId; }
    public void setAircraftId(Long aircraftId) { this.aircraftId = aircraftId; }

    public String getAircraftCode() { return aircraftCode; }
    public void setAircraftCode(String aircraftCode) { this.aircraftCode = aircraftCode; }

    public String getAircraftModel() { return aircraftModel; }
    public void setAircraftModel(String aircraftModel) { this.aircraftModel = aircraftModel; }

    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getOriginAirport() { return originAirport; }
    public void setOriginAirport(String originAirport) { this.originAirport = originAirport; }

    public String getDestinationAirport() { return destinationAirport; }
    public void setDestinationAirport(String destinationAirport) { this.destinationAirport = destinationAirport; }

    public List<CrewInfo> getAssignedCrew() { return assignedCrew; }
    public void setAssignedCrew(List<CrewInfo> assignedCrew) { this.assignedCrew = assignedCrew; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public BigDecimal getEconomyPrice() {
        return economyPrice;
    }

    public void setEconomyPrice(BigDecimal economyPrice) {
        this.economyPrice = economyPrice;
    }

    public BigDecimal getBusinessPrice() {
        return businessPrice;
    }

    public void setBusinessPrice(BigDecimal businessPrice) {
        this.businessPrice = businessPrice;
    }

    public Integer getEconomySeats() {
        return economySeats;
    }

    public void setEconomySeats(Integer economySeats) {
        this.economySeats = economySeats;
    }

    public BigDecimal getFirstClassPrice() {
        return firstClassPrice;
    }

    public void setFirstClassPrice(BigDecimal firstClassPrice) {
        this.firstClassPrice = firstClassPrice;
    }

    public Integer getBusinessSeats() {
        return businessSeats;
    }

    public void setBusinessSeats(Integer businessSeats) {
        this.businessSeats = businessSeats;
    }

    public Integer getFirstClassSeats() {
        return firstClassSeats;
    }

    public void setFirstClassSeats(Integer firstClassSeats) {
        this.firstClassSeats = firstClassSeats;
    }

    public LocalDateTime getOriginalDepartureTime() { return originalDepartureTime; }
    public void setOriginalDepartureTime(LocalDateTime originalDepartureTime) { this.originalDepartureTime = originalDepartureTime; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }

    public Integer getAvailableEconomySeats() { return availableEconomySeats; }
    public void setAvailableEconomySeats(Integer availableEconomySeats) { this.availableEconomySeats = availableEconomySeats; }
    public Integer getAvailableBusinessSeats() { return availableBusinessSeats; }
    public void setAvailableBusinessSeats(Integer availableBusinessSeats) { this.availableBusinessSeats = availableBusinessSeats; }
    public Integer getAvailableFirstClassSeats() { return availableFirstClassSeats; }
    public void setAvailableFirstClassSeats(Integer availableFirstClassSeats) { this.availableFirstClassSeats = availableFirstClassSeats; }
    public Map<String, Object> getClassAvailability() { return classAvailability; }
    public void setClassAvailability(Map<String, Object> classAvailability) { this.classAvailability = classAvailability; }
}
