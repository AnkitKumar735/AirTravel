package com.airtravel.flight_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

/**
 * Crew entity for Epic 2 - Flight Management
 * Supports admin crew assignment to flights
 */
@Entity
@Table(name = "crew", uniqueConstraints = {
    @UniqueConstraint(name = "uk_crew_code", columnNames = "crew_code")
})
public class Crew {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "crew_id")
    private Long crewId;

    @NotBlank(message = "Crew code is required")
    @Column(name = "crew_code", unique = true, nullable = false)
    private String crewCode;

    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Position position;

    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Position {
        PILOT, CO_PILOT, FLIGHT_ATTENDANT
    }

    public enum Status {
        AVAILABLE, ASSIGNED, UNAVAILABLE
    }

    // Constructors
    public Crew() {}

    public Crew(String crewCode, String name, Position position) {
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

    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
