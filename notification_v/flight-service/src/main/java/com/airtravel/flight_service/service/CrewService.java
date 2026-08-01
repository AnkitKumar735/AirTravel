package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.entity.Crew;
import com.airtravel.flight_service.mapper.CrewMapper;
import com.airtravel.flight_service.repository.CrewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Crew Service Implementation
 * Contains business logic for crew management operations using DTOs
 */
@Service
@Transactional
public class CrewService implements CrewServiceInterface {

    @Autowired
    private CrewRepository crewRepository;

    @Autowired
    private CrewMapper crewMapper;

    @Override
    public CrewResponse createCrew(CrewRequest crewRequest) {
        Crew crew = crewMapper.toEntity(crewRequest);
        
        // Enhanced validation with detailed error message
        if (crewRepository.existsByCrewCode(crew.getCrewCode())) {
            throw new IllegalArgumentException("Crew code '" + crew.getCrewCode() +
                "' already exists. Crew codes must be unique.");
        }

        // Additional validation
        if (crew.getName() == null || crew.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Crew member name is required");
        }

        if (crew.getPosition() == null) {
            throw new IllegalArgumentException("Crew position is required");
        }

        Crew savedCrew = crewRepository.save(crew);
        return crewMapper.toResponse(savedCrew);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewResponse> getAllCrew() {
        List<Crew> crewList = crewRepository.findAll();
        return crewList.stream()
                .map(crewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CrewResponse> getCrewById(Long id) {
        return crewRepository.findById(id)
                .map(crewMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CrewResponse> getCrewByCode(String crewCode) {
        return crewRepository.findByCrewCode(crewCode)
                .map(crewMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCrewCode(String crewCode) {
        return crewRepository.existsByCrewCode(crewCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewResponse> getAvailableCrew() {
        List<Crew> availableCrew = crewRepository.findAvailableCrew();
        return availableCrew.stream()
                .map(crewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewResponse> getCrewByPosition(String position) {
        Crew.Position crewPosition = Crew.Position.valueOf(position.toUpperCase());
        List<Crew> crewList = crewRepository.findByPosition(crewPosition);
        return crewList.stream()
                .map(crewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewResponse> getAvailableCrewByPosition(String position) {
        Crew.Position crewPosition = Crew.Position.valueOf(position.toUpperCase());
        List<Crew> availableCrew = crewRepository.findAvailableCrewByPosition(crewPosition);
        return availableCrew.stream()
                .map(crewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CrewResponse updateCrew(Long id, CrewRequest crewRequest) {
        Crew existingCrew = crewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crew member not found"));

        // Check if crew code is being changed and if new code already exists
        if (crewRequest.getCrewCode() != null && 
            !existingCrew.getCrewCode().equals(crewRequest.getCrewCode()) &&
            crewRepository.existsByCrewCode(crewRequest.getCrewCode())) {
            throw new RuntimeException("Crew code already exists");
        }

        // Use mapper to update existing crew with new data
        crewMapper.updateEntityFromRequest(existingCrew, crewRequest);

        Crew savedCrew = crewRepository.save(existingCrew);
        return crewMapper.toResponse(savedCrew);
    }

    @Override
    public CrewResponse updateCrewStatus(Long id, String status) {
        Crew crew = crewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crew member not found"));

        Crew.Status crewStatus = Crew.Status.valueOf(status.toUpperCase());
        crew.setStatus(crewStatus);
        
        Crew savedCrew = crewRepository.save(crew);
        return crewMapper.toResponse(savedCrew);
    }

    @Override
    public void deleteCrew(Long id) {
        Crew crew = crewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crew member not found"));

        crewRepository.delete(crew);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCrewStats() {
        return Map.of(
            "total", crewRepository.count(),
            "available", crewRepository.countByStatus(Crew.Status.AVAILABLE),
            "assigned", crewRepository.countByStatus(Crew.Status.ASSIGNED),
            "unavailable", crewRepository.countByStatus(Crew.Status.UNAVAILABLE),
            "pilots", crewRepository.countByPosition(Crew.Position.PILOT),
            "coPilots", crewRepository.countByPosition(Crew.Position.CO_PILOT),
            "flightAttendants", crewRepository.countByPosition(Crew.Position.FLIGHT_ATTENDANT)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrewResponse> getCrewByStatus(String status) {
        Crew.Status crewStatus = Crew.Status.valueOf(status.toUpperCase());
        List<Crew> crewList = crewRepository.findByStatus(crewStatus);
        return crewList.stream()
                .map(crewMapper::toResponse)
                .collect(Collectors.toList());
    }
}
