package com.airtravel.flight_service.mapper;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.entity.Crew;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CrewMapperTest {

    @InjectMocks
    private CrewMapper crewMapper;

    private CrewRequest crewRequest;
    private Crew crew;

    @BeforeEach
    void setUp() {
        // Setup test data
        crewRequest = new CrewRequest();
        crewRequest.setCrewCode("CREW001");
        crewRequest.setName("John Doe");
        crewRequest.setPosition("PILOT");
        crewRequest.setStatus("AVAILABLE");

        crew = new Crew();
        crew.setCrewId(1L);
        crew.setCrewCode("CREW001");
        crew.setName("John Doe");
        crew.setPosition(Crew.Position.PILOT);
        crew.setStatus(Crew.Status.AVAILABLE);
        crew.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testToEntity_ValidRequest_ShouldMapCorrectly() {
        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals("CREW001", result.getCrewCode());
        assertEquals("John Doe", result.getName());
        assertEquals(Crew.Position.PILOT, result.getPosition());
        assertEquals(Crew.Status.AVAILABLE, result.getStatus());
    }

    @Test
    void testToEntity_NullRequest_ShouldReturnNull() {
        // When
        Crew result = crewMapper.toEntity(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToEntity_InvalidPosition_ShouldDefaultToFlightAttendant() {
        // Given
        crewRequest.setPosition("INVALID_POSITION");

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Position.FLIGHT_ATTENDANT, result.getPosition());
    }

    @Test
    void testToEntity_InvalidStatus_ShouldDefaultToAvailable() {
        // Given
        crewRequest.setStatus("INVALID_STATUS");

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Status.AVAILABLE, result.getStatus());
    }

    @Test
    void testToEntity_NullPosition_ShouldNotSetPosition() {
        // Given
        crewRequest.setPosition(null);

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertNull(result.getPosition());
    }

    @Test
    void testToEntity_NullStatus_ShouldNotSetStatus() {
        // Given
        crewRequest.setStatus(null);

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Status.AVAILABLE, result.getStatus()); // Mapper sets AVAILABLE by default for null
    }

    @Test
    void testToEntity_CaseInsensitivePosition_ShouldMapCorrectly() {
        // Given
        crewRequest.setPosition("pilot"); // lowercase

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Position.PILOT, result.getPosition());
    }

    @Test
    void testToEntity_CaseInsensitiveStatus_ShouldMapCorrectly() {
        // Given
        crewRequest.setStatus("available"); // lowercase

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Status.AVAILABLE, result.getStatus());
    }

    @Test
    void testToEntity_FlightAttendantPosition_ShouldMapCorrectly() {
        // Given
        crewRequest.setPosition("FLIGHT_ATTENDANT");

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Position.FLIGHT_ATTENDANT, result.getPosition());
    }

    @Test
    void testToEntity_OnDutyStatus_ShouldMapCorrectly() {
        // Given
        crewRequest.setStatus("ASSIGNED");

        // When
        Crew result = crewMapper.toEntity(crewRequest);

        // Then
        assertNotNull(result);
        assertEquals(Crew.Status.ASSIGNED, result.getStatus());
    }

    @Test
    void testToResponse_ValidEntity_ShouldMapCorrectly() {
        // When
        CrewResponse result = crewMapper.toResponse(crew);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getCrewId());
        assertEquals("CREW001", result.getCrewCode());
        assertEquals("John Doe", result.getName());
        assertEquals("PILOT", result.getPosition());
        assertEquals("AVAILABLE", result.getStatus());
        assertNotNull(result.getCreatedAt());
    }

    @Test
    void testToResponse_NullEntity_ShouldReturnNull() {
        // When
        CrewResponse result = crewMapper.toResponse(null);

        // Then
        assertNull(result);
    }

    @Test
    void testToResponse_NullPosition_ShouldReturnNullPosition() {
        // Given
        crew.setPosition(null);

        // When
        CrewResponse result = crewMapper.toResponse(crew);

        // Then
        assertNotNull(result);
        assertNull(result.getPosition());
    }

    @Test
    void testToResponse_NullStatus_ShouldReturnNullStatus() {
        // Given
        crew.setStatus(null);

        // When
        CrewResponse result = crewMapper.toResponse(crew);

        // Then
        assertNotNull(result);
        assertNull(result.getStatus());
    }

    @Test
    void testUpdateEntityFromRequest_ValidInputs_ShouldUpdateEntity() {
        // Given
        Crew existingCrew = new Crew();
        existingCrew.setCrewCode("OLD_CODE");
        existingCrew.setName("Old Name");
        existingCrew.setPosition(Crew.Position.FLIGHT_ATTENDANT);
        existingCrew.setStatus(Crew.Status.ASSIGNED);

        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setCrewCode("NEW_CODE");
        updateRequest.setName("New Name");
        updateRequest.setPosition("PILOT");
        updateRequest.setStatus("AVAILABLE");

        // When
        crewMapper.updateEntityFromRequest(existingCrew, updateRequest);

        // Then
        assertEquals("NEW_CODE", existingCrew.getCrewCode());
        assertEquals("New Name", existingCrew.getName());
        assertEquals(Crew.Position.PILOT, existingCrew.getPosition());
        assertEquals(Crew.Status.AVAILABLE, existingCrew.getStatus());
    }

    @Test
    void testUpdateEntityFromRequest_NullEntity_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> crewMapper.updateEntityFromRequest(null, crewRequest));
    }

    @Test
    void testUpdateEntityFromRequest_NullRequest_ShouldNotThrowException() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> crewMapper.updateEntityFromRequest(crew, null));
    }

    @Test
    void testUpdateEntityFromRequest_NullFields_ShouldNotUpdateNullFields() {
        // Given
        Crew existingCrew = new Crew();
        existingCrew.setCrewCode("ORIGINAL");
        existingCrew.setName("Original Name");
        existingCrew.setPosition(Crew.Position.PILOT);

        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setCrewCode("UPDATED");
        // name and position are null - should not be updated

        // When
        crewMapper.updateEntityFromRequest(existingCrew, updateRequest);

        // Then
        assertEquals("UPDATED", existingCrew.getCrewCode());
        assertEquals("Original Name", existingCrew.getName()); // Should remain unchanged
        assertEquals(Crew.Position.PILOT, existingCrew.getPosition()); // Should remain unchanged
    }

    @Test
    void testUpdateEntityFromRequest_InvalidPosition_ShouldKeepExistingPosition() {
        // Given
        Crew existingCrew = new Crew();
        existingCrew.setPosition(Crew.Position.PILOT);

        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setPosition("INVALID_POSITION");

        // When
        crewMapper.updateEntityFromRequest(existingCrew, updateRequest);

        // Then
        assertEquals(Crew.Position.PILOT, existingCrew.getPosition()); // Should remain unchanged
    }

    @Test
    void testUpdateEntityFromRequest_InvalidStatus_ShouldKeepExistingStatus() {
        // Given
        Crew existingCrew = new Crew();
        existingCrew.setStatus(Crew.Status.AVAILABLE);

        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setStatus("INVALID_STATUS");

        // When
        crewMapper.updateEntityFromRequest(existingCrew, updateRequest);

        // Then
        assertEquals(Crew.Status.AVAILABLE, existingCrew.getStatus()); // Should remain unchanged
    }

    @Test
    void testUpdateEntityFromRequest_PartialUpdate_ShouldOnlyUpdateProvidedFields() {
        // Given
        Crew existingCrew = new Crew();
        existingCrew.setCrewCode("OLD");
        existingCrew.setName("Old Name");
        existingCrew.setPosition(Crew.Position.FLIGHT_ATTENDANT);
        existingCrew.setStatus(Crew.Status.ASSIGNED);

        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setName("New Name");
        updateRequest.setStatus("AVAILABLE");
        // Only updating some fields

        // When
        crewMapper.updateEntityFromRequest(existingCrew, updateRequest);

        // Then
        assertEquals("OLD", existingCrew.getCrewCode()); // Unchanged
        assertEquals("New Name", existingCrew.getName()); // Updated
        assertEquals(Crew.Position.FLIGHT_ATTENDANT, existingCrew.getPosition()); // Unchanged
        assertEquals(Crew.Status.AVAILABLE, existingCrew.getStatus()); // Updated
    }
}
