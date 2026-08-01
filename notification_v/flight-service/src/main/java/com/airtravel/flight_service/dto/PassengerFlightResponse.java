package com.airtravel.flight_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Passenger Flight Search Response DTO for flight search results
 */
public class PassengerFlightResponse {

    private Long flightId;
    private String flightNumber;
    private String originCity;
    private String destinationCity;
    private String originAirport;
    private String destinationAirport;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String duration;

    // Price information by travel class
    private BigDecimal economyPrice;
    private BigDecimal businessPrice;
    private BigDecimal firstClassPrice;

    // Seat availability by travel class
    private Integer economySeatsAvailable;
    private Integer businessSeatsAvailable;
    private Integer firstClassSeatsAvailable;

    // Aircraft information
    private String aircraftModel;
    private String aircraftCode;

    // Additional information
    private String status;
    private Map<String, Object> classDetails; // Details for each class

    // Pagination support
    private int totalResults;
    private int currentPage;
    private int totalPages;

    // Constructors
    public PassengerFlightResponse() {}

    public PassengerFlightResponse(Long flightId, String flightNumber, String originCity,
                                  String destinationCity, LocalDateTime departureTime,
                                  LocalDateTime arrivalTime, BigDecimal economyPrice) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.economyPrice = economyPrice;
    }

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }

    public String getOriginAirport() { return originAirport; }
    public void setOriginAirport(String originAirport) { this.originAirport = originAirport; }

    public String getDestinationAirport() { return destinationAirport; }
    public void setDestinationAirport(String destinationAirport) { this.destinationAirport = destinationAirport; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public BigDecimal getEconomyPrice() { return economyPrice; }
    public void setEconomyPrice(BigDecimal economyPrice) { this.economyPrice = economyPrice; }

    public BigDecimal getBusinessPrice() { return businessPrice; }
    public void setBusinessPrice(BigDecimal businessPrice) { this.businessPrice = businessPrice; }

    public BigDecimal getFirstClassPrice() { return firstClassPrice; }
    public void setFirstClassPrice(BigDecimal firstClassPrice) { this.firstClassPrice = firstClassPrice; }

    public Integer getEconomySeatsAvailable() { return economySeatsAvailable; }
    public void setEconomySeatsAvailable(Integer economySeatsAvailable) { this.economySeatsAvailable = economySeatsAvailable; }

    public Integer getBusinessSeatsAvailable() { return businessSeatsAvailable; }
    public void setBusinessSeatsAvailable(Integer businessSeatsAvailable) { this.businessSeatsAvailable = businessSeatsAvailable; }

    public Integer getFirstClassSeatsAvailable() { return firstClassSeatsAvailable; }
    public void setFirstClassSeatsAvailable(Integer firstClassSeatsAvailable) { this.firstClassSeatsAvailable = firstClassSeatsAvailable; }

    public String getAircraftModel() { return aircraftModel; }
    public void setAircraftModel(String aircraftModel) { this.aircraftModel = aircraftModel; }

    public String getAircraftCode() { return aircraftCode; }
    public void setAircraftCode(String aircraftCode) { this.aircraftCode = aircraftCode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> getClassDetails() { return classDetails; }
    public void setClassDetails(Map<String, Object> classDetails) { this.classDetails = classDetails; }

    public int getTotalResults() { return totalResults; }
    public void setTotalResults(int totalResults) { this.totalResults = totalResults; }

    public int getCurrentPage() { return currentPage; }
    public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
