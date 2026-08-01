package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.ManufacturerSeatConfigRequest;
import com.airtravel.flight_service.dto.ManufacturerSeatConfigResponse;
import com.airtravel.flight_service.service.ManufacturerSeatConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for ManufacturerSeatConfigController
 */
@ExtendWith(MockitoExtension.class)
class ManufacturerSeatConfigControllerTest {

    @Mock
    private ManufacturerSeatConfigService manufacturerSeatConfigService;

    @InjectMocks
    private ManufacturerSeatConfigController manufacturerSeatConfigController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private ManufacturerSeatConfigRequest configRequest;
    private ManufacturerSeatConfigResponse configResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(manufacturerSeatConfigController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Sample test data
        configRequest = new ManufacturerSeatConfigRequest();
        configRequest.setManufacturer("Boeing");
        configRequest.setEconomySeats(150);
        configRequest.setBusinessSeats(30);
        configRequest.setFirstClassSeats(20);

        configResponse = new ManufacturerSeatConfigResponse();
        configResponse.setManufacturerId(1L);
        configResponse.setManufacturer("Boeing");
        configResponse.setEconomySeats(150);
        configResponse.setBusinessSeats(30);
        configResponse.setFirstClassSeats(20);
        configResponse.setTotalCapacity(200);
        configResponse.setCreatedAt(LocalDateTime.now());
        configResponse.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void getAllConfigurations_Success() throws Exception {
        List<ManufacturerSeatConfigResponse> configurations = Arrays.asList(configResponse);
        when(manufacturerSeatConfigService.getAllConfigurations()).thenReturn(configurations);

        mockMvc.perform(get("/api/aircraft/manufacturer-configs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].manufacturerId").value(1))
                .andExpect(jsonPath("$[0].manufacturer").value("Boeing"))
                .andExpect(jsonPath("$[0].economySeats").value(150))
                .andExpect(jsonPath("$[0].businessSeats").value(30))
                .andExpect(jsonPath("$[0].firstClassSeats").value(20))
                .andExpect(jsonPath("$[0].totalCapacity").value(200));

        verify(manufacturerSeatConfigService, times(1)).getAllConfigurations();
    }

    @Test
    void getAllConfigurations_EmptyList() throws Exception {
        when(manufacturerSeatConfigService.getAllConfigurations()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/aircraft/manufacturer-configs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(manufacturerSeatConfigService, times(1)).getAllConfigurations();
    }

    @Test
    void getAllConfigurations_Exception() throws Exception {
        when(manufacturerSeatConfigService.getAllConfigurations())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs"))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).getAllConfigurations();
    }

    @Test
    void getConfigurationByManufacturer_Success() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationByManufacturer("Boeing"))
                .thenReturn(Optional.of(configResponse));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/by-manufacturer/Boeing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.totalCapacity").value(200));

        verify(manufacturerSeatConfigService, times(1)).getConfigurationByManufacturer("Boeing");
    }

    @Test
    void getConfigurationByManufacturer_NotFound() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationByManufacturer("NonExistent"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/by-manufacturer/NonExistent"))
                .andExpect(status().isNotFound());

        verify(manufacturerSeatConfigService, times(1)).getConfigurationByManufacturer("NonExistent");
    }

    @Test
    void getConfigurationByManufacturer_Exception() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationByManufacturer("Boeing"))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/by-manufacturer/Boeing"))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).getConfigurationByManufacturer("Boeing");
    }

    @Test
    void getConfigurationById_Success() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationById(1L))
                .thenReturn(Optional.of(configResponse));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"));

        verify(manufacturerSeatConfigService, times(1)).getConfigurationById(1L);
    }

    @Test
    void getConfigurationById_NotFound() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/999"))
                .andExpect(status().isNotFound());

        verify(manufacturerSeatConfigService, times(1)).getConfigurationById(999L);
    }

    @Test
    void getConfigurationById_Exception() throws Exception {
        when(manufacturerSeatConfigService.getConfigurationById(1L))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/1"))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).getConfigurationById(1L);
    }

    @Test
    void createConfiguration_Success() throws Exception {
        when(manufacturerSeatConfigService.createConfiguration(any(ManufacturerSeatConfigRequest.class)))
                .thenReturn(configResponse);

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.manufacturerId").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"))
                .andExpect(jsonPath("$.totalCapacity").value(200));

        verify(manufacturerSeatConfigService, times(1)).createConfiguration(any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void createConfiguration_ValidationError() throws Exception {
        when(manufacturerSeatConfigService.createConfiguration(any(ManufacturerSeatConfigRequest.class)))
                .thenThrow(new IllegalArgumentException("Manufacturer name already exists"));

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, times(1)).createConfiguration(any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void createConfiguration_Exception() throws Exception {
        when(manufacturerSeatConfigService.createConfiguration(any(ManufacturerSeatConfigRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).createConfiguration(any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void createConfiguration_InvalidJson() throws Exception {
        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, never()).createConfiguration(any());
    }

    @Test
    void updateConfiguration_Success() throws Exception {
        when(manufacturerSeatConfigService.updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class)))
                .thenReturn(configResponse);

        mockMvc.perform(put("/api/aircraft/manufacturer-configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(1))
                .andExpect(jsonPath("$.manufacturer").value("Boeing"));

        verify(manufacturerSeatConfigService, times(1)).updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void updateConfiguration_ValidationError() throws Exception {
        when(manufacturerSeatConfigService.updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class)))
                .thenThrow(new IllegalArgumentException("Configuration not found"));

        mockMvc.perform(put("/api/aircraft/manufacturer-configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, times(1)).updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void updateConfiguration_Exception() throws Exception {
        when(manufacturerSeatConfigService.updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(put("/api/aircraft/manufacturer-configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(configRequest)))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class));
    }

    @Test
    void deleteConfiguration_Success() throws Exception {
        doNothing().when(manufacturerSeatConfigService).deleteConfiguration(1L);

        mockMvc.perform(delete("/api/aircraft/manufacturer-configs/1"))
                .andExpect(status().isNoContent());

        verify(manufacturerSeatConfigService, times(1)).deleteConfiguration(1L);
    }

    @Test
    void deleteConfiguration_NotFound() throws Exception {
        doThrow(new IllegalArgumentException("Configuration not found"))
                .when(manufacturerSeatConfigService).deleteConfiguration(999L);

        mockMvc.perform(delete("/api/aircraft/manufacturer-configs/999"))
                .andExpect(status().isNotFound());

        verify(manufacturerSeatConfigService, times(1)).deleteConfiguration(999L);
    }

    @Test
    void deleteConfiguration_Exception() throws Exception {
        doThrow(new RuntimeException("Database error"))
                .when(manufacturerSeatConfigService).deleteConfiguration(1L);

        mockMvc.perform(delete("/api/aircraft/manufacturer-configs/1"))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).deleteConfiguration(1L);
    }

    @Test
    void getAvailableManufacturers_Success() throws Exception {
        List<String> manufacturers = Arrays.asList("Boeing", "Airbus", "Embraer");
        when(manufacturerSeatConfigService.getAvailableManufacturers()).thenReturn(manufacturers);

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Boeing"))
                .andExpect(jsonPath("$[1]").value("Airbus"))
                .andExpect(jsonPath("$[2]").value("Embraer"));

        verify(manufacturerSeatConfigService, times(1)).getAvailableManufacturers();
    }

    @Test
    void getAvailableManufacturers_EmptyList() throws Exception {
        when(manufacturerSeatConfigService.getAvailableManufacturers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(manufacturerSeatConfigService, times(1)).getAvailableManufacturers();
    }

    @Test
    void getAvailableManufacturers_Exception() throws Exception {
        when(manufacturerSeatConfigService.getAvailableManufacturers())
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/manufacturers"))
                .andExpect(status().isInternalServerError());

        verify(manufacturerSeatConfigService, times(1)).getAvailableManufacturers();
    }

    @Test
    void initializeDefaultConfigurations_Success() throws Exception {
        doNothing().when(manufacturerSeatConfigService).initializeDefaultConfigurations();

        mockMvc.perform(post("/api/aircraft/manufacturer-configs/initialize"))
                .andExpect(status().isOk())
                .andExpect(content().string("Default manufacturer configurations initialized successfully"));

        verify(manufacturerSeatConfigService, times(1)).initializeDefaultConfigurations();
    }

    @Test
    void initializeDefaultConfigurations_Exception() throws Exception {
        doThrow(new RuntimeException("Initialization failed"))
                .when(manufacturerSeatConfigService).initializeDefaultConfigurations();

        mockMvc.perform(post("/api/aircraft/manufacturer-configs/initialize"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Error initializing default configurations: Initialization failed"));

        verify(manufacturerSeatConfigService, times(1)).initializeDefaultConfigurations();
    }

    @Test
    void createConfiguration_WithNullValues() throws Exception {
        ManufacturerSeatConfigRequest invalidRequest = new ManufacturerSeatConfigRequest();
        invalidRequest.setManufacturer(null);
        invalidRequest.setEconomySeats(null);
        invalidRequest.setBusinessSeats(null);
        invalidRequest.setFirstClassSeats(null);

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, never()).createConfiguration(any());
    }

    @Test
    void createConfiguration_WithNegativeValues() throws Exception {
        ManufacturerSeatConfigRequest invalidRequest = new ManufacturerSeatConfigRequest();
        invalidRequest.setManufacturer("Boeing");
        invalidRequest.setEconomySeats(-10);
        invalidRequest.setBusinessSeats(-5);
        invalidRequest.setFirstClassSeats(-2);

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, never()).createConfiguration(any());
    }

    @Test
    void createConfiguration_WithEmptyManufacturer() throws Exception {
        ManufacturerSeatConfigRequest invalidRequest = new ManufacturerSeatConfigRequest();
        invalidRequest.setManufacturer("");
        invalidRequest.setEconomySeats(150);
        invalidRequest.setBusinessSeats(30);
        invalidRequest.setFirstClassSeats(20);

        mockMvc.perform(post("/api/aircraft/manufacturer-configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, never()).createConfiguration(any());
    }

    @Test
    void getConfigurationByManufacturer_WithSpecialCharacters() throws Exception {
        String manufacturerWithSpaces = "Boeing%20777";
        when(manufacturerSeatConfigService.getConfigurationByManufacturer(anyString()))
                .thenReturn(Optional.of(configResponse));

        mockMvc.perform(get("/api/aircraft/manufacturer-configs/by-manufacturer/" + manufacturerWithSpaces))
                .andExpect(status().isOk());

        verify(manufacturerSeatConfigService, times(1)).getConfigurationByManufacturer(anyString());
    }

    @Test
    void getConfigurationById_WithInvalidId() throws Exception {
        mockMvc.perform(get("/api/aircraft/manufacturer-configs/invalid"))
                .andExpect(status().isBadRequest());

        verify(manufacturerSeatConfigService, never()).getConfigurationById(anyLong());
    }

    @Test
    void updateConfiguration_WithValidZeroValues() throws Exception {
        ManufacturerSeatConfigRequest validRequest = new ManufacturerSeatConfigRequest();
        validRequest.setManufacturer("Boeing");
        validRequest.setEconomySeats(0);
        validRequest.setBusinessSeats(0);
        validRequest.setFirstClassSeats(100); // Only first class aircraft

        ManufacturerSeatConfigResponse response = new ManufacturerSeatConfigResponse();
        response.setManufacturerId(1L);
        response.setManufacturer("Boeing");
        response.setEconomySeats(0);
        response.setBusinessSeats(0);
        response.setFirstClassSeats(100);
        response.setTotalCapacity(100);

        when(manufacturerSeatConfigService.updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/aircraft/manufacturer-configs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.economySeats").value(0))
                .andExpect(jsonPath("$.businessSeats").value(0))
                .andExpect(jsonPath("$.firstClassSeats").value(100))
                .andExpect(jsonPath("$.totalCapacity").value(100));

        verify(manufacturerSeatConfigService, times(1)).updateConfiguration(eq(1L), any(ManufacturerSeatConfigRequest.class));
    }
}
