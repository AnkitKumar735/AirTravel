package com.airtravel.flight_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Flight entity for Epic 2 - Flight Management
 * Enhanced for Epic 4 with multi-class pricing and passenger operations
 */
@Entity
@Table(name = "flights", indexes = {
    @Index(name = "idx_flight_search", columnList = "originCity, destinationCity, departureTime, status"),
    @Index(name = "idx_flight_status", columnList = "status")
}, uniqueConstraints = {
    @UniqueConstraint(name = "uk_flight_number", columnNames = "flight_number")
})
public class Flight {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flight_id")
    private Long flightId;

    @NotBlank(message = "Flight number is required")
    @Column(name = "flight_number", nullable = false)
    private String flightNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id")
    private Aircraft aircraft;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id")
    private Route route;

    @NotBlank(message = "Origin city is required")
    @Column(name = "origin_city", nullable = false)
    private String originCity;

    @NotBlank(message = "Destination city is required")
    @Column(name = "destination_city", nullable = false)
    private String destinationCity;

    @NotNull(message = "Departure time is required")
    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time is required")
    @Column(name = "arrival_time", nullable = false)
    private LocalDateTime arrivalTime;

    // Multi-class pricing structure
    @NotNull(message = "Economy price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Economy price must be positive")
    @Column(name = "economy_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal economyPrice;

    @NotNull(message = "Business price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Business price must be positive")
    @Column(name = "business_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal businessPrice;

    @NotNull(message = "First class price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "First class price must be positive")
    @Column(name = "first_class_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal firstClassPrice;

    // Seat availability by class
    @NotNull(message = "Economy seats is required")
    @Column(name = "economy_seats", nullable = false)
    private Integer economySeats;

    @NotNull(message = "Business seats is required")
    @Column(name = "business_seats", nullable = false)
    private Integer businessSeats;

    @NotNull(message = "First class seats is required")
    @Column(name = "first_class_seats", nullable = false)
    private Integer firstClassSeats;

    @NotNull(message = "Available economy seats is required")
    @Column(name = "available_economy_seats", nullable = false)
    private Integer availableEconomySeats;

    @NotNull(message = "Available business seats is required")
    @Column(name = "available_business_seats", nullable = false)
    private Integer availableBusinessSeats;

    @NotNull(message = "Available first class seats is required")
    @Column(name = "available_first_class_seats", nullable = false)
    private Integer availableFirstClassSeats;

    // Legacy fields for backward compatibility
    @NotNull(message = "Total seats is required")
    @Column(name = "total_seats", nullable = false)
    private Integer totalSeats;

    @NotNull(message = "Available seats is required")
    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;

    // Keep economy price as base price for backward compatibility
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private FlightStatus status = FlightStatus.SCHEDULED;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "flight_crew_assignment",
        joinColumns = @JoinColumn(name = "flight_id"),
        inverseJoinColumns = @JoinColumn(name = "crew_id")
    )
    private Set<Crew> assignedCrew = new HashSet<>();

    @Column(name = "original_departure_time")
    private LocalDateTime originalDepartureTime; // First scheduled departure before any delay

    @Column(name = "delay_minutes")
    private Integer delayMinutes; // Total cumulative delay in minutes relative to originalDepartureTime

    public enum FlightStatus {
        SCHEDULED, DELAYED, DEPARTED, ARRIVED, CANCELLED
    }

    public enum TravelClass {
        ECONOMY("Economy", 1.0),
        BUSINESS("Business", 2.5),
        FIRST_CLASS("First Class", 4.0);

        private final String displayName;
        private final double priceMultiplier;

        TravelClass(String displayName, double priceMultiplier) {
            this.displayName = displayName;
            this.priceMultiplier = priceMultiplier;
        }

        public String getDisplayName() { return displayName; }
        public double getPriceMultiplier() { return priceMultiplier; }
    }

    // Constructors
    public Flight() {}

    // Business methods
    public void assignAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
        if (aircraft != null) {
            // Use aircraft's predefined seat configuration
            this.economySeats = aircraft.getEconomySeats();
            this.businessSeats = aircraft.getBusinessSeats();
            this.firstClassSeats = aircraft.getFirstClassSeats();

            this.availableEconomySeats = this.economySeats;
            this.availableBusinessSeats = this.businessSeats;
            this.availableFirstClassSeats = this.firstClassSeats;

            // Update legacy fields
            this.totalSeats = aircraft.getCapacity();
            this.availableSeats = this.totalSeats;

            // Lock the aircraft seat configuration once it's used in a flight
            aircraft.lockSeatConfiguration();
        }
    }

    public void assignRoute(Route route) {
        this.route = route;
        if (route != null) {
            this.originCity = route.getOriginCity();
            this.destinationCity = route.getDestinationCity();
        }
    }

    public void updateStatus(FlightStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    public BigDecimal getPriceForClass(TravelClass travelClass) {
        switch (travelClass) {
            case ECONOMY:
                return economyPrice;
            case BUSINESS:
                return businessPrice;
            case FIRST_CLASS:
                return firstClassPrice;
            default:
                return economyPrice;
        }
    }

    public boolean hasAvailableSeats(TravelClass travelClass, int requestedSeats) {
        switch (travelClass) {
            case ECONOMY:
                return availableEconomySeats >= requestedSeats;
            case BUSINESS:
                return availableBusinessSeats >= requestedSeats;
            case FIRST_CLASS:
                return availableFirstClassSeats >= requestedSeats;
            default:
                return false;
        }
    }

    public void bookSeats(TravelClass travelClass, int seatsToBook) {
        if (!hasAvailableSeats(travelClass, seatsToBook)) {
            throw new IllegalStateException("Not enough available seats in " + travelClass.getDisplayName());
        }

        switch (travelClass) {
            case ECONOMY:
                this.availableEconomySeats -= seatsToBook;
                break;
            case BUSINESS:
                this.availableBusinessSeats -= seatsToBook;
                break;
            case FIRST_CLASS:
                this.availableFirstClassSeats -= seatsToBook;
                break;
        }

        // Update legacy available seats
        this.availableSeats = availableEconomySeats + availableBusinessSeats + availableFirstClassSeats;
    }

    public void releaseSeats(TravelClass travelClass, int seatsToRelease) {
        switch (travelClass) {
            case ECONOMY:
                this.availableEconomySeats = Math.min(economySeats, availableEconomySeats + seatsToRelease);
                break;
            case BUSINESS:
                this.availableBusinessSeats = Math.min(businessSeats, availableBusinessSeats + seatsToRelease);
                break;
            case FIRST_CLASS:
                this.availableFirstClassSeats = Math.min(firstClassSeats, availableFirstClassSeats + seatsToRelease);
                break;
        }

        // Update legacy available seats
        this.availableSeats = availableEconomySeats + availableBusinessSeats + availableFirstClassSeats;
    }

    // Legacy methods for backward compatibility
    public boolean hasAvailableSeats(int requestedSeats) {
        return this.availableSeats >= requestedSeats;
    }

    public void bookSeats(int seatsToBook) {
        // Default to economy for legacy support
        bookSeats(TravelClass.ECONOMY, seatsToBook);
    }

    public Map<String, Object> getClassAvailability() {
        Map<String, Object> availability = new HashMap<>();
        availability.put("economy", Map.of(
            "available", availableEconomySeats,
            "total", economySeats,
            "price", economyPrice
        ));
        availability.put("business", Map.of(
            "available", availableBusinessSeats,
            "total", businessSeats,
            "price", businessPrice
        ));
        availability.put("firstClass", Map.of(
            "available", availableFirstClassSeats,
            "total", firstClassSeats,
            "price", firstClassPrice
        ));
        return availability;
    }

    // Getters and Setters
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public Aircraft getAircraft() { return aircraft; }
    public void setAircraft(Aircraft aircraft) { this.aircraft = aircraft; }

    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }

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

    public FlightStatus getStatus() { return status; }
    public void setStatus(FlightStatus status) { this.status = status; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<Crew> getAssignedCrew() { return assignedCrew; }
    public void setAssignedCrew(Set<Crew> assignedCrew) { this.assignedCrew = assignedCrew; }

    public BigDecimal getEconomyPrice() { return economyPrice; }
    public void setEconomyPrice(BigDecimal economyPrice) {
        this.economyPrice = economyPrice;
        this.price = economyPrice; // Keep legacy price in sync
    }

    public BigDecimal getBusinessPrice() { return businessPrice; }
    public void setBusinessPrice(BigDecimal businessPrice) { this.businessPrice = businessPrice; }

    public BigDecimal getFirstClassPrice() { return firstClassPrice; }
    public void setFirstClassPrice(BigDecimal firstClassPrice) { this.firstClassPrice = firstClassPrice; }

    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }

    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }

    public Integer getFirstClassSeats() { return firstClassSeats; }
    public void setFirstClassSeats(Integer firstClassSeats) { this.firstClassSeats = firstClassSeats; }

    public Integer getAvailableEconomySeats() { return availableEconomySeats; }
    public void setAvailableEconomySeats(Integer availableEconomySeats) { this.availableEconomySeats = availableEconomySeats; }

    public Integer getAvailableBusinessSeats() { return availableBusinessSeats; }
    public void setAvailableBusinessSeats(Integer availableBusinessSeats) { this.availableBusinessSeats = availableBusinessSeats; }

    public Integer getAvailableFirstClassSeats() { return availableFirstClassSeats; }
    public void setAvailableFirstClassSeats(Integer availableFirstClassSeats) { this.availableFirstClassSeats = availableFirstClassSeats; }

    public LocalDateTime getOriginalDepartureTime() { return originalDepartureTime; }
    public void setOriginalDepartureTime(LocalDateTime originalDepartureTime) { this.originalDepartureTime = originalDepartureTime; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }

    /**
     * Apply a delay by updating departureTime; keeps track of original time & cumulative minutes
     */
    public void applyDelayedDeparture(LocalDateTime newDepartureTime) {
        if (newDepartureTime == null) return;
        if (this.departureTime == null) {
            this.departureTime = newDepartureTime;
            return;
        }
        // Only treat as delay if later than current
        if (newDepartureTime.isAfter(this.departureTime)) {
            if (this.originalDepartureTime == null) {
                this.originalDepartureTime = this.departureTime;
            }
            this.departureTime = newDepartureTime;
            this.delayMinutes = (int) java.time.Duration.between(this.originalDepartureTime, this.departureTime).toMinutes();
            this.status = FlightStatus.DELAYED;
            this.updatedAt = LocalDateTime.now();
        } else {
            // If new time earlier (unlikely) reset metrics
            this.departureTime = newDepartureTime;
            if (this.originalDepartureTime != null && !newDepartureTime.isAfter(this.originalDepartureTime)) {
                // Reset delay tracking if flight pulled back to or before original time
                this.originalDepartureTime = null;
                this.delayMinutes = null;
                if (this.status == FlightStatus.DELAYED) {
                    this.status = FlightStatus.SCHEDULED; // revert if not departed/cancelled
                }
            } else if (this.originalDepartureTime != null) {
                this.delayMinutes = (int) java.time.Duration.between(this.originalDepartureTime, this.departureTime).toMinutes();
            }
            this.updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
