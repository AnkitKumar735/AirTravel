package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.entity.Aircraft;
import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.mapper.AircraftMapper;
import com.airtravel.flight_service.repository.AircraftRepository;
import com.airtravel.flight_service.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Aircraft Service with seat configuration management
 * Ensures industry-standard aircraft management practices
 */
@Service
@Transactional
public class AircraftService {

    @Autowired
    private AircraftRepository aircraftRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AircraftMapper aircraftMapper;

    /**
     * Create new aircraft with duplicate validation
     */
    public AircraftResponse createAircraft(AircraftRequest aircraftRequest) {
        Aircraft aircraft = aircraftMapper.toEntity(aircraftRequest);

        // Ensure aircraft number (internal unique identifier) exists
        if (aircraft.getAircraftNumber() == null || aircraft.getAircraftNumber().isBlank()) {
            aircraft.setAircraftNumber(generateUniqueAircraftNumber());
        } else {
            if (aircraftRepository.existsByAircraftNumber(aircraft.getAircraftNumber())) {
                throw new IllegalArgumentException("Aircraft number '" + aircraft.getAircraftNumber() + "' already exists.");
            }
        }

        // Validate aircraft code uniqueness if provided
        if (aircraft.getAircraftCode() != null && !aircraft.getAircraftCode().isBlank()) {
            if (aircraftRepository.existsByAircraftCode(aircraft.getAircraftCode())) {
                throw new IllegalArgumentException("Aircraft code '" + aircraft.getAircraftCode() +
                    "' already exists. Aircraft codes must be unique.");
            }
        }

        // Validate basic aircraft data
        if (aircraft.getCapacity() == null || aircraft.getCapacity() <= 0) {
            throw new IllegalArgumentException("Aircraft capacity must be a positive number");
        }

        // Initialize or validate seat configuration
        if (aircraft.getEconomySeats() == null || aircraft.getBusinessSeats() == null ||
            aircraft.getFirstClassSeats() == null) {
            initializeDefaultSeatConfiguration(aircraft);
        } else {
            validateSeatConfiguration(aircraft);
        }

        Aircraft savedAircraft = aircraftRepository.save(aircraft);
        return aircraftMapper.toResponse(savedAircraft);
    }

    /**
     * Configure aircraft seat layout - can only be done once
     */
    public AircraftResponse configureSeatLayout(Long aircraftId, Integer economySeats,
                                      Integer businessSeats, Integer firstClassSeats) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
            .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        if (aircraft.getSeatConfigurationLocked()) {
            throw new IllegalStateException("Seat configuration is already locked. " +
                "Cannot modify seat layout after flights have been created with this aircraft.");
        }

        // Check if any flights are already assigned to this aircraft
        List<Flight> existingFlights = flightRepository.findByAircraft_AircraftId(aircraftId);
        if (!existingFlights.isEmpty()) {
            throw new IllegalStateException("Cannot modify seat configuration. " +
                "Aircraft is already assigned to " + existingFlights.size() + " flight(s).");
        }

        // Configure the seat layout
        aircraft.configureSeatLayout(economySeats, businessSeats, firstClassSeats);
        Aircraft savedAircraft = aircraftRepository.save(aircraft);
        return aircraftMapper.toResponse(savedAircraft);
    }

    /**
     * Lock seat configuration (prevent further modifications)
     */
    public AircraftResponse lockSeatConfiguration(Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
            .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        aircraft.lockSeatConfiguration();
        Aircraft savedAircraft = aircraftRepository.save(aircraft);
        return aircraftMapper.toResponse(savedAircraft);
    }

    /**
     * Get aircraft available for seat configuration
     */
    public List<AircraftResponse> getAvailableAircraftForConfiguration() {
        List<Aircraft> aircraft = aircraftRepository.findBySeatConfigurationLocked(false);
        return aircraft.stream()
                .map(aircraftMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get aircraft available for flight creation (configured and locked)
     */
    public List<AircraftResponse> getAvailableAircraftForFlights() {
        List<Aircraft> aircraft = aircraftRepository.findBySeatConfigurationLockedAndStatus(true, Aircraft.Status.ACTIVE);
        return aircraft.stream()
                .map(aircraftMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all active aircraft
     */
    public List<AircraftResponse> getAllActiveAircraft() {
        List<Aircraft> aircraft = aircraftRepository.findByStatus(Aircraft.Status.ACTIVE);
        return aircraft.stream()
                .map(aircraftMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all aircraft (any status)
     */
    public List<AircraftResponse> getAllAircraft() {
        List<Aircraft> aircraft = aircraftRepository.findAll();
        return aircraft.stream()
                .map(aircraftMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get aircraft by ID
     */
    public AircraftResponse getAircraftById(Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found with ID: " + aircraftId));
        return aircraftMapper.toResponse(aircraft);
    }

    /**
     * Get aircraft by status
     */
    public List<AircraftResponse> getAircraftByStatus(Aircraft.Status status) {
        List<Aircraft> aircraft = aircraftRepository.findByStatus(status);
        return aircraft.stream()
                .map(aircraftMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get aircraft by status string (for controller use)
     */
    public List<AircraftResponse> getAircraftByStatusString(String status) {
        Aircraft.Status enumStatus = Aircraft.Status.valueOf(status.toUpperCase());
        return getAircraftByStatus(enumStatus);
    }

    /**
     * Update aircraft status using string (for controller use)
     */
    public AircraftResponse updateAircraftStatusString(Long aircraftId, String status) {
        Aircraft.Status enumStatus = Aircraft.Status.valueOf(status.toUpperCase());
        return updateAircraftStatus(aircraftId, enumStatus);
    }

    /**
     * Update aircraft (with seat configuration protection)
     */
    public AircraftResponse updateAircraft(Long aircraftId, AircraftRequest aircraftRequest) {
        Aircraft existingAircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found with ID: " + aircraftId));

        // Handle aircraftNumber update (rare, but allow if uniqueness maintained and not blank)
        if (aircraftRequest.getAircraftNumber() != null && !aircraftRequest.getAircraftNumber().isBlank() &&
            !aircraftRequest.getAircraftNumber().equals(existingAircraft.getAircraftNumber())) {
            if (aircraftRepository.existsByAircraftNumber(aircraftRequest.getAircraftNumber())) {
                throw new IllegalArgumentException("Aircraft number '" + aircraftRequest.getAircraftNumber() + "' already exists.");
            }
        }

        // Existing aircraft code uniqueness check
        if (aircraftRequest.getAircraftCode() != null && !aircraftRequest.getAircraftCode().equals(existingAircraft.getAircraftCode())) {
            if (aircraftRequest.getAircraftCode().isBlank()) {
                throw new IllegalArgumentException("Aircraft code cannot be blank");
            }
            if (aircraftRepository.existsByAircraftCode(aircraftRequest.getAircraftCode())) {
                throw new IllegalArgumentException("Aircraft code '" + aircraftRequest.getAircraftCode() +
                    "' already exists. Aircraft codes must be unique.");
            }
        }

        // Prevent changes to seat configuration if locked
        if (existingAircraft.getSeatConfigurationLocked()) {
            if ((aircraftRequest.getEconomySeats() != null && !existingAircraft.getEconomySeats().equals(aircraftRequest.getEconomySeats())) ||
                (aircraftRequest.getBusinessSeats() != null && !existingAircraft.getBusinessSeats().equals(aircraftRequest.getBusinessSeats())) ||
                (aircraftRequest.getFirstClassSeats() != null && !existingAircraft.getFirstClassSeats().equals(aircraftRequest.getFirstClassSeats())) ||
                (aircraftRequest.getCapacity() != null && !existingAircraft.getCapacity().equals(aircraftRequest.getCapacity()))) {
                throw new IllegalStateException("Cannot modify seat configuration or capacity. " +
                    "Aircraft configuration is locked due to existing flight assignments.");
            }
        }

        // Use mapper to update the entity
        aircraftMapper.updateEntityFromRequest(existingAircraft, aircraftRequest);

        // Validate seat configuration if not locked and seat data was provided
        if (!existingAircraft.getSeatConfigurationLocked() &&
            (aircraftRequest.getEconomySeats() != null || aircraftRequest.getBusinessSeats() != null ||
             aircraftRequest.getFirstClassSeats() != null || aircraftRequest.getCapacity() != null)) {
            validateSeatConfiguration(existingAircraft);
        }

        Aircraft savedAircraft = aircraftRepository.save(existingAircraft);
        return aircraftMapper.toResponse(savedAircraft);
    }

    /**
     * Update aircraft status only
     */
    public AircraftResponse updateAircraftStatus(Long aircraftId, Aircraft.Status status) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found with ID: " + aircraftId));

        aircraft.setStatus(status);
        Aircraft savedAircraft = aircraftRepository.save(aircraft);
        return aircraftMapper.toResponse(savedAircraft);
    }

    /**
     * Delete aircraft (only if no flights assigned)
     */
    public void deleteAircraft(Long aircraftId) {
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
            .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        // Check if aircraft is assigned to any flights
        List<Flight> assignedFlights = flightRepository.findByAircraft_AircraftId(aircraftId);
        if (!assignedFlights.isEmpty()) {
            throw new IllegalStateException("Cannot delete aircraft. " +
                "It is assigned to " + assignedFlights.size() + " flight(s). " +
                "Please remove aircraft from all flights first or change aircraft status to RETIRED.");
        }

        aircraftRepository.delete(aircraft);
    }

    /**
     * Get distinct aircraft models for dropdown
     */
    public List<String> getDistinctModels() {
        return aircraftRepository.findDistinctModels();
    }

    /**
     * Get distinct aircraft manufacturers for dropdown
     */
    public List<String> getDistinctManufacturers() {
        return aircraftRepository.findDistinctManufacturers();
    }

    /**
     * Get aircraft by code
     */
    public AircraftResponse getAircraftByCode(String aircraftCode) {
        Aircraft aircraft = aircraftRepository.findByAircraftCode(aircraftCode)
                .orElseThrow(() -> new RuntimeException("Aircraft not found with code: " + aircraftCode));
        return aircraftMapper.toResponse(aircraft);
    }

    /**
     * Validate seat configuration matches aircraft capacity
     */
    private void validateSeatConfiguration(Aircraft aircraft) {
        if (aircraft.getEconomySeats() == null || aircraft.getBusinessSeats() == null ||
            aircraft.getFirstClassSeats() == null) {
            throw new IllegalArgumentException("All seat class configurations must be specified");
        }

        int totalConfiguredSeats = aircraft.getEconomySeats() + aircraft.getBusinessSeats() +
                                  aircraft.getFirstClassSeats();

        if (totalConfiguredSeats != aircraft.getCapacity()) {
            throw new IllegalArgumentException(
                String.format("Seat configuration must equal aircraft capacity. " +
                    "Economy(%d) + Business(%d) + First(%d) = %d, but aircraft capacity is %d",
                    aircraft.getEconomySeats(), aircraft.getBusinessSeats(), aircraft.getFirstClassSeats(),
                    totalConfiguredSeats, aircraft.getCapacity()));
        }

        if (aircraft.getEconomySeats() <= 0 || aircraft.getBusinessSeats() <= 0 ||
            aircraft.getFirstClassSeats() <= 0) {
            throw new IllegalArgumentException("All seat classes must have at least 1 seat");
        }
    }

    /**
     * Initialize default seat configuration for new aircraft
     */
    private void initializeDefaultSeatConfiguration(Aircraft aircraft) {
        int capacity = aircraft.getCapacity();

        // Industry standard distribution: 70% Economy, 20% Business, 10% First Class
        int economySeats = (int) Math.ceil(capacity * 0.7);
        int businessSeats = (int) Math.ceil(capacity * 0.2);
        int firstClassSeats = capacity - economySeats - businessSeats;

        // Ensure at least 1 seat in each class
        if (firstClassSeats <= 0) {
            firstClassSeats = 1;
            businessSeats = capacity - economySeats - firstClassSeats;
        }
        if (businessSeats <= 0) {
            businessSeats = 1;
            economySeats = capacity - businessSeats - firstClassSeats;
        }

        aircraft.setEconomySeats(economySeats);
        aircraft.setBusinessSeats(businessSeats);
        aircraft.setFirstClassSeats(firstClassSeats);
    }

    /**
     * Generate a unique aircraft number
     */
    private String generateUniqueAircraftNumber() {
        // Pattern: AC + 8 hex chars (UUID based) e.g., AC3F9A12B
        String candidate;
        int attempts = 0;
        do {
            candidate = "AC" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
            attempts++;
        } while (aircraftRepository.existsByAircraftNumber(candidate) && attempts < 5);

        // Fallback extremely unlikely to be needed, but just in case of repeated collisions
        if (aircraftRepository.existsByAircraftNumber(candidate)) {
            candidate = "AC" + System.currentTimeMillis();
        }
        return candidate;
    }
}
