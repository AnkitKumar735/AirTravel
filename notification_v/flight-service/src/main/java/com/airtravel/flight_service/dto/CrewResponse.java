package com.airtravel.flight_service.dto;

import java.time.LocalDateTime;

/**
 * Crew Response DTO for returning crew member information
 */
public class CrewResponse {

    private Long crewId;
    private String crewCode;
    private String name;
    private String position;
    private String status;
    private LocalDateTime createdAt;

    // Constructors
    public CrewResponse() {}

    public CrewResponse(Long crewId, String crewCode, String name, String position,
                       String status, LocalDateTime createdAt) {
        this.crewId = crewId;
        this.crewCode = crewCode;
        this.name = name;
        this.position = position;
        this.status = status;
        this.createdAt = createdAt;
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

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
