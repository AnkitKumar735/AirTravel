package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.entity.Aircraft;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AircraftMapperTest {

    @InjectMocks
    private AircraftMapper aircraftMapper;

    private AircraftRequest aircraftRequest;
    private Aircraft aircraft;

    @BeforeEach
    void setUp() {
        // Setup test data
        aircraftRequest = new AircraftRequest();
        aircraftRequest.setAircraftNumber("AC001");
        aircraftRequest.setAircraftCode("B737");
        aircraftRequest.setModel("Boeing 737-800");
        aircraftRequest.setManufacturer("Boeing");
        aircraftRequest.setCapacity(180);
        aircraftRequest.setEconomySeats(150);
        aircraftRequest.setBusinessSeats(20);
        aircraftRequest.setFirstClassSeats(10);
        aircraftRequest.setStatus("ACTIVE");

        aircraft = new Aircraft();
        aircraft.setAircraftId(1L);
        aircraft.setAircraftNumber("AC001");
        aircraft.setAircraftCode("B737");
        aircraft.setModel("Boeing 737-800");
        aircraft.setManufacturer("Boeing");
        aircraft.setCapacity(180);
        aircraft.setEconomySeats(150);
        aircraft.setBusinessSeats(20);
        aircraft.setFirstClassSeats(10);
        aircraft.setStatus(Aircraft.Status.ACTIVE);
        aircraft.setSeatConfigurationLocked(false);
        aircraft.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testToEntity_ValidRequest_ShouldMapCorrectly() {
        // When
        Aircraft result = aircraftMapper.toEntity(aircraftRequest);

        // Then
        assertNotNull(result);
        assertEquals("AC001", result.getAircraftNumber());
        assertEquals("B737", result.getAircraftCode());
        assertEquals("Boeing 737-800", result.getModel());
        assertEquals("Boeing", result.getManufacturer());
        assertEquals(180, result.getCapacity());
        assertEquals(150, result.getEconomySeats());
        assertEquals(20, result.getBusinessSeats());
        assertEquals(10, result.getFirstClassSeats());
        assertEquals(Aircraft.Status.ACTIVE, result.getStatus());
    }

    @Test
    void testToEntity_NullRequest_ShouldReturnNull() {
        // When
        Aircraft result = aircraftMapper.toEntity(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToEntity_InvalidStatus_ShouldDefaultToActive() {
        // Given
        aircraftRequest.setStatus("INVALID_STATUS");

        // When
        Aircraft result = aircraftMapper.toEntity(aircraftRequest);

        // Then
        assertNotNull(result);
        assertEquals(Aircraft.Status.ACTIVE, result.getStatus());
    }

    @Test
    void testToEntity_NullStatus_ShouldNotSetStatus() {
        // Given
        aircraftRequest.setStatus(null);

        // When
        Aircraft result = aircraftMapper.toEntity(aircraftRequest);

        // Then
        assertNotNull(result);
        assertEquals(Aircraft.Status.INACTIVE, result.getStatus()); // Mapper sets INACTIVE by default for null
    }

    @Test
    void testToResponse_ValidEntity_ShouldMapCorrectly() {
        // When
        AircraftResponse result = aircraftMapper.toResponse(aircraft);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getAircraftId());
        assertEquals("AC001", result.getAircraftNumber());
        assertEquals("B737", result.getAircraftCode());
        assertEquals("Boeing 737-800", result.getModel());
        assertEquals("Boeing", result.getManufacturer());
        assertEquals(180, result.getCapacity());
        assertEquals(150, result.getEconomySeats());
        assertEquals(20, result.getBusinessSeats());
        assertEquals(10, result.getFirstClassSeats());
        assertEquals("ACTIVE", result.getStatus());
        assertEquals(false, result.getSeatConfigurationLocked());
        assertNotNull(result.getCreatedAt());
    }

    @Test
    void testToResponse_NullEntity_ShouldReturnNull() {
        // When
        AircraftResponse result = aircraftMapper.toResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponse_NullStatus_ShouldReturnNullStatus() {
        // Given
        aircraft.setStatus(null);

        // When
        AircraftResponse result = aircraftMapper.toResponse(aircraft);

        // Then
        assertNotNull(result);
        assertNull(result.getStatus());
    }

    @Test
    void testUpdateEntityFromRequest_ValidInputs_ShouldUpdateEntity() {
        // Given
        Aircraft existingAircraft = new Aircraft();
        existingAircraft.setAircraftNumber("OLD_NUMBER");
        existingAircraft.setStatus(Aircraft.Status.MAINTENANCE);

        AircraftRequest updateRequest = new AircraftRequest();
        updateRequest.setAircraftNumber("NEW_NUMBER");
        updateRequest.setModel("New Model");
        updateRequest.setCapacity(200);
        updateRequest.setStatus("ACTIVE");

        // When
        aircraftMapper.updateEntityFromRequest(existingAircraft, updateRequest);

        // Then
        assertEquals("NEW_NUMBER", existingAircraft.getAircraftNumber());
        assertEquals("New Model", existingAircraft.getModel());
        assertEquals(200, existingAircraft.getCapacity());
        assertEquals(Aircraft.Status.ACTIVE, existingAircraft.getStatus());
    }

    @Test
    void testUpdateEntityFromRequest_NullEntity_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> aircraftMapper.updateEntityFromRequest(null, aircraftRequest));
    }

    @Test
    void testUpdateEntityFromRequest_NullRequest_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> aircraftMapper.updateEntityFromRequest(aircraft, null));
    }

    @Test
    void testUpdateEntityFromRequest_NullFields_ShouldNotUpdateNullFields() {
        // Given
        Aircraft existingAircraft = new Aircraft();
        existingAircraft.setAircraftNumber("ORIGINAL");
        existingAircraft.setModel("Original Model");

        AircraftRequest updateRequest = new AircraftRequest();
        updateRequest.setAircraftNumber("UPDATED");
        // model is null - should not be updated

        // When
        aircraftMapper.updateEntityFromRequest(existingAircraft, updateRequest);

        // Then
        assertEquals("UPDATED", existingAircraft.getAircraftNumber());
        assertEquals("Original Model", existingAircraft.getModel()); // Should remain unchanged
    }

    @Test
    void testUpdateEntityFromRequest_InvalidStatus_ShouldKeepExistingStatus() {
        // Given
        Aircraft existingAircraft = new Aircraft();
        existingAircraft.setStatus(Aircraft.Status.ACTIVE);

        AircraftRequest updateRequest = new AircraftRequest();
        updateRequest.setStatus("INVALID_STATUS");

        // When
        aircraftMapper.updateEntityFromRequest(existingAircraft, updateRequest);

        // Then
        assertEquals(Aircraft.Status.ACTIVE, existingAircraft.getStatus()); // Should remain unchanged
    }

    @Test
    void testToEntity_CaseInsensitiveStatus_ShouldMapCorrectly() {
        // Given
        aircraftRequest.setStatus("active"); // lowercase

        // When
        Aircraft result = aircraftMapper.toEntity(aircraftRequest);

        // Then
        assertNotNull(result);
        assertEquals(Aircraft.Status.ACTIVE, result.getStatus());
    }

    @Test
    void testToEntity_MaintenanceStatus_ShouldMapCorrectly() {
        // Given
        aircraftRequest.setStatus("MAINTENANCE");

        // When
        Aircraft result = aircraftMapper.toEntity(aircraftRequest);

        // Then
        assertNotNull(result);
        assertEquals(Aircraft.Status.MAINTENANCE, result.getStatus());
    }
}
