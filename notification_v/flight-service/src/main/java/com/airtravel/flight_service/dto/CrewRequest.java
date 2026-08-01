package com.airtravel.flight_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Crew Request DTO for creating and updating crew members
 */
public class CrewRequest {

    @NotBlank(message = "Crew code is required")
    private String crewCode;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Position is required")
    private String position; // PILOT, CO_PILOT, FLIGHT_ATTENDANT

    private String status = "AVAILABLE"; // AVAILABLE, ASSIGNED, UNAVAILABLE

    // Constructors
    public CrewRequest() {}

    public CrewRequest(String crewCode, String name, String position) {
        this.crewCode = crewCode;
        this.name = name;
        this.position = position;
    }

    // Getters and Setters
    public String getCrewCode() { return crewCode; }
    public void setCrewCode(String crewCode) { this.crewCode = crewCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
