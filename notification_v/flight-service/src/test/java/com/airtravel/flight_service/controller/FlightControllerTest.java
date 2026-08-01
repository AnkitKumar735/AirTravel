package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.service.FlightManagementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for FlightController
 */
@WebMvcTest(controllers = FlightController.class)
@AutoConfigureMockMvc
@Import({com.airtravel.flight_service.config.SecurityConfig.class, com.airtravel.flight_service.config.JwtAuthenticationFilter.class})
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FlightManagementService flightManagementService;

    private FlightRequest flightRequest;
    private FlightResponse flightResponse;

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());

        // Sample test data
        LocalDateTime departureTime = LocalDateTime.now().plusDays(1);
        LocalDateTime arrivalTime = departureTime.plusHours(2);

        flightRequest = new FlightRequest();
        flightRequest.setFlightNumber("AA101");
        flightRequest.setAircraftId(1L);
        flightRequest.setRouteId(1L);
        flightRequest.setOriginCity("New York");
        flightRequest.setDestinationCity("Los Angeles");
        flightRequest.setDepartureTime(departureTime);
        flightRequest.setArrivalTime(arrivalTime);
        flightRequest.setPrice(new BigDecimal("299.99"));
        flightRequest.setEconomyPrice(new BigDecimal("199.99"));
        flightRequest.setBusinessPrice(new BigDecimal("399.99"));
        flightRequest.setFirstClassPrice(new BigDecimal("799.99"));
        flightRequest.setEconomySeats(150);
        flightRequest.setBusinessSeats(30);
        flightRequest.setFirstClassSeats(20);
        flightRequest.setTotalSeats(200);
        flightRequest.setStatus("SCHEDULED");

        flightResponse = new FlightResponse();
        flightResponse.setFlightId(1L);
        flightResponse.setFlightNumber("AA101");
        flightResponse.setOriginCity("New York");
        flightResponse.setDestinationCity("Los Angeles");
        flightResponse.setDepartureTime(departureTime);
        flightResponse.setArrivalTime(arrivalTime);
        flightResponse.setPrice(new BigDecimal("299.99"));
        flightResponse.setEconomyPrice(new BigDecimal("199.99"));
        flightResponse.setBusinessPrice(new BigDecimal("399.99"));
        flightResponse.setFirstClassPrice(new BigDecimal("799.99"));
        flightResponse.setEconomySeats(150);
        flightResponse.setBusinessSeats(30);
        flightResponse.setFirstClassSeats(20);
        flightResponse.setTotalSeats(200);
        flightResponse.setAvailableSeats(200);
        flightResponse.setStatus("SCHEDULED");
        flightResponse.setAircraftId(1L);
        flightResponse.setAircraftCode("B737");
        flightResponse.setAircraftModel("Boeing 737-800");
        flightResponse.setRouteId(1L);
        flightResponse.setRouteCode("NYC-LAX-001");
        flightResponse.setOriginAirport("JFK");
        flightResponse.setDestinationAirport("LAX");
        flightResponse.setCreatedAt(LocalDateTime.now());
        flightResponse.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_Success() throws Exception {
        when(flightManagementService.createFlight(any(FlightRequest.class), anyLong()))
                .thenReturn(flightResponse);

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flight created successfully"))
                .andExpect(jsonPath("$.flight.flightId").value(1))
                .andExpect(jsonPath("$.flight.flightNumber").value("AA101"));

        verify(flightManagementService, times(1)).createFlight(any(FlightRequest.class), eq(1L));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_ValidationError() throws Exception {
        when(flightManagementService.createFlight(any(FlightRequest.class), anyLong()))
                .thenThrow(new IllegalArgumentException("Departure time cannot be in the past"));

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Departure time cannot be in the past"))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        verify(flightManagementService, times(1)).createFlight(any(FlightRequest.class), anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_BusinessRuleViolation() throws Exception {
        when(flightManagementService.createFlight(any(FlightRequest.class), anyLong()))
                .thenThrow(new IllegalStateException("Aircraft not available at this time"));

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Aircraft not available at this time"))
                .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));

        verify(flightManagementService, times(1)).createFlight(any(FlightRequest.class), anyLong());
    }

    @Test
    void getAllFlights_Success() throws Exception {
        List<FlightResponse> flights = Arrays.asList(flightResponse);
        when(flightManagementService.getAllFlights()).thenReturn(flights);

        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].flightId").value(1))
                .andExpect(jsonPath("$[0].flightNumber").value("AA101"));

        verify(flightManagementService, times(1)).getAllFlights();
    }

    @Test
    void getFlightById_Success() throws Exception {
        when(flightManagementService.getFlightById(1L)).thenReturn(flightResponse);

        mockMvc.perform(get("/api/flights/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.flightNumber").value("AA101"));

        verify(flightManagementService, times(1)).getFlightById(1L);
    }

    @Test
    void getFlightById_NotFound() throws Exception {
        when(flightManagementService.getFlightById(999L))
                .thenThrow(new RuntimeException("Flight not found"));

        mockMvc.perform(get("/api/flights/999"))
                .andExpect(status().isNotFound());

        verify(flightManagementService, times(1)).getFlightById(999L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateFlight_Success() throws Exception {
        when(flightManagementService.updateFlight(eq(1L), any(FlightRequest.class)))
                .thenReturn(flightResponse);

        mockMvc.perform(put("/api/flights/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flight updated successfully"))
                .andExpect(jsonPath("$.flight.flightId").value(1));

        verify(flightManagementService, times(1)).updateFlight(eq(1L), any(FlightRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateFlight_NotFound() throws Exception {
        when(flightManagementService.updateFlight(eq(999L), any(FlightRequest.class)))
                .thenThrow(new RuntimeException("Flight not found"));

        mockMvc.perform(put("/api/flights/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isNotFound());

        verify(flightManagementService, times(1)).updateFlight(eq(999L), any(FlightRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteFlight_Success() throws Exception {
        doNothing().when(flightManagementService).deleteFlight(1L);

        mockMvc.perform(delete("/api/flights/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flight deleted successfully"));

        verify(flightManagementService, times(1)).deleteFlight(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteFlight_Failure() throws Exception {
        doThrow(new RuntimeException("Cannot delete flight with bookings"))
                .when(flightManagementService).deleteFlight(1L);

        mockMvc.perform(delete("/api/flights/1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot delete flight with bookings"));

        verify(flightManagementService, times(1)).deleteFlight(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateFlightStatus_Success() throws Exception {
        when(flightManagementService.updateFlightStatus(1L, "DELAYED")).thenReturn(flightResponse);

        Map<String, String> statusRequest = Map.of("status", "DELAYED");

        mockMvc.perform(put("/api/flights/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flight status updated successfully"));

        verify(flightManagementService, times(1)).updateFlightStatus(1L, "DELAYED");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cancelFlightWithBookings_Success() throws Exception {
        when(flightManagementService.cancelFlightWithBookings(eq(1L), anyString()))
                .thenReturn(flightResponse);

        Map<String, String> cancelRequest = Map.of("reason", "Weather conditions");

        mockMvc.perform(put("/api/flights/1/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cancelRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flight cancelled successfully"))
                .andExpect(jsonPath("$.reason").value("Weather conditions"));

        verify(flightManagementService, times(1)).cancelFlightWithBookings(1L, "Weather conditions");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void assignAircraftToFlight_Success() throws Exception {
        when(flightManagementService.assignAircraftToFlight(1L, 2L)).thenReturn(flightResponse);

        mockMvc.perform(put("/api/flights/1/aircraft/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Aircraft assigned successfully"));

        verify(flightManagementService, times(1)).assignAircraftToFlight(1L, 2L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void assignCrewToFlight_Success() throws Exception {
        when(flightManagementService.assignCrewToFlight(1L, 3L)).thenReturn(flightResponse);

        mockMvc.perform(put("/api/flights/1/crew/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Crew assigned successfully"));

        verify(flightManagementService, times(1)).assignCrewToFlight(1L, 3L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void assignRouteToFlight_Success() throws Exception {
        when(flightManagementService.assignRouteToFlight(1L, 4L)).thenReturn(flightResponse);

        mockMvc.perform(put("/api/flights/1/route/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Route assigned successfully"));

        verify(flightManagementService, times(1)).assignRouteToFlight(1L, 4L);
    }

    @Test
    void searchFlights_Success() throws Exception {
        List<FlightResponse> flights = Arrays.asList(flightResponse);
        when(flightManagementService.searchFlights(eq("New York"), eq("Los Angeles"), any(LocalDateTime.class)))
                .thenReturn(flights);

        mockMvc.perform(get("/api/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "2025-10-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].flightNumber").value("AA101"));

        verify(flightManagementService, times(1))
                .searchFlights(eq("New York"), eq("Los Angeles"), any(LocalDateTime.class));
    }

    @Test
    void searchFlights_WithDateTime() throws Exception {
        List<FlightResponse> flights = Arrays.asList(flightResponse);
        when(flightManagementService.searchFlights(eq("New York"), eq("Los Angeles"), any(LocalDateTime.class)))
                .thenReturn(flights);

        mockMvc.perform(get("/api/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "2025-10-07T10:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(flightManagementService, times(1))
                .searchFlights(eq("New York"), eq("Los Angeles"), any(LocalDateTime.class));
    }

    @Test
    void searchFlights_InvalidDate() throws Exception {
        mockMvc.perform(get("/api/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "invalid-date"))
                .andExpect(status().isBadRequest());

        verify(flightManagementService, never()).searchFlights(anyString(), anyString(), any());
    }

    @Test
    void searchFlights_WithoutDate() throws Exception {
        List<FlightResponse> flights = Arrays.asList(flightResponse);
        when(flightManagementService.searchFlights(eq("New York"), eq("Los Angeles"), isNull()))
                .thenReturn(flights);

        mockMvc.perform(get("/api/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(flightManagementService, times(1))
                .searchFlights("New York", "Los Angeles", null);
    }

    @Test
    void getAvailableDestinations_Success() throws Exception {
        List<String> destinations = Arrays.asList("Los Angeles", "Chicago", "Miami");
        when(flightManagementService.getAvailableDestinations()).thenReturn(destinations);

        mockMvc.perform(get("/api/flights/destinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Los Angeles"));

        verify(flightManagementService, times(1)).getAvailableDestinations();
    }

    @Test
    void getAvailableOrigins_Success() throws Exception {
        List<String> origins = Arrays.asList("New York", "Boston", "Washington");
        when(flightManagementService.getAvailableOrigins()).thenReturn(origins);

        mockMvc.perform(get("/api/flights/origins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("New York"));

        verify(flightManagementService, times(1)).getAvailableOrigins();
    }

    @Test
    void healthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/flights/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Flight Management Service"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAircraftCapacity_Success() throws Exception {
        FlightResponse aircraftInfo = new FlightResponse();
        aircraftInfo.setTotalSeats(200);
        aircraftInfo.setAircraftCode("B737");
        aircraftInfo.setAircraftModel("Boeing 737-800");

        when(flightManagementService.getAircraftCapacity(1L)).thenReturn(aircraftInfo);

        mockMvc.perform(get("/api/flights/aircraft/1/capacity"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.aircraftId").value(1))
                .andExpect(jsonPath("$.capacity").value(200))
                .andExpect(jsonPath("$.aircraftCode").value("B737"));

        verify(flightManagementService, times(1)).getAircraftCapacity(1L);
    }

    @Test
    @WithMockUser(roles = "USER")
    void createFlight_Forbidden() throws Exception {
        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isForbidden());

        verify(flightManagementService, never()).createFlight(any(), anyLong());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateFlight_Forbidden() throws Exception {
        mockMvc.perform(put("/api/flights/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isForbidden());

        verify(flightManagementService, never()).updateFlight(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteFlight_Forbidden() throws Exception {
        mockMvc.perform(delete("/api/flights/1"))
                .andExpect(status().isForbidden());

        verify(flightManagementService, never()).deleteFlight(anyLong());
    }

    @Test
    void getAllFlights_EmptyList() throws Exception {
        when(flightManagementService.getAllFlights()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(flightManagementService, times(1)).getAllFlights();
    }

    @Test
    void searchFlights_EmptyResult() throws Exception {
        when(flightManagementService.searchFlights(anyString(), anyString(), any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/flights/search")
                        .param("origin", "NonExistent")
                        .param("destination", "City"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(flightManagementService, times(1)).searchFlights(anyString(), anyString(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_WithPastDepartureTime() throws Exception {
        // Test the validateFlightTimes method indirectly
        LocalDateTime pastTime = LocalDateTime.now().minusHours(1);
        flightRequest.setDepartureTime(pastTime);

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Departure time cannot be in the past"))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        verify(flightManagementService, never()).createFlight(any(), anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_ArrivalBeforeDeparture() throws Exception {
        // Test arrival time before departure time validation
        LocalDateTime departureTime = LocalDateTime.now().plusDays(1);
        LocalDateTime arrivalTime = departureTime.minusHours(1); // Arrival before departure

        flightRequest.setDepartureTime(departureTime);
        flightRequest.setArrivalTime(arrivalTime);

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Arrival time must be after departure time"))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        verify(flightManagementService, never()).createFlight(any(), anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createFlight_TooShortDuration() throws Exception {
        // Test minimum flight duration validation
        LocalDateTime departureTime = LocalDateTime.now().plusDays(1);
        LocalDateTime arrivalTime = departureTime.plusMinutes(15); // Only 15 minutes duration

        flightRequest.setDepartureTime(departureTime);
        flightRequest.setArrivalTime(arrivalTime);

        mockMvc.perform(post("/api/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-User-Id", "1")
                        .content(objectMapper.writeValueAsString(flightRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Flight duration must be at least 30 minutes"))
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        verify(flightManagementService, never()).createFlight(any(), anyLong());
    }
}
