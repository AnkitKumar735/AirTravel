package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.AircraftRequest;
import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.service.AircraftService;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive Unit tests for AircraftController, DTOs, and Service Integration
 */
@ExtendWith(MockitoExtension.class)
class AircraftControllerTest {

    @Mock
    private AircraftService aircraftService;

    @InjectMocks
    private AircraftController aircraftController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private AircraftRequest aircraftRequest;
    private AircraftResponse aircraftResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(aircraftController).build();
        objectMapper = new ObjectMapper();

        // Setup test data
        aircraftRequest = new AircraftRequest();
        aircraftRequest.setAircraftCode("AC001");
        aircraftRequest.setModel("Boeing 737");
        aircraftRequest.setManufacturer("Boeing");
        aircraftRequest.setCapacity(180);
        aircraftRequest.setStatus("ACTIVE");

        aircraftResponse = new AircraftResponse();
        aircraftResponse.setAircraftId(1L);
        aircraftResponse.setAircraftCode("AC001");
        aircraftResponse.setModel("Boeing 737");
        aircraftResponse.setManufacturer("Boeing");
        aircraftResponse.setCapacity(180);
        aircraftResponse.setStatus("ACTIVE");
        aircraftResponse.setCreatedAt(LocalDateTime.now());
        aircraftResponse.setEconomySeats(126);
        aircraftResponse.setBusinessSeats(36);
        aircraftResponse.setFirstClassSeats(18);
        aircraftResponse.setSeatConfigurationLocked(false);
    }

    // ================= DTO VALIDATION TESTS =================

    @Test
    void testAircraftRequestDTO_AllFields() {
        // Test AircraftRequest DTO construction and field access
        AircraftRequest request = new AircraftRequest();
        request.setAircraftNumber("AC12345");
        request.setAircraftCode("TEST001");
        request.setModel("Airbus A320");
        request.setManufacturer("Airbus");
        request.setCapacity(150);
        request.setStatus("ACTIVE");
        request.setEconomySeats(105);
        request.setBusinessSeats(30);
        request.setFirstClassSeats(15);

        // Validate all getters work correctly
        assertEquals("AC12345", request.getAircraftNumber());
        assertEquals("TEST001", request.getAircraftCode());
        assertEquals("Airbus A320", request.getModel());
        assertEquals("Airbus", request.getManufacturer());
        assertEquals(150, request.getCapacity());
        assertEquals("ACTIVE", request.getStatus());
        assertEquals(105, request.getEconomySeats());
        assertEquals(30, request.getBusinessSeats());
        assertEquals(15, request.getFirstClassSeats());
    }

    @Test
    void testAircraftResponseDTO_AllFields() {
        // Test AircraftResponse DTO construction and field access
        LocalDateTime now = LocalDateTime.now();
        AircraftResponse response = new AircraftResponse();
        response.setAircraftId(100L);
        response.setAircraftNumber("AC67890");
        response.setAircraftCode("RESP001");
        response.setModel("Boeing 777");
        response.setManufacturer("Boeing");
        response.setCapacity(300);
        response.setStatus("MAINTENANCE");
        response.setCreatedAt(now);
        response.setEconomySeats(210);
        response.setBusinessSeats(60);
        response.setFirstClassSeats(30);
        response.setSeatConfigurationLocked(true);

        // Validate all getters work correctly
        assertEquals(100L, response.getAircraftId());
        assertEquals("AC67890", response.getAircraftNumber());
        assertEquals("RESP001", response.getAircraftCode());
        assertEquals("Boeing 777", response.getModel());
        assertEquals("Boeing", response.getManufacturer());
        assertEquals(300, response.getCapacity());
        assertEquals("MAINTENANCE", response.getStatus());
        assertEquals(now, response.getCreatedAt());
        assertEquals(210, response.getEconomySeats());
        assertEquals(60, response.getBusinessSeats());
        assertEquals(30, response.getFirstClassSeats());
        assertTrue(response.getSeatConfigurationLocked());
    }

    @Test
    void testAircraftRequestDTO_ConstructorWithParameters() {
        // Test parameterized constructor
        AircraftRequest request = new AircraftRequest("TEST123", "Boeing 787", "Boeing", 250);

        assertEquals("TEST123", request.getAircraftCode());
        assertEquals("Boeing 787", request.getModel());
        assertEquals("Boeing", request.getManufacturer());
        assertEquals(250, request.getCapacity());
        assertEquals("ACTIVE", request.getStatus()); // Default value
    }

    @Test
    void testAircraftResponseDTO_ConstructorWithParameters() {
        // Test parameterized constructor
        LocalDateTime testTime = LocalDateTime.now();
        AircraftResponse response = new AircraftResponse(50L, "PARAM001", "Embraer E190", "Embraer", 100, "ACTIVE", testTime);

        assertEquals(50L, response.getAircraftId());
        assertEquals("PARAM001", response.getAircraftCode());
        assertEquals("Embraer E190", response.getModel());
        assertEquals("Embraer", response.getManufacturer());
        assertEquals(100, response.getCapacity());
        assertEquals("ACTIVE", response.getStatus());
        assertEquals(testTime, response.getCreatedAt());
    }

    // ================= SERVICE LAYER INTEGRATION TESTS =================

    @Test
    void testServiceIntegration_CreateAircraftWithCompleteDTO() throws Exception {
        // Create a comprehensive request DTO
        AircraftRequest fullRequest = new AircraftRequest();
        fullRequest.setAircraftNumber("SVC001");
        fullRequest.setAircraftCode("FULL001");
        fullRequest.setModel("Boeing 737-MAX");
        fullRequest.setManufacturer("Boeing");
        fullRequest.setCapacity(180);
        fullRequest.setStatus("ACTIVE");
        fullRequest.setEconomySeats(126);
        fullRequest.setBusinessSeats(36);
        fullRequest.setFirstClassSeats(18);

        // Create a comprehensive response DTO
        AircraftResponse fullResponse = new AircraftResponse();
        fullResponse.setAircraftId(999L);
        fullResponse.setAircraftNumber("SVC001");
        fullResponse.setAircraftCode("FULL001");
        fullResponse.setModel("Boeing 737-MAX");
        fullResponse.setManufacturer("Boeing");
        fullResponse.setCapacity(180);
        fullResponse.setStatus("ACTIVE");
        fullResponse.setCreatedAt(LocalDateTime.now());
        fullResponse.setEconomySeats(126);
        fullResponse.setBusinessSeats(36);
        fullResponse.setFirstClassSeats(18);
        fullResponse.setSeatConfigurationLocked(false);

        when(aircraftService.createAircraft(any(AircraftRequest.class))).thenReturn(fullResponse);

        mockMvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(fullRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(999L))
                .andExpect(jsonPath("$.aircraftNumber").value("SVC001"))
                .andExpect(jsonPath("$.aircraftCode").value("FULL001"))
                .andExpect(jsonPath("$.model").value("Boeing 737-MAX"))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.capacity").value(180))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.economySeats").value(126))
                .andExpect(jsonPath("$.businessSeats").value(36))
                .andExpect(jsonPath("$.firstClassSeats").value(18))
                .andExpect(jsonPath("$.seatConfigurationLocked").value(false));

        // Verify service method was called with correct DTO
        verify(aircraftService, times(1)).createAircraft(argThat(request ->
            "FULL001".equals(request.getAircraftCode()) &&
            "Boeing 737-MAX".equals(request.getModel()) &&
            "Boeing".equals(request.getManufacturer()) &&
            request.getCapacity().equals(180) &&
            "ACTIVE".equals(request.getStatus()) &&
            request.getEconomySeats().equals(126) &&
            request.getBusinessSeats().equals(36) &&
            request.getFirstClassSeats().equals(18)
        ));
    }

    @Test
    void testServiceIntegration_UpdateAircraftWithPartialDTO() throws Exception {
        // Test partial update scenario
        AircraftRequest partialUpdate = new AircraftRequest();
        partialUpdate.setModel("Boeing 737-800 Updated");
        partialUpdate.setCapacity(185);
        // Other fields left null for partial update

        AircraftResponse updatedResponse = new AircraftResponse();
        updatedResponse.setAircraftId(1L);
        updatedResponse.setAircraftCode("AC001");
        updatedResponse.setModel("Boeing 737-800 Updated");
        updatedResponse.setManufacturer("Boeing");
        updatedResponse.setCapacity(185);
        updatedResponse.setStatus("ACTIVE");

        when(aircraftService.updateAircraft(eq(1L), any(AircraftRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/aircraft/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(partialUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Boeing 737-800 Updated"))
                .andExpect(jsonPath("$.capacity").value(185));

        // Verify service received partial DTO correctly
        verify(aircraftService, times(1)).updateAircraft(eq(1L), argThat(request ->
            "Boeing 737-800 Updated".equals(request.getModel()) &&
            request.getCapacity().equals(185)
        ));
    }

    @Test
    void testServiceIntegration_GetAllAircraftReturnsDTOList() throws Exception {
        // Create multiple aircraft responses to test list handling
        AircraftResponse aircraft1 = createAircraftResponse(1L, "AC001", "Boeing 737", "Boeing");
        AircraftResponse aircraft2 = createAircraftResponse(2L, "AC002", "Airbus A320", "Airbus");
        AircraftResponse aircraft3 = createAircraftResponse(3L, "AC003", "Embraer E190", "Embraer");

        List<AircraftResponse> aircraftList = Arrays.asList(aircraft1, aircraft2, aircraft3);
        when(aircraftService.getAllAircraft()).thenReturn(aircraftList);

        mockMvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].aircraftCode").value("AC001"))
                .andExpect(jsonPath("$[0].model").value("Boeing 737"))
                .andExpect(jsonPath("$[0].manufacturer").value("Boeing"))
                .andExpect(jsonPath("$[1].aircraftCode").value("AC002"))
                .andExpect(jsonPath("$[1].model").value("Airbus A320"))
                .andExpect(jsonPath("$[1].manufacturer").value("Airbus"))
                .andExpect(jsonPath("$[2].aircraftCode").value("AC003"))
                .andExpect(jsonPath("$[2].model").value("Embraer E190"))
                .andExpect(jsonPath("$[2].manufacturer").value("Embraer"));

        verify(aircraftService, times(1)).getAllAircraft();
    }

    @Test
    void testServiceIntegration_StatusFilterWithDTO() throws Exception {
        // Test service integration with status filtering
        List<AircraftResponse> maintenanceAircraft = Arrays.asList(
            createAircraftResponse(10L, "MAINT001", "Boeing 777", "Boeing", "MAINTENANCE"),
            createAircraftResponse(11L, "MAINT002", "Airbus A330", "Airbus", "MAINTENANCE")
        );

        when(aircraftService.getAircraftByStatusString("MAINTENANCE")).thenReturn(maintenanceAircraft);

        mockMvc.perform(get("/api/aircraft")
                .param("status", "MAINTENANCE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].status").value("MAINTENANCE"))
                .andExpect(jsonPath("$[1].status").value("MAINTENANCE"));

        verify(aircraftService, times(1)).getAircraftByStatusString("MAINTENANCE");
        verify(aircraftService, never()).getAllAircraft();
    }

    @Test
    void testServiceIntegration_SeatConfigurationCompleteFlow() throws Exception {
        // Test complete seat configuration flow with DTOs
        Map<String, Integer> seatConfig = new HashMap<>();
        seatConfig.put("economySeats", 150);
        seatConfig.put("businessSeats", 40);
        seatConfig.put("firstClassSeats", 20);

        AircraftResponse configuredAircraft = createAircraftResponse(5L, "CONFIG001", "Boeing 787", "Boeing");
        configuredAircraft.setEconomySeats(150);
        configuredAircraft.setBusinessSeats(40);
        configuredAircraft.setFirstClassSeats(20);
        configuredAircraft.setSeatConfigurationLocked(false);

        when(aircraftService.configureSeatLayout(eq(5L), eq(150), eq(40), eq(20)))
            .thenReturn(configuredAircraft);

        mockMvc.perform(post("/api/aircraft/5/configure-seats")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(seatConfig)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(5L))
                .andExpect(jsonPath("$.economySeats").value(150))
                .andExpect(jsonPath("$.businessSeats").value(40))
                .andExpect(jsonPath("$.firstClassSeats").value(20))
                .andExpect(jsonPath("$.seatConfigurationLocked").value(false));

        verify(aircraftService, times(1)).configureSeatLayout(5L, 150, 40, 20);
    }

    // ================= ERROR HANDLING AND VALIDATION TESTS =================

    @Test
    void testServiceIntegration_ValidationErrorsFromService() throws Exception {
        // Test various service-level validation errors
        when(aircraftService.createAircraft(any(AircraftRequest.class)))
            .thenThrow(new IllegalArgumentException("Aircraft capacity must be positive"));

        AircraftRequest invalidRequest = new AircraftRequest();
        invalidRequest.setAircraftCode("INVALID");
        invalidRequest.setCapacity(-100); // Invalid capacity

        mockMvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Aircraft capacity must be positive"));
    }

    @Test
    void testServiceIntegration_NullFieldHandling() throws Exception {
        // Test how service handles DTOs with null fields
        AircraftRequest requestWithNulls = new AircraftRequest();
        requestWithNulls.setAircraftCode("NULL001");
        // Leave other fields null

        when(aircraftService.createAircraft(any(AircraftRequest.class)))
            .thenThrow(new IllegalArgumentException("Model is required"));

        mockMvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestWithNulls)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Model is required"));
    }

    // ================= UTILITY METHODS =================

    private AircraftResponse createAircraftResponse(Long id, String code, String model, String manufacturer) {
        return createAircraftResponse(id, code, model, manufacturer, "ACTIVE");
    }

    private AircraftResponse createAircraftResponse(Long id, String code, String model, String manufacturer, String status) {
        AircraftResponse response = new AircraftResponse();
        response.setAircraftId(id);
        response.setAircraftCode(code);
        response.setModel(model);
        response.setManufacturer(manufacturer);
        response.setCapacity(180);
        response.setStatus(status);
        response.setCreatedAt(LocalDateTime.now());
        response.setEconomySeats(126);
        response.setBusinessSeats(36);
        response.setFirstClassSeats(18);
        response.setSeatConfigurationLocked(false);
        return response;
    }

    // ================= ORIGINAL CONTROLLER TESTS =================

    @Test
    void createAircraft_Success() throws Exception {
        when(aircraftService.createAircraft(any(AircraftRequest.class))).thenReturn(aircraftResponse);

        mockMvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(aircraftRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.aircraftCode").value("AC001"))
                .andExpect(jsonPath("$.model").value("Boeing 737"))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.capacity").value(180))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(aircraftService, times(1)).createAircraft(any(AircraftRequest.class));
    }

    @Test
    void createAircraft_DuplicateCode_BadRequest() throws Exception {
        when(aircraftService.createAircraft(any(AircraftRequest.class)))
                .thenThrow(new IllegalArgumentException("Aircraft code 'AC001' already exists. Aircraft codes must be unique."));

        mockMvc.perform(post("/api/aircraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(aircraftRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Aircraft code 'AC001' already exists. Aircraft codes must be unique."));

        verify(aircraftService, times(1)).createAircraft(any(AircraftRequest.class));
    }

    @Test
    void configureSeatLayout_Success() throws Exception {
        Map<String, Integer> seatConfiguration = new HashMap<>();
        seatConfiguration.put("economySeats", 126);
        seatConfiguration.put("businessSeats", 36);
        seatConfiguration.put("firstClassSeats", 18);

        aircraftResponse.setSeatConfigurationLocked(false);
        when(aircraftService.configureSeatLayout(eq(1L), eq(126), eq(36), eq(18))).thenReturn(aircraftResponse);

        mockMvc.perform(post("/api/aircraft/1/configure-seats")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(seatConfiguration)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.economySeats").value(126))
                .andExpect(jsonPath("$.businessSeats").value(36))
                .andExpect(jsonPath("$.firstClassSeats").value(18));

        verify(aircraftService, times(1)).configureSeatLayout(1L, 126, 36, 18);
    }

    @Test
    void configureSeatLayout_AlreadyLocked_BadRequest() throws Exception {
        Map<String, Integer> seatConfiguration = new HashMap<>();
        seatConfiguration.put("economySeats", 126);
        seatConfiguration.put("businessSeats", 36);
        seatConfiguration.put("firstClassSeats", 18);

        when(aircraftService.configureSeatLayout(eq(1L), eq(126), eq(36), eq(18)))
                .thenThrow(new IllegalStateException("Seat configuration is already locked."));

        mockMvc.perform(post("/api/aircraft/1/configure-seats")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(seatConfiguration)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Seat configuration is already locked."));

        verify(aircraftService, times(1)).configureSeatLayout(1L, 126, 36, 18);
    }

    @Test
    void lockSeatConfiguration_Success() throws Exception {
        aircraftResponse.setSeatConfigurationLocked(true);
        when(aircraftService.lockSeatConfiguration(1L)).thenReturn(aircraftResponse);

        mockMvc.perform(post("/api/aircraft/1/lock-configuration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Seat configuration locked successfully"))
                .andExpect(jsonPath("$.aircraft.aircraftId").value(1L))
                .andExpect(jsonPath("$.aircraft.seatConfigurationLocked").value(true));

        verify(aircraftService, times(1)).lockSeatConfiguration(1L);
    }

    @Test
    void lockSeatConfiguration_AircraftNotFound_BadRequest() throws Exception {
        when(aircraftService.lockSeatConfiguration(999L))
                .thenThrow(new RuntimeException("Aircraft not found"));

        mockMvc.perform(post("/api/aircraft/999/lock-configuration"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Aircraft not found"));

        verify(aircraftService, times(1)).lockSeatConfiguration(999L);
    }

    @Test
    void getAircraftForConfiguration_Success() throws Exception {
        List<AircraftResponse> availableAircraft = Arrays.asList(aircraftResponse);
        when(aircraftService.getAvailableAircraftForConfiguration()).thenReturn(availableAircraft);

        mockMvc.perform(get("/api/aircraft/available-for-configuration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1L))
                .andExpect(jsonPath("$[0].aircraftCode").value("AC001"));

        verify(aircraftService, times(1)).getAvailableAircraftForConfiguration();
    }

    @Test
    void getAircraftForFlights_Success() throws Exception {
        aircraftResponse.setSeatConfigurationLocked(true);
        List<AircraftResponse> availableAircraft = Arrays.asList(aircraftResponse);
        when(aircraftService.getAvailableAircraftForFlights()).thenReturn(availableAircraft);

        mockMvc.perform(get("/api/aircraft/available-for-flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1L))
                .andExpect(jsonPath("$[0].seatConfigurationLocked").value(true));

        verify(aircraftService, times(1)).getAvailableAircraftForFlights();
    }

    @Test
    void getAircraft_NoStatusFilter_Success() throws Exception {
        List<AircraftResponse> allAircraft = Arrays.asList(aircraftResponse);
        when(aircraftService.getAllAircraft()).thenReturn(allAircraft);

        mockMvc.perform(get("/api/aircraft"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1L));

        verify(aircraftService, times(1)).getAllAircraft();
        verify(aircraftService, never()).getAircraftByStatusString(anyString());
    }

    @Test
    void getAircraft_WithValidStatusFilter_Success() throws Exception {
        List<AircraftResponse> activeAircraft = Arrays.asList(aircraftResponse);
        when(aircraftService.getAircraftByStatusString("ACTIVE")).thenReturn(activeAircraft);

        mockMvc.perform(get("/api/aircraft")
                .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1L))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(aircraftService, times(1)).getAircraftByStatusString("ACTIVE");
        verify(aircraftService, never()).getAllAircraft();
    }

    @Test
    void getAircraft_WithInvalidStatusFilter_BadRequest() throws Exception {
        mockMvc.perform(get("/api/aircraft")
                .param("status", "INVALID_STATUS"))
                .andExpect(status().isBadRequest());

        verify(aircraftService, never()).getAircraftByStatusString(anyString());
        verify(aircraftService, never()).getAllAircraft();
    }

    @Test
    void getAllActiveAircraftLegacy_Success() throws Exception {
        List<AircraftResponse> activeAircraft = Arrays.asList(aircraftResponse);
        when(aircraftService.getAllActiveAircraft()).thenReturn(activeAircraft);

        mockMvc.perform(get("/api/aircraft/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1L))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(aircraftService, times(1)).getAllActiveAircraft();
    }

    @Test
    void getAircraftById_Success() throws Exception {
        when(aircraftService.getAircraftById(1L)).thenReturn(aircraftResponse);

        mockMvc.perform(get("/api/aircraft/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.aircraftCode").value("AC001"))
                .andExpect(jsonPath("$.model").value("Boeing 737"));

        verify(aircraftService, times(1)).getAircraftById(1L);
    }

    @Test
    void getAircraftById_NotFound() throws Exception {
        when(aircraftService.getAircraftById(999L))
                .thenThrow(new RuntimeException("Aircraft not found with ID: 999"));

        mockMvc.perform(get("/api/aircraft/999"))
                .andExpect(status().isNotFound());

        verify(aircraftService, times(1)).getAircraftById(999L);
    }

    @Test
    void updateAircraft_Success() throws Exception {
        AircraftRequest updateRequest = new AircraftRequest();
        updateRequest.setModel("Boeing 737-800");
        updateRequest.setManufacturer("Boeing");
        updateRequest.setCapacity(189);

        AircraftResponse updatedResponse = new AircraftResponse();
        updatedResponse.setAircraftId(1L);
        updatedResponse.setAircraftCode("AC001");
        updatedResponse.setModel("Boeing 737-800");
        updatedResponse.setManufacturer("Boeing");
        updatedResponse.setCapacity(189);
        updatedResponse.setStatus("ACTIVE");

        when(aircraftService.updateAircraft(eq(1L), any(AircraftRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/aircraft/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.model").value("Boeing 737-800"))
                .andExpect(jsonPath("$.capacity").value(189));

        verify(aircraftService, times(1)).updateAircraft(eq(1L), any(AircraftRequest.class));
    }

    @Test
    void updateAircraft_ConfigurationLocked_BadRequest() throws Exception {
        when(aircraftService.updateAircraft(eq(1L), any(AircraftRequest.class)))
                .thenThrow(new IllegalStateException("Cannot modify seat configuration or capacity. Aircraft configuration is locked."));

        mockMvc.perform(put("/api/aircraft/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(aircraftRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot modify seat configuration or capacity. Aircraft configuration is locked."));

        verify(aircraftService, times(1)).updateAircraft(eq(1L), any(AircraftRequest.class));
    }

    @Test
    void updateAircraft_NotFound() throws Exception {
        when(aircraftService.updateAircraft(eq(999L), any(AircraftRequest.class)))
                .thenThrow(new RuntimeException("Aircraft not found with ID: 999"));

        mockMvc.perform(put("/api/aircraft/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(aircraftRequest)))
                .andExpect(status().isNotFound());

        verify(aircraftService, times(1)).updateAircraft(eq(999L), any(AircraftRequest.class));
    }

    @Test
    void updateStatus_Success() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "MAINTENANCE");

        AircraftResponse updatedResponse = new AircraftResponse();
        updatedResponse.setAircraftId(1L);
        updatedResponse.setAircraftCode("AC001");
        updatedResponse.setStatus("MAINTENANCE");

        when(aircraftService.updateAircraftStatusString(1L, "MAINTENANCE")).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/aircraft/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));

        verify(aircraftService, times(1)).updateAircraftStatusString(1L, "MAINTENANCE");
    }

    @Test
    void updateStatus_MissingStatus_BadRequest() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        // No status field

        mockMvc.perform(put("/api/aircraft/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Status is required"));

        verify(aircraftService, never()).updateAircraftStatusString(anyLong(), anyString());
    }

    @Test
    void updateStatus_InvalidStatus_BadRequest() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "INVALID");

        mockMvc.perform(put("/api/aircraft/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid status value"));

        verify(aircraftService, never()).updateAircraftStatusString(anyLong(), anyString());
    }

    @Test
    void updateStatus_AircraftNotFound() throws Exception {
        Map<String, String> statusUpdate = new HashMap<>();
        statusUpdate.put("status", "ACTIVE");

        when(aircraftService.updateAircraftStatusString(999L, "ACTIVE"))
                .thenThrow(new RuntimeException("Aircraft not found with ID: 999"));

        mockMvc.perform(put("/api/aircraft/999/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isNotFound());

        verify(aircraftService, times(1)).updateAircraftStatusString(999L, "ACTIVE");
    }

    @Test
    void deleteAircraft_Success() throws Exception {
        doNothing().when(aircraftService).deleteAircraft(1L);

        mockMvc.perform(delete("/api/aircraft/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Aircraft deleted successfully"));

        verify(aircraftService, times(1)).deleteAircraft(1L);
    }

    @Test
    void deleteAircraft_HasFlights_BadRequest() throws Exception {
        doThrow(new IllegalStateException("Cannot delete aircraft. It is assigned to 3 flight(s)."))
                .when(aircraftService).deleteAircraft(1L);

        mockMvc.perform(delete("/api/aircraft/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot delete aircraft. It is assigned to 3 flight(s)."));

        verify(aircraftService, times(1)).deleteAircraft(1L);
    }

    @Test
    void deleteAircraft_NotFound() throws Exception {
        doThrow(new RuntimeException("Aircraft not found"))
                .when(aircraftService).deleteAircraft(999L);

        mockMvc.perform(delete("/api/aircraft/999"))
                .andExpect(status().isNotFound());

        verify(aircraftService, times(1)).deleteAircraft(999L);
    }

    @Test
    void getAircraftByCode_Success() throws Exception {
        when(aircraftService.getAircraftByCode("AC001")).thenReturn(aircraftResponse);

        mockMvc.perform(get("/api/aircraft/code/AC001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftId").value(1L))
                .andExpect(jsonPath("$.aircraftCode").value("AC001"))
                .andExpect(jsonPath("$.model").value("Boeing 737"));

        verify(aircraftService, times(1)).getAircraftByCode("AC001");
    }

    @Test
    void getAircraftByCode_NotFound() throws Exception {
        when(aircraftService.getAircraftByCode("NONEXISTENT"))
                .thenThrow(new RuntimeException("Aircraft not found with code: NONEXISTENT"));

        mockMvc.perform(get("/api/aircraft/code/NONEXISTENT"))
                .andExpect(status().isNotFound());

        verify(aircraftService, times(1)).getAircraftByCode("NONEXISTENT");
    }

    @Test
    void validateStatusString_ValidStatuses() throws Exception {
        String[] validStatuses = {"ACTIVE", "INACTIVE", "MAINTENANCE", "RETIRED"};

        for (String status : validStatuses) {
            List<AircraftResponse> aircraft = Arrays.asList(aircraftResponse);
            when(aircraftService.getAircraftByStatusString(status.toUpperCase())).thenReturn(aircraft);

            mockMvc.perform(get("/api/aircraft")
                    .param("status", status))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void validateStatusString_CaseInsensitive() throws Exception {
        List<AircraftResponse> aircraft = Arrays.asList(aircraftResponse);
        // Avoid strict stubbing mismatch by accepting any string
        when(aircraftService.getAircraftByStatusString(anyString())).thenReturn(aircraft);

        mockMvc.perform(get("/api/aircraft").param("status", "ACTIVE"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/aircraft").param("status", "active"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/aircraft").param("status", "aCtIvE"))
                .andExpect(status().isOk());

        // Verify service was invoked three times with a value equal to "ACTIVE" ignoring case
        verify(aircraftService, times(3)).getAircraftByStatusString(argThat(s -> "ACTIVE".equalsIgnoreCase(s)));
    }
}
