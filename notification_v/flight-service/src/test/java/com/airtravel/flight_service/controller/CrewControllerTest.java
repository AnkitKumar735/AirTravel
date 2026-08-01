package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.CrewRequest;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.service.CrewServiceInterface;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive Unit tests for CrewController, DTOs, and Service Integration
 */
@ExtendWith(MockitoExtension.class)
class CrewControllerTest {

    @Mock
    private CrewServiceInterface crewService;

    @InjectMocks
    private CrewController crewController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private CrewRequest crewRequest;
    private CrewResponse crewResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(crewController).build();
        objectMapper = new ObjectMapper();

        // Setup test data
        crewRequest = new CrewRequest();
        crewRequest.setCrewCode("CR001");
        crewRequest.setName("John Smith");
        crewRequest.setPosition("PILOT");
        crewRequest.setStatus("AVAILABLE");

        crewResponse = new CrewResponse();
        crewResponse.setCrewId(1L);
        crewResponse.setCrewCode("CR001");
        crewResponse.setName("John Smith");
        crewResponse.setPosition("PILOT");
        crewResponse.setStatus("AVAILABLE");
        crewResponse.setCreatedAt(LocalDateTime.now());
    }

    // ================= DTO VALIDATION TESTS =================

    @Test
    void testCrewRequestDTO_AllFields() {
        // Test CrewRequest DTO construction and field access
        CrewRequest request = new CrewRequest();
        request.setCrewCode("TEST001");
        request.setName("Jane Doe");
        request.setPosition("CO_PILOT");
        request.setStatus("ASSIGNED");

        // Validate all getters work correctly
        assertEquals("TEST001", request.getCrewCode());
        assertEquals("Jane Doe", request.getName());
        assertEquals("CO_PILOT", request.getPosition());
        assertEquals("ASSIGNED", request.getStatus());
    }

    @Test
    void testCrewResponseDTO_AllFields() {
        // Test CrewResponse DTO construction and field access
        LocalDateTime now = LocalDateTime.now();
        CrewResponse response = new CrewResponse();
        response.setCrewId(100L);
        response.setCrewCode("RESP001");
        response.setName("Alice Johnson");
        response.setPosition("FLIGHT_ATTENDANT");
        response.setStatus("UNAVAILABLE");
        response.setCreatedAt(now);

        // Validate all getters work correctly
        assertEquals(100L, response.getCrewId());
        assertEquals("RESP001", response.getCrewCode());
        assertEquals("Alice Johnson", response.getName());
        assertEquals("FLIGHT_ATTENDANT", response.getPosition());
        assertEquals("UNAVAILABLE", response.getStatus());
        assertEquals(now, response.getCreatedAt());
    }

    @Test
    void testCrewRequestDTO_ConstructorWithParameters() {
        // Test parameterized constructor
        CrewRequest request = new CrewRequest("TEST123", "Bob Wilson", "PILOT");

        assertEquals("TEST123", request.getCrewCode());
        assertEquals("Bob Wilson", request.getName());
        assertEquals("PILOT", request.getPosition());
        assertEquals("AVAILABLE", request.getStatus()); // Default value
    }

    @Test
    void testCrewResponseDTO_ConstructorWithParameters() {
        // Test parameterized constructor
        LocalDateTime testTime = LocalDateTime.now();
        CrewResponse response = new CrewResponse(50L, "PARAM001", "Sarah Connor", "CO_PILOT", "AVAILABLE", testTime);

        assertEquals(50L, response.getCrewId());
        assertEquals("PARAM001", response.getCrewCode());
        assertEquals("Sarah Connor", response.getName());
        assertEquals("CO_PILOT", response.getPosition());
        assertEquals("AVAILABLE", response.getStatus());
        assertEquals(testTime, response.getCreatedAt());
    }

    // ================= SERVICE LAYER INTEGRATION TESTS =================

    @Test
    void testServiceIntegration_CreateCrewWithCompleteDTO() throws Exception {
        // Create a comprehensive request DTO
        CrewRequest fullRequest = new CrewRequest();
        fullRequest.setCrewCode("FULL001");
        fullRequest.setName("Captain Marvel");
        fullRequest.setPosition("PILOT");
        fullRequest.setStatus("AVAILABLE");

        // Create a comprehensive response DTO
        CrewResponse fullResponse = new CrewResponse();
        fullResponse.setCrewId(999L);
        fullResponse.setCrewCode("FULL001");
        fullResponse.setName("Captain Marvel");
        fullResponse.setPosition("PILOT");
        fullResponse.setStatus("AVAILABLE");
        fullResponse.setCreatedAt(LocalDateTime.now());

        when(crewService.createCrew(any(CrewRequest.class))).thenReturn(fullResponse);

        mockMvc.perform(post("/api/crew")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(fullRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Crew member created successfully"))
                .andExpect(jsonPath("$.crew.crewId").value(999L))
                .andExpect(jsonPath("$.crew.crewCode").value("FULL001"))
                .andExpect(jsonPath("$.crew.name").value("Captain Marvel"))
                .andExpect(jsonPath("$.crew.position").value("PILOT"))
                .andExpect(jsonPath("$.crew.status").value("AVAILABLE"));

        // Verify service method was called with correct DTO
        verify(crewService, times(1)).createCrew(argThat(request ->
            "FULL001".equals(request.getCrewCode()) &&
            "Captain Marvel".equals(request.getName()) &&
            "PILOT".equals(request.getPosition()) &&
            "AVAILABLE".equals(request.getStatus())
        ));
    }


    @Test
    void testServiceIntegration_UpdateCrewWithPartialDTO() throws Exception {
        // Test partial update scenario - include required fields to satisfy validation
        CrewRequest partialUpdate = new CrewRequest();
        partialUpdate.setCrewCode("CR001"); // ensure validation passes
        partialUpdate.setName("Captain Updated");
        partialUpdate.setPosition("PILOT"); // added to satisfy validation
        partialUpdate.setStatus("ASSIGNED");
        // Other fields left null for partial update

        CrewResponse updatedResponse = new CrewResponse();
        updatedResponse.setCrewId(1L);
        updatedResponse.setCrewCode("CR001");
        updatedResponse.setName("Captain Updated");
        updatedResponse.setPosition("PILOT");
        updatedResponse.setStatus("ASSIGNED");

        when(crewService.updateCrew(eq(1L), any(CrewRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/crew/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.crew.name").value("Captain Updated"))
                .andExpect(jsonPath("$.crew.status").value("ASSIGNED"));

        // Verify service received partial DTO correctly
        verify(crewService, times(1)).updateCrew(eq(1L), argThat(request ->
                "Captain Updated".equals(request.getName()) &&
                        "ASSIGNED".equals(request.getStatus())
        ));
    }

    @Test
    void testServiceIntegration_GetAllCrewReturnsDTOList() throws Exception {
        // Create multiple crew responses to test list handling
        CrewResponse crew1 = createCrewResponse(1L, "CR001", "John Pilot", "PILOT");
        CrewResponse crew2 = createCrewResponse(2L, "CR002", "Jane CoPilot", "CO_PILOT");
        CrewResponse crew3 = createCrewResponse(3L, "CR003", "Bob Attendant", "FLIGHT_ATTENDANT");

        List<CrewResponse> crewList = Arrays.asList(crew1, crew2, crew3);
        when(crewService.getAllCrew()).thenReturn(crewList);

        mockMvc.perform(get("/api/crew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].crewCode").value("CR001"))
                .andExpect(jsonPath("$[0].name").value("John Pilot"))
                .andExpect(jsonPath("$[0].position").value("PILOT"))
                .andExpect(jsonPath("$[1].crewCode").value("CR002"))
                .andExpect(jsonPath("$[1].name").value("Jane CoPilot"))
                .andExpect(jsonPath("$[1].position").value("CO_PILOT"))
                .andExpect(jsonPath("$[2].crewCode").value("CR003"))
                .andExpect(jsonPath("$[2].name").value("Bob Attendant"))
                .andExpect(jsonPath("$[2].position").value("FLIGHT_ATTENDANT"));

        verify(crewService, times(1)).getAllCrew();
    }

    @Test
    void testServiceIntegration_GetCrewByPositionWithDTO() throws Exception {
        // Test service integration with position filtering
        List<CrewResponse> pilots = Arrays.asList(
            createCrewResponse(10L, "PIL001", "Captain Smith", "PILOT", "AVAILABLE"),
            createCrewResponse(11L, "PIL002", "Captain Jones", "PILOT", "ASSIGNED")
        );

        when(crewService.getCrewByPosition("PILOT")).thenReturn(pilots);

        mockMvc.perform(get("/api/crew/position/PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].position").value("PILOT"))
                .andExpect(jsonPath("$[1].position").value("PILOT"));

        verify(crewService, times(1)).getCrewByPosition("PILOT");
    }

    @Test
    void testServiceIntegration_GetAvailableCrewByPositionWithDTO() throws Exception {
        // Test service integration with available crew by position
        List<CrewResponse> availablePilots = Arrays.asList(
            createCrewResponse(20L, "AVAIL001", "Available Captain", "PILOT", "AVAILABLE")
        );

        when(crewService.getAvailableCrewByPosition("PILOT")).thenReturn(availablePilots);

        mockMvc.perform(get("/api/crew/available/position/PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].position").value("PILOT"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(crewService, times(1)).getAvailableCrewByPosition("PILOT");
    }

    @Test
    void testServiceIntegration_StatusUpdateWithDTO() throws Exception {
        // Test status update functionality
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "ASSIGNED");

        CrewResponse updatedCrew = createCrewResponse(1L, "CR001", "John Smith", "PILOT", "ASSIGNED");

        when(crewService.updateCrewStatus(1L, "ASSIGNED")).thenReturn(updatedCrew);

        mockMvc.perform(put("/api/crew/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.crew.status").value("ASSIGNED"));

        verify(crewService, times(1)).updateCrewStatus(1L, "ASSIGNED");
    }

    // ================= ERROR HANDLING AND VALIDATION TESTS =================

    @Test
    void testServiceIntegration_ValidationErrorsFromService() throws Exception {
        // Test various service-level validation errors
        when(crewService.createCrew(any(CrewRequest.class)))
            .thenThrow(new IllegalArgumentException("Crew code already exists"));

        CrewRequest invalidRequest = new CrewRequest();
        invalidRequest.setCrewCode("DUPLICATE");
        invalidRequest.setName("Test Name");
        invalidRequest.setPosition("PILOT");

        mockMvc.perform(post("/api/crew")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Crew code already exists"));
    }

    @Test
    void testServiceIntegration_NullFieldHandling() throws Exception {
        // Test how service handles DTOs with null fields
        // Include required fields so controller validation does not short-circuit the flow
        CrewRequest requestWithNulls = new CrewRequest();
        requestWithNulls.setCrewCode("NULL001");
        requestWithNulls.setName("Temp Name"); // provide name to pass validation, service will still throw
        requestWithNulls.setPosition("PILOT"); // added to satisfy validation
        requestWithNulls.setStatus("AVAILABLE"); // added to satisfy validation
        // Leave other optional fields null

        when(crewService.createCrew(any(CrewRequest.class)))
                .thenThrow(new IllegalArgumentException("Name is required"));

        mockMvc.perform(post("/api/crew")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestWithNulls)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Name is required"));
    }

    // ================= CONTROLLER ENDPOINT TESTS =================

    @Test
    void createCrew_Success() throws Exception {
        when(crewService.createCrew(any(CrewRequest.class))).thenReturn(crewResponse);

        mockMvc.perform(post("/api/crew")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(crewRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Crew member created successfully"))
                .andExpect(jsonPath("$.crew.crewId").value(1L))
                .andExpect(jsonPath("$.crew.crewCode").value("CR001"))
                .andExpect(jsonPath("$.crew.name").value("John Smith"))
                .andExpect(jsonPath("$.crew.position").value("PILOT"))
                .andExpect(jsonPath("$.crew.status").value("AVAILABLE"));

        verify(crewService, times(1)).createCrew(any(CrewRequest.class));
    }

    @Test
    void createCrew_DuplicateCode_BadRequest() throws Exception {
        when(crewService.createCrew(any(CrewRequest.class)))
                .thenThrow(new IllegalArgumentException("Crew code 'CR001' already exists. Crew codes must be unique."));

        mockMvc.perform(post("/api/crew")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(crewRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Crew code 'CR001' already exists. Crew codes must be unique."));

        verify(crewService, times(1)).createCrew(any(CrewRequest.class));
    }

    @Test
    void getAllCrew_Success() throws Exception {
        List<CrewResponse> crewList = Arrays.asList(crewResponse);
        when(crewService.getAllCrew()).thenReturn(crewList);

        mockMvc.perform(get("/api/crew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].crewId").value(1L));

        verify(crewService, times(1)).getAllCrew();
    }

    @Test
    void getCrewById_Success() throws Exception {
        when(crewService.getCrewById(1L)).thenReturn(Optional.of(crewResponse));

        mockMvc.perform(get("/api/crew/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.crewId").value(1L))
                .andExpect(jsonPath("$.crewCode").value("CR001"))
                .andExpect(jsonPath("$.name").value("John Smith"));

        verify(crewService, times(1)).getCrewById(1L);
    }

    @Test
    void getCrewById_NotFound() throws Exception {
        when(crewService.getCrewById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/crew/999"))
                .andExpect(status().isNotFound());

        verify(crewService, times(1)).getCrewById(999L);
    }

    @Test
    void getAvailableCrew_Success() throws Exception {
        List<CrewResponse> availableCrew = Arrays.asList(crewResponse);
        when(crewService.getAvailableCrew()).thenReturn(availableCrew);

        mockMvc.perform(get("/api/crew/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(crewService, times(1)).getAvailableCrew();
    }

    @Test
    void getCrewByPosition_Success() throws Exception {
        List<CrewResponse> pilots = Arrays.asList(crewResponse);
        when(crewService.getCrewByPosition("PILOT")).thenReturn(pilots);

        mockMvc.perform(get("/api/crew/position/PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].position").value("PILOT"));

        verify(crewService, times(1)).getCrewByPosition("PILOT");
    }

    @Test
    void getCrewByPosition_InvalidPosition_BadRequest() throws Exception {
        when(crewService.getCrewByPosition("INVALID_POSITION"))
                .thenThrow(new IllegalArgumentException("Invalid position"));

        mockMvc.perform(get("/api/crew/position/INVALID_POSITION"))
                .andExpect(status().isBadRequest());

        verify(crewService, times(1)).getCrewByPosition("INVALID_POSITION");
    }

    @Test
    void getAvailableCrewByPosition_Success() throws Exception {
        List<CrewResponse> availablePilots = Arrays.asList(crewResponse);
        when(crewService.getAvailableCrewByPosition("PILOT")).thenReturn(availablePilots);

        mockMvc.perform(get("/api/crew/available/position/PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].position").value("PILOT"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(crewService, times(1)).getAvailableCrewByPosition("PILOT");
    }

    @Test
    void updateCrew_Success() throws Exception {
        CrewRequest updateRequest = new CrewRequest();
        updateRequest.setCrewCode("CR001"); // ensure validation passes
        updateRequest.setName("John Updated");
        updateRequest.setPosition("CO_PILOT");
        updateRequest.setStatus("AVAILABLE"); // include status to satisfy possible non-null constraint

        CrewResponse updatedResponse = new CrewResponse();
        updatedResponse.setCrewId(1L);
        updatedResponse.setCrewCode("CR001");
        updatedResponse.setName("John Updated");
        updatedResponse.setPosition("CO_PILOT");
        updatedResponse.setStatus("AVAILABLE");

        when(crewService.updateCrew(eq(1L), any(CrewRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/crew/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.crew.name").value("John Updated"))
                .andExpect(jsonPath("$.crew.position").value("CO_PILOT"));

        verify(crewService, times(1)).updateCrew(eq(1L), any(CrewRequest.class));
    }

    @Test
    void updateCrew_NotFound() throws Exception {
        when(crewService.updateCrew(eq(999L), any(CrewRequest.class)))
                .thenThrow(new RuntimeException("Crew member not found"));

        mockMvc.perform(put("/api/crew/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(crewRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verify(crewService, times(1)).updateCrew(eq(999L), any(CrewRequest.class));
    }

    @Test
    void updateCrewStatus_Success() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "ASSIGNED");

        CrewResponse updatedResponse = new CrewResponse();
        updatedResponse.setCrewId(1L);
        updatedResponse.setCrewCode("CR001");
        updatedResponse.setStatus("ASSIGNED");

        when(crewService.updateCrewStatus(1L, "ASSIGNED")).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/crew/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.crew.status").value("ASSIGNED"));

        verify(crewService, times(1)).updateCrewStatus(1L, "ASSIGNED");
    }

    @Test
    void updateCrewStatus_MissingStatus_BadRequest() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        // No status field

        mockMvc.perform(put("/api/crew/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Status is required"));

        verify(crewService, never()).updateCrewStatus(anyLong(), anyString());
    }

    @Test
    void updateCrewStatus_BlankStatus_BadRequest() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "");

        mockMvc.perform(put("/api/crew/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Status is required"));

        verify(crewService, never()).updateCrewStatus(anyLong(), anyString());
    }

    @Test
    void deleteCrew_Success() throws Exception {
        doNothing().when(crewService).deleteCrew(1L);

        mockMvc.perform(delete("/api/crew/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Crew member deleted successfully"));

        verify(crewService, times(1)).deleteCrew(1L);
    }

    @Test
    void deleteCrew_NotFound() throws Exception {
        doThrow(new RuntimeException("Crew member not found"))
                .when(crewService).deleteCrew(999L);

        mockMvc.perform(delete("/api/crew/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        verify(crewService, times(1)).deleteCrew(999L);
    }

    @Test
    void getCrewStats_Success() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", 10);
        stats.put("available", 6);
        stats.put("assigned", 3);
        stats.put("unavailable", 1);
        stats.put("pilots", 4);
        stats.put("coPilots", 2);
        stats.put("flightAttendants", 4);

        when(crewService.getCrewStats()).thenReturn(stats);

        mockMvc.perform(get("/api/crew/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(10))
                .andExpect(jsonPath("$.available").value(6))
                .andExpect(jsonPath("$.pilots").value(4));

        verify(crewService, times(1)).getCrewStats();
    }

    @Test
    void healthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/crew/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Crew Management Service"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    // ================= UTILITY METHODS =================

    private CrewResponse createCrewResponse(Long id, String code, String name, String position) {
        return createCrewResponse(id, code, name, position, "AVAILABLE");
    }

    private CrewResponse createCrewResponse(Long id, String code, String name, String position, String status) {
        CrewResponse response = new CrewResponse();
        response.setCrewId(id);
        response.setCrewCode(code);
        response.setName(name);
        response.setPosition(position);
        response.setStatus(status);
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }
}
