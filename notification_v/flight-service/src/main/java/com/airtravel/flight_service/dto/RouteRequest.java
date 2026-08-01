package com.airtravel.flight_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Route Request DTO for creating and updating routes
 */
public class RouteRequest {

    @NotBlank(message = "Route code is required")
    private String routeCode;

    @NotBlank(message = "Origin city is required")
    private String originCity;

    @NotBlank(message = "Destination city is required")
    private String destinationCity;

    @NotBlank(message = "Origin airport is required")
    private String originAirport;

    @NotBlank(message = "Destination airport is required")
    private String destinationAirport;

    @Positive(message = "Distance must be positive")
    private Integer distanceKm;

    @Positive(message = "Duration must be positive")
    private Integer estimatedDurationMinutes;

    // Constructors
    public RouteRequest() {}

    public RouteRequest(String routeCode, String originCity, String destinationCity,
                       String originAirport, String destinationAirport,
                       Integer distanceKm, Integer estimatedDurationMinutes) {
        this.routeCode = routeCode;
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.originAirport = originAirport;
        this.destinationAirport = destinationAirport;
        this.distanceKm = distanceKm;
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }

    // Getters and Setters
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
}
