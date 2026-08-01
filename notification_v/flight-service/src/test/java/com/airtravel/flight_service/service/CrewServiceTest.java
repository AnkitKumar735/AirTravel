package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.entity.Crew;
import com.airtravel.flight_service.mapper.CrewMapper;
import com.airtravel.flight_service.repository.CrewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CrewService
 */
@ExtendWith(MockitoExtension.class)
class CrewServiceTest {

    @Mock
    private CrewRepository crewRepository;

    @Mock
    private CrewMapper crewMapper;

    @InjectMocks
    private CrewService crewService;

    private CrewRequest crewRequest;
    private Crew crew;
    private CrewResponse crewResponse;

    @BeforeEach
    void setUp() {
        // Sample test data
        crewRequest = new CrewRequest();
        crewRequest.setCrewCode("P001");
        crewRequest.setName("John Smith");
        crewRequest.setPosition("PILOT");
        crewRequest.setStatus("AVAILABLE");

        crew = new Crew();
        crew.setCrewId(1L);
        crew.setCrewCode("P001");
        crew.setName("John Smith");
        crew.setPosition(Crew.Position.PILOT);
        crew.setStatus(Crew.Status.AVAILABLE);
        crew.setCreatedAt(LocalDateTime.now());

        crewResponse = new CrewResponse();
        crewResponse.setCrewId(1L);
        crewResponse.setCrewCode("P001");
        crewResponse.setName("John Smith");
        crewResponse.setPosition("PILOT");
        crewResponse.setStatus("AVAILABLE");
        crewResponse.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createCrew_Success() {
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(false);
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.createCrew(crewRequest);

        assertNotNull(result);
        assertEquals("P001", result.getCrewCode());
        assertEquals("John Smith", result.getName());
        assertEquals("PILOT", result.getPosition());
        assertEquals("AVAILABLE", result.getStatus());

        verify(crewRepository, times(1)).existsByCrewCode("P001");
        verify(crewRepository, times(1)).save(crew);
        verify(crewMapper, times(1)).toEntity(crewRequest);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void createCrew_ThrowsExceptionForDuplicateCrewCode() {
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.createCrew(crewRequest);
        });

        assertEquals("Crew code 'P001' already exists. Crew codes must be unique.", exception.getMessage());
        verify(crewRepository, times(1)).existsByCrewCode("P001");
        verify(crewRepository, never()).save(any());
    }

    @Test
    void createCrew_ThrowsExceptionForEmptyName() {
        crew.setName("");
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.createCrew(crewRequest);
        });

        assertEquals("Crew member name is required", exception.getMessage());
        verify(crewRepository, never()).save(any());
    }

    @Test
    void createCrew_ThrowsExceptionForNullName() {
        crew.setName(null);
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.createCrew(crewRequest);
        });

        assertEquals("Crew member name is required", exception.getMessage());
        verify(crewRepository, never()).save(any());
    }

    @Test
    void createCrew_ThrowsExceptionForWhitespaceOnlyName() {
        crew.setName("   ");
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.createCrew(crewRequest);
        });

        assertEquals("Crew member name is required", exception.getMessage());
        verify(crewRepository, never()).save(any());
    }

    @Test
    void createCrew_ThrowsExceptionForNullPosition() {
        crew.setPosition(null);
        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("P001")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.createCrew(crewRequest);
        });

        assertEquals("Crew position is required", exception.getMessage());
        verify(crewRepository, never()).save(any());
    }

    @Test
    void getAllCrew_Success() {
        List<Crew> crewList = Arrays.asList(crew);
        when(crewRepository.findAll()).thenReturn(crewList);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getAllCrew();

        assertEquals(1, result.size());
        assertEquals("P001", result.get(0).getCrewCode());
        verify(crewRepository, times(1)).findAll();
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getAllCrew_EmptyList() {
        when(crewRepository.findAll()).thenReturn(Collections.emptyList());

        List<CrewResponse> result = crewService.getAllCrew();

        assertTrue(result.isEmpty());
        verify(crewRepository, times(1)).findAll();
        verify(crewMapper, never()).toResponse(any());
    }

    @Test
    void getCrewById_Success() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        Optional<CrewResponse> result = crewService.getCrewById(1L);

        assertTrue(result.isPresent());
        assertEquals("P001", result.get().getCrewCode());
        verify(crewRepository, times(1)).findById(1L);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getCrewById_NotFound() {
        when(crewRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<CrewResponse> result = crewService.getCrewById(999L);

        assertFalse(result.isPresent());
        verify(crewRepository, times(1)).findById(999L);
        verify(crewMapper, never()).toResponse(any());
    }

    @Test
    void getCrewByCode_Success() {
        when(crewRepository.findByCrewCode("P001")).thenReturn(Optional.of(crew));
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        Optional<CrewResponse> result = crewService.getCrewByCode("P001");

        assertTrue(result.isPresent());
        assertEquals("P001", result.get().getCrewCode());
        verify(crewRepository, times(1)).findByCrewCode("P001");
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getCrewByCode_NotFound() {
        when(crewRepository.findByCrewCode("UNKNOWN")).thenReturn(Optional.empty());

        Optional<CrewResponse> result = crewService.getCrewByCode("UNKNOWN");

        assertFalse(result.isPresent());
        verify(crewRepository, times(1)).findByCrewCode("UNKNOWN");
        verify(crewMapper, never()).toResponse(any());
    }

    @Test
    void existsByCrewCode_True() {
        when(crewRepository.existsByCrewCode("P001")).thenReturn(true);

        boolean result = crewService.existsByCrewCode("P001");

        assertTrue(result);
        verify(crewRepository, times(1)).existsByCrewCode("P001");
    }

    @Test
    void existsByCrewCode_False() {
        when(crewRepository.existsByCrewCode("UNKNOWN")).thenReturn(false);

        boolean result = crewService.existsByCrewCode("UNKNOWN");

        assertFalse(result);
        verify(crewRepository, times(1)).existsByCrewCode("UNKNOWN");
    }

    @Test
    void getAvailableCrew_Success() {
        List<Crew> availableCrew = Arrays.asList(crew);
        when(crewRepository.findAvailableCrew()).thenReturn(availableCrew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getAvailableCrew();

        assertEquals(1, result.size());
        assertEquals("AVAILABLE", result.get(0).getStatus());
        verify(crewRepository, times(1)).findAvailableCrew();
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getAvailableCrew_EmptyList() {
        when(crewRepository.findAvailableCrew()).thenReturn(Collections.emptyList());

        List<CrewResponse> result = crewService.getAvailableCrew();

        assertTrue(result.isEmpty());
        verify(crewRepository, times(1)).findAvailableCrew();
        verify(crewMapper, never()).toResponse(any());
    }

    @Test
    void getCrewByPosition_Success() {
        List<Crew> pilots = Arrays.asList(crew);
        when(crewRepository.findByPosition(Crew.Position.PILOT)).thenReturn(pilots);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getCrewByPosition("PILOT");

        assertEquals(1, result.size());
        assertEquals("PILOT", result.get(0).getPosition());
        verify(crewRepository, times(1)).findByPosition(Crew.Position.PILOT);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getCrewByPosition_CaseInsensitive() {
        List<Crew> pilots = Arrays.asList(crew);
        when(crewRepository.findByPosition(Crew.Position.PILOT)).thenReturn(pilots);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getCrewByPosition("pilot");

        assertEquals(1, result.size());
        verify(crewRepository, times(1)).findByPosition(Crew.Position.PILOT);
    }

    @Test
    void getCrewByPosition_InvalidPosition() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.getCrewByPosition("INVALID_POSITION");
        });

        assertNotNull(exception);
        verify(crewRepository, never()).findByPosition(any());
    }

    @Test
    void getAvailableCrewByPosition_Success() {
        List<Crew> availablePilots = Arrays.asList(crew);
        when(crewRepository.findAvailableCrewByPosition(Crew.Position.PILOT)).thenReturn(availablePilots);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getAvailableCrewByPosition("PILOT");

        assertEquals(1, result.size());
        assertEquals("PILOT", result.get(0).getPosition());
        assertEquals("AVAILABLE", result.get(0).getStatus());
        verify(crewRepository, times(1)).findAvailableCrewByPosition(Crew.Position.PILOT);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getAvailableCrewByPosition_FlightAttendant() {
        crew.setPosition(Crew.Position.FLIGHT_ATTENDANT);
        crewResponse.setPosition("FLIGHT_ATTENDANT");

        List<Crew> availableFA = Arrays.asList(crew);
        when(crewRepository.findAvailableCrewByPosition(Crew.Position.FLIGHT_ATTENDANT)).thenReturn(availableFA);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getAvailableCrewByPosition("FLIGHT_ATTENDANT");

        assertEquals(1, result.size());
        assertEquals("FLIGHT_ATTENDANT", result.get(0).getPosition());
        verify(crewRepository, times(1)).findAvailableCrewByPosition(Crew.Position.FLIGHT_ATTENDANT);
    }

    @Test
    void getAvailableCrewByPosition_InvalidPosition() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.getAvailableCrewByPosition("INVALID_POSITION");
        });

        assertNotNull(exception);
        verify(crewRepository, never()).findAvailableCrewByPosition(any());
    }

    @Test
    void updateCrew_Success() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.updateCrew(1L, crewRequest);

        assertNotNull(result);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewMapper, times(1)).updateEntityFromRequest(crew, crewRequest);
        verify(crewRepository, times(1)).save(crew);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void updateCrew_NotFound() {
        when(crewRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            crewService.updateCrew(999L, crewRequest);
        });

        assertEquals("Crew member not found", exception.getMessage());
        verify(crewRepository, times(1)).findById(999L);
        verify(crewRepository, never()).save(any());
    }

    @Test
    void updateCrew_ThrowsExceptionForDuplicateCrewCode() {
        crewRequest.setCrewCode("P002");
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.existsByCrewCode("P002")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            crewService.updateCrew(1L, crewRequest);
        });

        assertEquals("Crew code already exists", exception.getMessage());
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, times(1)).existsByCrewCode("P002");
        verify(crewRepository, never()).save(any());
    }

    @Test
    void updateCrew_AllowsSameCrewCode() {
        // Update with same crew code should be allowed
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.updateCrew(1L, crewRequest);

        assertNotNull(result);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, never()).existsByCrewCode(any()); // Should not check since code is the same
        verify(crewRepository, times(1)).save(crew);
    }

    @Test
    void updateCrew_WithNullCrewCode() {
        crewRequest.setCrewCode(null);
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.updateCrew(1L, crewRequest);

        assertNotNull(result);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, never()).existsByCrewCode(any());
        verify(crewRepository, times(1)).save(crew);
    }

    @Test
    void updateCrewStatus_Success() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.updateCrewStatus(1L, "ASSIGNED");

        assertNotNull(result);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, times(1)).save(crew);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void updateCrewStatus_CaseInsensitive() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.updateCrewStatus(1L, "assigned");

        assertNotNull(result);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, times(1)).save(crew);
    }

    @Test
    void updateCrewStatus_NotFound() {
        when(crewRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            crewService.updateCrewStatus(999L, "ASSIGNED");
        });

        assertEquals("Crew member not found", exception.getMessage());
        verify(crewRepository, times(1)).findById(999L);
        verify(crewRepository, never()).save(any());
    }

    @Test
    void updateCrewStatus_InvalidStatus() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.updateCrewStatus(1L, "INVALID_STATUS");
        });

        assertNotNull(exception);
        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, never()).save(any());
    }

    @Test
    void deleteCrew_Success() {
        when(crewRepository.findById(1L)).thenReturn(Optional.of(crew));

        assertDoesNotThrow(() -> {
            crewService.deleteCrew(1L);
        });

        verify(crewRepository, times(1)).findById(1L);
        verify(crewRepository, times(1)).delete(crew);
    }

    @Test
    void deleteCrew_NotFound() {
        when(crewRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            crewService.deleteCrew(999L);
        });

        assertEquals("Crew member not found", exception.getMessage());
        verify(crewRepository, times(1)).findById(999L);
        verify(crewRepository, never()).delete(any());
    }

    @Test
    void getCrewStats_Success() {
        when(crewRepository.count()).thenReturn(10L);
        when(crewRepository.countByStatus(Crew.Status.AVAILABLE)).thenReturn(6L);
        when(crewRepository.countByStatus(Crew.Status.ASSIGNED)).thenReturn(3L);
        when(crewRepository.countByStatus(Crew.Status.UNAVAILABLE)).thenReturn(1L);
        when(crewRepository.countByPosition(Crew.Position.PILOT)).thenReturn(2L);
        when(crewRepository.countByPosition(Crew.Position.CO_PILOT)).thenReturn(2L);
        when(crewRepository.countByPosition(Crew.Position.FLIGHT_ATTENDANT)).thenReturn(6L);

        Map<String, Object> result = crewService.getCrewStats();

        assertEquals(10L, result.get("total"));
        assertEquals(6L, result.get("available"));
        assertEquals(3L, result.get("assigned"));
        assertEquals(1L, result.get("unavailable"));
        assertEquals(2L, result.get("pilots"));
        assertEquals(2L, result.get("coPilots"));
        assertEquals(6L, result.get("flightAttendants"));

        verify(crewRepository, times(1)).count();
        verify(crewRepository, times(1)).countByStatus(Crew.Status.AVAILABLE);
        verify(crewRepository, times(1)).countByStatus(Crew.Status.ASSIGNED);
        verify(crewRepository, times(1)).countByStatus(Crew.Status.UNAVAILABLE);
        verify(crewRepository, times(1)).countByPosition(Crew.Position.PILOT);
        verify(crewRepository, times(1)).countByPosition(Crew.Position.CO_PILOT);
        verify(crewRepository, times(1)).countByPosition(Crew.Position.FLIGHT_ATTENDANT);
    }

    @Test
    void getCrewByStatus_Success() {
        List<Crew> availableCrew = Arrays.asList(crew);
        when(crewRepository.findByStatus(Crew.Status.AVAILABLE)).thenReturn(availableCrew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getCrewByStatus("AVAILABLE");

        assertEquals(1, result.size());
        assertEquals("AVAILABLE", result.get(0).getStatus());
        verify(crewRepository, times(1)).findByStatus(Crew.Status.AVAILABLE);
        verify(crewMapper, times(1)).toResponse(crew);
    }

    @Test
    void getCrewByStatus_CaseInsensitive() {
        List<Crew> availableCrew = Arrays.asList(crew);
        when(crewRepository.findByStatus(Crew.Status.AVAILABLE)).thenReturn(availableCrew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        List<CrewResponse> result = crewService.getCrewByStatus("available");

        assertEquals(1, result.size());
        verify(crewRepository, times(1)).findByStatus(Crew.Status.AVAILABLE);
    }

    @Test
    void getCrewByStatus_InvalidStatus() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            crewService.getCrewByStatus("INVALID_STATUS");
        });

        assertNotNull(exception);
        verify(crewRepository, never()).findByStatus(any());
    }

    @Test
    void getCrewByStatus_EmptyList() {
        when(crewRepository.findByStatus(Crew.Status.UNAVAILABLE)).thenReturn(Collections.emptyList());

        List<CrewResponse> result = crewService.getCrewByStatus("UNAVAILABLE");

        assertTrue(result.isEmpty());
        verify(crewRepository, times(1)).findByStatus(Crew.Status.UNAVAILABLE);
        verify(crewMapper, never()).toResponse(any());
    }

    @Test
    void createCrew_FlightAttendantSuccess() {
        crewRequest.setCrewCode("FA001");
        crewRequest.setPosition("FLIGHT_ATTENDANT");

        crew.setCrewCode("FA001");
        crew.setPosition(Crew.Position.FLIGHT_ATTENDANT);

        crewResponse.setCrewCode("FA001");
        crewResponse.setPosition("FLIGHT_ATTENDANT");

        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("FA001")).thenReturn(false);
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.createCrew(crewRequest);

        assertNotNull(result);
        assertEquals("FA001", result.getCrewCode());
        assertEquals("FLIGHT_ATTENDANT", result.getPosition());
        verify(crewRepository, times(1)).save(crew);
    }

    @Test
    void createCrew_CoPilotSuccess() {
        crewRequest.setCrewCode("CP001");
        crewRequest.setPosition("CO_PILOT");

        crew.setCrewCode("CP001");
        crew.setPosition(Crew.Position.CO_PILOT);

        crewResponse.setCrewCode("CP001");
        crewResponse.setPosition("CO_PILOT");

        when(crewMapper.toEntity(crewRequest)).thenReturn(crew);
        when(crewRepository.existsByCrewCode("CP001")).thenReturn(false);
        when(crewRepository.save(crew)).thenReturn(crew);
        when(crewMapper.toResponse(crew)).thenReturn(crewResponse);

        CrewResponse result = crewService.createCrew(crewRequest);

        assertNotNull(result);
        assertEquals("CP001", result.getCrewCode());
        assertEquals("CO_PILOT", result.getPosition());
        verify(crewRepository, times(1)).save(crew);
    }
}
