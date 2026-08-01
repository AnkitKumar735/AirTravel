package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Crew Service Interface
 * Defines business logic operations for crew management
 */
public interface CrewServiceInterface {

    /**
     * Create a new crew member
     */
    CrewResponse createCrew(CrewRequest crewRequest);

    /**
     * Get all crew members
     */
    List<CrewResponse> getAllCrew();

    /**
     * Get crew member by ID
     */
    Optional<CrewResponse> getCrewById(Long id);

    /**
     * Get crew member by crew code
     */
    Optional<CrewResponse> getCrewByCode(String crewCode);

    /**
     * Check if crew code exists
     */
    boolean existsByCrewCode(String crewCode);

    /**
     * Get available crew members
     */
    List<CrewResponse> getAvailableCrew();

    /**
     * Get crew members by position (using string)
     */
    List<CrewResponse> getCrewByPosition(String position);

    /**
     * Get available crew members by position (using string)
     */
    List<CrewResponse> getAvailableCrewByPosition(String position);

    /**
     * Update crew member
     */
    CrewResponse updateCrew(Long id, CrewRequest crewRequest);

    /**
     * Update crew member status (using string)
     */
    CrewResponse updateCrewStatus(Long id, String status);

    /**
     * Delete crew member
     */
    void deleteCrew(Long id);

    /**
     * Get crew statistics
     */
    Map<String, Object> getCrewStats();

    /**
     * Get crew members by status (using string)
     */
    List<CrewResponse> getCrewByStatus(String status);
}
