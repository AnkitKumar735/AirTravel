package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.entity.Crew;
import org.springframework.stereotype.Component;

/**
 * Mapper for Crew entity and DTOs
 */
@Component
public class CrewMapper {

    /**
     * Convert CrewRequest DTO to Crew entity
     */
    public Crew toEntity(CrewRequest request) {
        if (request == null) {
            return null;
        }

        Crew crew = new Crew();
        crew.setCrewCode(request.getCrewCode());
        crew.setName(request.getName());

        if (request.getPosition() != null) {
            try {
                crew.setPosition(Crew.Position.valueOf(request.getPosition().toUpperCase()));
            } catch (IllegalArgumentException e) {
                crew.setPosition(Crew.Position.FLIGHT_ATTENDANT);
            }
        }

        if (request.getStatus() != null) {
            try {
                crew.setStatus(Crew.Status.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                crew.setStatus(Crew.Status.AVAILABLE);
            }
        }

        return crew;
    }

    /**
     * Convert Crew entity to CrewResponse DTO
     */
    public CrewResponse toResponse(Crew crew) {
        if (crew == null) {
            return null;
        }

        CrewResponse response = new CrewResponse();
        response.setCrewId(crew.getCrewId());
        response.setCrewCode(crew.getCrewCode());
        response.setName(crew.getName());
        response.setPosition(crew.getPosition() != null ? crew.getPosition().name() : null);
        response.setStatus(crew.getStatus() != null ? crew.getStatus().name() : null);
        response.setCreatedAt(crew.getCreatedAt());

        return response;
    }

    /**
     * Update existing Crew entity with CrewRequest data
     */
    public void updateEntityFromRequest(Crew crew, CrewRequest request) {
        if (crew == null || request == null) {
            return;
        }

        if (request.getCrewCode() != null) {
            crew.setCrewCode(request.getCrewCode());
        }
        if (request.getName() != null) {
            crew.setName(request.getName());
        }

        if (request.getPosition() != null) {
            try {
                crew.setPosition(Crew.Position.valueOf(request.getPosition().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing position if invalid
            }
        }

        if (request.getStatus() != null) {
            try {
                crew.setStatus(Crew.Status.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing status if invalid
            }
        }
    }
}
