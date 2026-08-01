package com.airtravel.flight_service.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Flight creation/update request DTO for Epic 2 - Flight Management
 */
@FlightRequest.ValidSeatDistribution
public class FlightRequest {

    @NotBlank(message = "Flight number is required")
    private String flightNumber;

    private Long aircraftId;
    private Long routeId;

    @NotBlank(message = "Origin city is required")
    private String originCity;

    @NotBlank(message = "Destination city is required")
    private String destinationCity;

    @NotNull(message = "Departure time is required")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time is required")
    private LocalDateTime arrivalTime;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    private BigDecimal price;

    // Total seats should be read-only and derived from aircraft capacity
    private Integer totalSeats;

    private String status = "SCHEDULED";

    // Crew assignment support
    private List<Long> crewIds;

    // Class-specific pricing and seating (Epic 4)
    @DecimalMin(value = "0.01", message = "Economy price must be positive")
    private BigDecimal economyPrice;

    @DecimalMin(value = "0.01", message = "Business price must be positive")
    private BigDecimal businessPrice;

    @DecimalMin(value = "0.01", message = "First class price must be positive")
    private BigDecimal firstClassPrice;

    @NotNull(message = "Economy seats is required")
    @Positive(message = "Economy seats must be positive")
    private Integer economySeats;

    @NotNull(message = "Business seats is required")
    @jakarta.validation.constraints.Min(value = 0, message = "Business seats must be zero or positive")
    private Integer businessSeats;

    @NotNull(message = "First class seats is required")
    @jakarta.validation.constraints.Min(value = 0, message = "First class seats must be zero or positive")
    private Integer firstClassSeats;

    // Constructors
    public FlightRequest() {}

    // Getters and Setters
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public Long getAircraftId() { return aircraftId; }
    public void setAircraftId(Long aircraftId) { this.aircraftId = aircraftId; }

    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }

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

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Long> getCrewIds() { return crewIds; }
    public void setCrewIds(List<Long> crewIds) { this.crewIds = crewIds; }

    public BigDecimal getEconomyPrice() { return economyPrice; }
    public void setEconomyPrice(BigDecimal economyPrice) { this.economyPrice = economyPrice; }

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

    // Custom validation annotation for seat distribution
    @Target({ElementType.TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Constraint(validatedBy = SeatDistributionValidator.class)
    public @interface ValidSeatDistribution {
        String message() default "Economy + Business + First class seats must equal total seats (100% capacity utilization required)";
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }
}
