package com.airtravel.flight_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

/**
 * Route entity for Epic 2 - Flight Management
 * Supports admin route assignment to flights
 */
@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "route_id")
    private Long routeId;

    @NotBlank(message = "Route code is required")
    @Column(name = "route_code", unique = true, nullable = false)
    private String routeCode;

    @NotBlank(message = "Origin city is required")
    @Column(name = "origin_city", nullable = false)
    private String originCity;

    @NotBlank(message = "Destination city is required")
    @Column(name = "destination_city", nullable = false)
    private String destinationCity;

    @NotBlank(message = "Origin airport is required")
    @Column(name = "origin_airport", nullable = false)
    private String originAirport;

    @NotBlank(message = "Destination airport is required")
    @Column(name = "destination_airport", nullable = false)
    private String destinationAirport;

    @Positive(message = "Distance must be positive")
    @Column(name = "distance_km")
    private Integer distanceKm;

    @Positive(message = "Duration must be positive")
    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructors
    public Route() {}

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
