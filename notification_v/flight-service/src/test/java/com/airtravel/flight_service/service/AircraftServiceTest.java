package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.entity.Aircraft;
import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.mapper.AircraftMapper;
import com.airtravel.flight_service.repository.AircraftRepository;
import com.airtravel.flight_service.repository.FlightRepository;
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
 * Unit tests for AircraftService
 */
@ExtendWith(MockitoExtension.class)
class AircraftServiceTest {

    @Mock
    private AircraftRepository aircraftRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private AircraftMapper aircraftMapper;

    @InjectMocks
    private AircraftService aircraftService;

    private AircraftRequest aircraftRequest;
    private Aircraft aircraft;
    private AircraftResponse aircraftResponse;

    @BeforeEach
    void setUp() {
        // Sample test data
        aircraftRequest = new AircraftRequest();
        aircraftRequest.setAircraftCode("B737-001");
        aircraftRequest.setManufacturer("Boeing");
        aircraftRequest.setModel("Boeing 737-800");
        aircraftRequest.setCapacity(180);
        aircraftRequest.setEconomySeats(126);
        aircraftRequest.setBusinessSeats(36);
        aircraftRequest.setFirstClassSeats(18);

        aircraft = new Aircraft();
        aircraft.setAircraftId(1L);
        aircraft.setAircraftNumber("AC12345678");
        aircraft.setAircraftCode("B737-001");
        aircraft.setManufacturer("Boeing");
        aircraft.setModel("Boeing 737-800");
        aircraft.setCapacity(180);
        aircraft.setEconomySeats(126);
        aircraft.setBusinessSeats(36);
        aircraft.setFirstClassSeats(18);
        aircraft.setStatus(Aircraft.Status.ACTIVE);
        aircraft.setSeatConfigurationLocked(false);
        aircraft.setCreatedAt(LocalDateTime.now());
        aircraft.setUpdatedAt(LocalDateTime.now());

        aircraftResponse = new AircraftResponse();
        aircraftResponse.setAircraftId(1L);
        aircraftResponse.setAircraftNumber("AC12345678");
        aircraftResponse.setAircraftCode("B737-001");
        aircraftResponse.setManufacturer("Boeing");
        aircraftResponse.setModel("Boeing 737-800");
        aircraftResponse.setCapacity(180);
        aircraftResponse.setEconomySeats(126);
        aircraftResponse.setBusinessSeats(36);
        aircraftResponse.setFirstClassSeats(18);
        aircraftResponse.setStatus("ACTIVE");
        aircraftResponse.setSeatConfigurationLocked(false);
    }

    @Test
    void createAircraft_Success() {
        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.createAircraft(aircraftRequest);

        assertNotNull(result);
        assertEquals("B737-001", result.getAircraftCode());
        assertEquals("Boeing", result.getManufacturer());
        assertEquals(180, result.getCapacity());
        verify(aircraftRepository, times(1)).save(aircraft);
        verify(aircraftMapper, times(1)).toResponse(aircraft);
    }

    @Test
    void createAircraft_GeneratesUniqueNumberWhenMissing() {
        aircraftRequest.setAircraftNumber(null);
        aircraft.setAircraftNumber(null);

        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);
        when(aircraftRepository.save(any(Aircraft.class))).thenReturn(aircraft);
        when(aircraftMapper.toResponse(any(Aircraft.class))).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.createAircraft(aircraftRequest);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(any(Aircraft.class));
    }

    @Test
    void createAircraft_ThrowsExceptionForDuplicateAircraftNumber() {
        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(aircraft.getAircraftNumber())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.createAircraft(aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void createAircraft_ThrowsExceptionForDuplicateAircraftCode() {
        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(aircraft.getAircraftCode())).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.createAircraft(aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("Aircraft codes must be unique"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void createAircraft_ThrowsExceptionForInvalidCapacity() {
        aircraftRequest.setCapacity(0);
        aircraft.setCapacity(0);

        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.createAircraft(aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("capacity must be a positive number"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void createAircraft_InitializesDefaultSeatConfiguration() {
        aircraftRequest.setEconomySeats(null);
        aircraftRequest.setBusinessSeats(null);
        aircraftRequest.setFirstClassSeats(null);

        aircraft.setEconomySeats(null);
        aircraft.setBusinessSeats(null);
        aircraft.setFirstClassSeats(null);

        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);
        when(aircraftRepository.save(any(Aircraft.class))).thenReturn(aircraft);
        when(aircraftMapper.toResponse(any(Aircraft.class))).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.createAircraft(aircraftRequest);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(any(Aircraft.class));
    }

    @Test
    void createAircraft_ThrowsExceptionForInvalidSeatConfiguration() {
        aircraftRequest.setEconomySeats(100);
        aircraftRequest.setBusinessSeats(50);
        aircraftRequest.setFirstClassSeats(50); // Total 200, but capacity is 180

        aircraft.setEconomySeats(100);
        aircraft.setBusinessSeats(50);
        aircraft.setFirstClassSeats(50);

        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.createAircraft(aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("Seat configuration must equal aircraft capacity"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void configureSeatLayout_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(flightRepository.findByAircraft_AircraftId(1L)).thenReturn(Collections.emptyList());
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.configureSeatLayout(1L, 120, 40, 20);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(aircraft);
        verify(aircraftMapper, times(1)).toResponse(aircraft);
    }

    @Test
    void configureSeatLayout_ThrowsExceptionWhenLocked() {
        aircraft.setSeatConfigurationLocked(true);
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            aircraftService.configureSeatLayout(1L, 120, 40, 20);
        });

        assertTrue(exception.getMessage().contains("already locked"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void configureSeatLayout_ThrowsExceptionWhenFlightsExist() {
        Flight flight = new Flight();
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(flightRepository.findByAircraft_AircraftId(1L)).thenReturn(Arrays.asList(flight));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            aircraftService.configureSeatLayout(1L, 120, 40, 20);
        });

        assertTrue(exception.getMessage().contains("already assigned to"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void configureSeatLayout_AircraftNotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.configureSeatLayout(999L, 120, 40, 20);
        });

        assertEquals("Aircraft not found", exception.getMessage());
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void lockSeatConfiguration_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.lockSeatConfiguration(1L);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(aircraft);
        verify(aircraftMapper, times(1)).toResponse(aircraft);
    }

    @Test
    void lockSeatConfiguration_AircraftNotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.lockSeatConfiguration(999L);
        });

        assertEquals("Aircraft not found", exception.getMessage());
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void getAvailableAircraftForConfiguration_Success() {
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findBySeatConfigurationLocked(false)).thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAvailableAircraftForConfiguration();

        assertEquals(1, result.size());
        assertEquals("B737-001", result.get(0).getAircraftCode());
        verify(aircraftRepository, times(1)).findBySeatConfigurationLocked(false);
    }

    @Test
    void getAvailableAircraftForFlights_Success() {
        aircraft.setSeatConfigurationLocked(true);
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findBySeatConfigurationLockedAndStatus(true, Aircraft.Status.ACTIVE))
                .thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAvailableAircraftForFlights();

        assertEquals(1, result.size());
        verify(aircraftRepository, times(1))
                .findBySeatConfigurationLockedAndStatus(true, Aircraft.Status.ACTIVE);
    }

    @Test
    void getAllActiveAircraft_Success() {
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findByStatus(Aircraft.Status.ACTIVE)).thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAllActiveAircraft();

        assertEquals(1, result.size());
        verify(aircraftRepository, times(1)).findByStatus(Aircraft.Status.ACTIVE);
    }

    @Test
    void getAllAircraft_Success() {
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findAll()).thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAllAircraft();

        assertEquals(1, result.size());
        verify(aircraftRepository, times(1)).findAll();
    }

    @Test
    void getAircraftById_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.getAircraftById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getAircraftId());
        verify(aircraftRepository, times(1)).findById(1L);
    }

    @Test
    void getAircraftById_NotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.getAircraftById(999L);
        });

        assertTrue(exception.getMessage().contains("Aircraft not found with ID: 999"));
        verify(aircraftRepository, times(1)).findById(999L);
    }

    @Test
    void getAircraftByStatus_Success() {
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findByStatus(Aircraft.Status.ACTIVE)).thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAircraftByStatus(Aircraft.Status.ACTIVE);

        assertEquals(1, result.size());
        verify(aircraftRepository, times(1)).findByStatus(Aircraft.Status.ACTIVE);
    }

    @Test
    void getAircraftByStatusString_Success() {
        List<Aircraft> aircraftList = Arrays.asList(aircraft);
        when(aircraftRepository.findByStatus(Aircraft.Status.ACTIVE)).thenReturn(aircraftList);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        List<AircraftResponse> result = aircraftService.getAircraftByStatusString("ACTIVE");

        assertEquals(1, result.size());
        verify(aircraftRepository, times(1)).findByStatus(Aircraft.Status.ACTIVE);
    }

    @Test
    void getAircraftByStatusString_InvalidStatus() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.getAircraftByStatusString("INVALID_STATUS");
        });

        assertNotNull(exception);
        verify(aircraftRepository, never()).findByStatus(any());
    }

    @Test
    void updateAircraftStatusString_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.updateAircraftStatusString(1L, "MAINTENANCE");

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(aircraft);
    }

//    @Test
//    void updateAircraft_Success() {
//        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
//        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
//        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);
//        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
//        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);
//
//        AircraftResponse result = aircraftService.updateAircraft(1L, aircraftRequest);
//
//        assertNotNull(result);
//        verify(aircraftRepository, times(1)).save(aircraft);
//        verify(aircraftMapper, times(1)).updateEntityFromRequest(aircraft, aircraftRequest);
//    }

    @Test
    void updateAircraft_ThrowsExceptionForDuplicateAircraftNumber() {
        aircraftRequest.setAircraftNumber("DIFFERENT_NUMBER");
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.existsByAircraftNumber("DIFFERENT_NUMBER")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.updateAircraft(1L, aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("already exists"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void updateAircraft_ThrowsExceptionForDuplicateAircraftCode() {
        aircraftRequest.setAircraftCode("DIFFERENT_CODE");
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.existsByAircraftCode("DIFFERENT_CODE")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.updateAircraft(1L, aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("Aircraft codes must be unique"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void updateAircraft_ThrowsExceptionWhenModifyingLockedConfiguration() {
        aircraft.setSeatConfigurationLocked(true);
        aircraftRequest.setEconomySeats(100); // Different from current value

        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            aircraftService.updateAircraft(1L, aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("configuration is locked"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void updateAircraft_ThrowsExceptionForBlankAircraftCode() {
        aircraftRequest.setAircraftCode("");
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            aircraftService.updateAircraft(1L, aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("cannot be blank"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void updateAircraft_NotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.updateAircraft(999L, aircraftRequest);
        });

        assertTrue(exception.getMessage().contains("Aircraft not found with ID: 999"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void updateAircraftStatus_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.updateAircraftStatus(1L, Aircraft.Status.MAINTENANCE);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(aircraft);
        verify(aircraftMapper, times(1)).toResponse(aircraft);
    }

    @Test
    void updateAircraftStatus_NotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.updateAircraftStatus(999L, Aircraft.Status.MAINTENANCE);
        });

        assertTrue(exception.getMessage().contains("Aircraft not found with ID: 999"));
        verify(aircraftRepository, never()).save(any());
    }

    @Test
    void deleteAircraft_Success() {
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(flightRepository.findByAircraft_AircraftId(1L)).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> {
            aircraftService.deleteAircraft(1L);
        });

        verify(aircraftRepository, times(1)).delete(aircraft);
    }

    @Test
    void deleteAircraft_ThrowsExceptionWhenFlightsAssigned() {
        Flight flight = new Flight();
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(flightRepository.findByAircraft_AircraftId(1L)).thenReturn(Arrays.asList(flight));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            aircraftService.deleteAircraft(1L);
        });

        assertTrue(exception.getMessage().contains("Cannot delete aircraft"));
        verify(aircraftRepository, never()).delete(any());
    }

    @Test
    void deleteAircraft_NotFound() {
        when(aircraftRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.deleteAircraft(999L);
        });

        assertEquals("Aircraft not found", exception.getMessage());
        verify(aircraftRepository, never()).delete(any());
    }

    @Test
    void getDistinctModels_Success() {
        List<String> models = Arrays.asList("Boeing 737-800", "Airbus A320");
        when(aircraftRepository.findDistinctModels()).thenReturn(models);

        List<String> result = aircraftService.getDistinctModels();

        assertEquals(2, result.size());
        assertEquals("Boeing 737-800", result.get(0));
        verify(aircraftRepository, times(1)).findDistinctModels();
    }

    @Test
    void getDistinctManufacturers_Success() {
        List<String> manufacturers = Arrays.asList("Boeing", "Airbus");
        when(aircraftRepository.findDistinctManufacturers()).thenReturn(manufacturers);

        List<String> result = aircraftService.getDistinctManufacturers();

        assertEquals(2, result.size());
        assertEquals("Boeing", result.get(0));
        verify(aircraftRepository, times(1)).findDistinctManufacturers();
    }

    @Test
    void getAircraftByCode_Success() {
        when(aircraftRepository.findByAircraftCode("B737-001")).thenReturn(Optional.of(aircraft));
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.getAircraftByCode("B737-001");

        assertNotNull(result);
        assertEquals("B737-001", result.getAircraftCode());
        verify(aircraftRepository, times(1)).findByAircraftCode("B737-001");
    }

    @Test
    void getAircraftByCode_NotFound() {
        when(aircraftRepository.findByAircraftCode("UNKNOWN")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            aircraftService.getAircraftByCode("UNKNOWN");
        });

        assertTrue(exception.getMessage().contains("Aircraft not found with code: UNKNOWN"));
        verify(aircraftRepository, times(1)).findByAircraftCode("UNKNOWN");
    }

    @Test
    void getAvailableAircraftForConfiguration_EmptyList() {
        when(aircraftRepository.findBySeatConfigurationLocked(false)).thenReturn(Collections.emptyList());

        List<AircraftResponse> result = aircraftService.getAvailableAircraftForConfiguration();

        assertTrue(result.isEmpty());
        verify(aircraftRepository, times(1)).findBySeatConfigurationLocked(false);
    }

    @Test
    void getAvailableAircraftForFlights_EmptyList() {
        when(aircraftRepository.findBySeatConfigurationLockedAndStatus(true, Aircraft.Status.ACTIVE))
                .thenReturn(Collections.emptyList());

        List<AircraftResponse> result = aircraftService.getAvailableAircraftForFlights();

        assertTrue(result.isEmpty());
        verify(aircraftRepository, times(1))
                .findBySeatConfigurationLockedAndStatus(true, Aircraft.Status.ACTIVE);
    }

    @Test
    void getAllActiveAircraft_EmptyList() {
        when(aircraftRepository.findByStatus(Aircraft.Status.ACTIVE)).thenReturn(Collections.emptyList());

        List<AircraftResponse> result = aircraftService.getAllActiveAircraft();

        assertTrue(result.isEmpty());
        verify(aircraftRepository, times(1)).findByStatus(Aircraft.Status.ACTIVE);
    }

    @Test
    void createAircraft_WithValidSeatConfigurationExplicitlySet() {
        // Test when seat configuration is explicitly provided and valid
        when(aircraftMapper.toEntity(aircraftRequest)).thenReturn(aircraft);
        when(aircraftRepository.existsByAircraftNumber(anyString())).thenReturn(false);
        when(aircraftRepository.existsByAircraftCode(anyString())).thenReturn(false);
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.createAircraft(aircraftRequest);

        assertNotNull(result);
        assertEquals(180, result.getCapacity());
        assertEquals(126, result.getEconomySeats());
        assertEquals(36, result.getBusinessSeats());
        assertEquals(18, result.getFirstClassSeats());
        verify(aircraftRepository, times(1)).save(aircraft);
    }

    @Test
    void updateAircraft_AllowsSameAircraftCodeAndNumber() {
        // Test updating aircraft with same code/number (should not throw exception)
        when(aircraftRepository.findById(1L)).thenReturn(Optional.of(aircraft));
        when(aircraftRepository.save(aircraft)).thenReturn(aircraft);
        when(aircraftMapper.toResponse(aircraft)).thenReturn(aircraftResponse);

        AircraftResponse result = aircraftService.updateAircraft(1L, aircraftRequest);

        assertNotNull(result);
        verify(aircraftRepository, times(1)).save(aircraft);
        verify(aircraftMapper, times(1)).updateEntityFromRequest(aircraft, aircraftRequest);
    }
}
