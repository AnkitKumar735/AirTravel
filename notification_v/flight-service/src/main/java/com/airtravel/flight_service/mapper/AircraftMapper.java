package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.entity.Aircraft;
import org.springframework.stereotype.Component;

/**
 * Mapper for Aircraft entity and DTOs
 */
@Component
public class AircraftMapper {

    /**
     * Convert AircraftRequest DTO to Aircraft entity
     */
    public Aircraft toEntity(AircraftRequest request) {
        if (request == null) {
            return null;
        }

        Aircraft aircraft = new Aircraft();
        aircraft.setAircraftNumber(request.getAircraftNumber());
        aircraft.setAircraftCode(request.getAircraftCode());
        aircraft.setModel(request.getModel());
        aircraft.setManufacturer(request.getManufacturer());
        aircraft.setCapacity(request.getCapacity());

        // Set seat configuration if provided
        aircraft.setEconomySeats(request.getEconomySeats());
        aircraft.setBusinessSeats(request.getBusinessSeats());
        aircraft.setFirstClassSeats(request.getFirstClassSeats());

        if (request.getStatus() != null) {
            try {
                aircraft.setStatus(Aircraft.Status.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                aircraft.setStatus(Aircraft.Status.ACTIVE);
            }
        }

        return aircraft;
    }

    /**
     * Convert Aircraft entity to AircraftResponse DTO
     */
    public AircraftResponse toResponse(Aircraft aircraft) {
        if (aircraft == null) {
            return null;
        }

        AircraftResponse response = new AircraftResponse();
        response.setAircraftId(aircraft.getAircraftId());
        response.setAircraftNumber(aircraft.getAircraftNumber());
        response.setAircraftCode(aircraft.getAircraftCode());
        response.setModel(aircraft.getModel());
        response.setManufacturer(aircraft.getManufacturer());
        response.setCapacity(aircraft.getCapacity());
        response.setStatus(aircraft.getStatus() != null ? aircraft.getStatus().name() : null);
        response.setCreatedAt(aircraft.getCreatedAt());

        // Map seat configuration fields
        response.setEconomySeats(aircraft.getEconomySeats());
        response.setBusinessSeats(aircraft.getBusinessSeats());
        response.setFirstClassSeats(aircraft.getFirstClassSeats());
        response.setSeatConfigurationLocked(aircraft.getSeatConfigurationLocked());

        return response;
    }

    /**
     * Update existing Aircraft entity with AircraftRequest data
     */
    public void updateEntityFromRequest(Aircraft aircraft, AircraftRequest request) {
        if (aircraft == null || request == null) {
            return;
        }

        if (request.getAircraftNumber() != null) {
            aircraft.setAircraftNumber(request.getAircraftNumber());
        }
        if (request.getAircraftCode() != null) {
            aircraft.setAircraftCode(request.getAircraftCode());
        }
        if (request.getModel() != null) {
            aircraft.setModel(request.getModel());
        }
        if (request.getManufacturer() != null) {
            aircraft.setManufacturer(request.getManufacturer());
        }
        if (request.getCapacity() != null) {
            aircraft.setCapacity(request.getCapacity());
        }

        // Update seat configuration if provided
        if (request.getEconomySeats() != null) {
            aircraft.setEconomySeats(request.getEconomySeats());
        }
        if (request.getBusinessSeats() != null) {
            aircraft.setBusinessSeats(request.getBusinessSeats());
        }
        if (request.getFirstClassSeats() != null) {
            aircraft.setFirstClassSeats(request.getFirstClassSeats());
        }

        if (request.getStatus() != null) {
            try {
                aircraft.setStatus(Aircraft.Status.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing status if invalid
            }
        }
    }
}
