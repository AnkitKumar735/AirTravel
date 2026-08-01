package com.airtravel.flight_service.dto;

import java.time.LocalDateTime;

/**
 * Route Response DTO for returning route information
 */
public class RouteResponse {

    private Long routeId;
    private String routeCode;
    private String originCity;
    private String destinationCity;
    private String originAirport;
    private String destinationAirport;
    private Integer distanceKm;
    private Integer estimatedDurationMinutes;
    private LocalDateTime createdAt;

    // Constructors
    public RouteResponse() {}

    public RouteResponse(Long routeId, String routeCode, String originCity, String destinationCity,
                        String originAirport, String destinationAirport, Integer distanceKm,
                        Integer estimatedDurationMinutes, LocalDateTime createdAt) {
        this.routeId = routeId;
        this.routeCode = routeCode;
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.originAirport = originAirport;
        this.destinationAirport = destinationAirport;
        this.distanceKm = distanceKm;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }

    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }

    public String getOriginAirport() { return originAirport; }
    public void setOriginAirport(String originAirport) { this.originAirport = originAirport; }

    public String getDestinationAirport() { return destinationAirport; }
    public void setDestinationAirport(String destinationAirport) { this.destinationAirport = destinationAirport; }

    public Integer getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Integer distanceKm) { this.distanceKm = distanceKm; }

    public Integer getEstimatedDurationMinutes() { return estimatedDurationMinutes; }
    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) { this.estimatedDurationMinutes = estimatedDurationMinutes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
