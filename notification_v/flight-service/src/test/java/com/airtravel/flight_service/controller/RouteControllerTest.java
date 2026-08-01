package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.RouteRequest;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.service.RouteServiceInterface;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for RouteController
 */
@ExtendWith(MockitoExtension.class)
class RouteControllerTest {

    @Mock
    private RouteServiceInterface routeService;

    @InjectMocks
    private RouteController routeController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private RouteRequest routeRequest;
    private RouteResponse routeResponse;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(routeController).build();
        objectMapper = new ObjectMapper();

        // Sample test data
        routeRequest = new RouteRequest();
        routeRequest.setRouteCode("NYC-LA-001");
        routeRequest.setOriginCity("New York");
        routeRequest.setDestinationCity("Los Angeles");
        routeRequest.setOriginAirport("JFK");
        routeRequest.setDestinationAirport("LAX");
        routeRequest.setDistanceKm(4000);
        routeRequest.setEstimatedDurationMinutes(360);

        routeResponse = new RouteResponse();
        routeResponse.setRouteId(1L);
        routeResponse.setRouteCode("NYC-LA-001");
        routeResponse.setOriginCity("New York");
        routeResponse.setDestinationCity("Los Angeles");
        routeResponse.setOriginAirport("JFK");
        routeResponse.setDestinationAirport("LAX");
        routeResponse.setDistanceKm(4000);
        routeResponse.setEstimatedDurationMinutes(360);
        routeResponse.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createRoute_Success() throws Exception {
        when(routeService.createRoute(any(RouteRequest.class))).thenReturn(routeResponse);

        mockMvc.perform(post("/api/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(routeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Route created successfully"))
                .andExpect(jsonPath("$.route.routeId").value(1))
                .andExpect(jsonPath("$.route.routeCode").value("NYC-LA-001"));

        verify(routeService, times(1)).createRoute(any(RouteRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createRoute_Failure() throws Exception {
        when(routeService.createRoute(any(RouteRequest.class)))
                .thenThrow(new RuntimeException("Route code already exists"));

        mockMvc.perform(post("/api/routes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(routeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Route code already exists"));

        verify(routeService, times(1)).createRoute(any(RouteRequest.class));
    }

    @Test
    void getAllRoutes_Success() throws Exception {
        List<RouteResponse> routes = Arrays.asList(routeResponse);
        when(routeService.getAllRoutes()).thenReturn(routes);

        mockMvc.perform(get("/api/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].routeId").value(1))
                .andExpect(jsonPath("$[0].routeCode").value("NYC-LA-001"));

        verify(routeService, times(1)).getAllRoutes();
    }

    @Test
    void getRouteById_Success() throws Exception {
        when(routeService.getRouteById(1L)).thenReturn(Optional.of(routeResponse));

        mockMvc.perform(get("/api/routes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.routeId").value(1))
                .andExpect(jsonPath("$.routeCode").value("NYC-LA-001"));

        verify(routeService, times(1)).getRouteById(1L);
    }

    @Test
    void getRouteById_NotFound() throws Exception {
        when(routeService.getRouteById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/routes/999"))
                .andExpect(status().isNotFound());

        verify(routeService, times(1)).getRouteById(999L);
    }

    @Test
    void getRouteByCode_Success() throws Exception {
        when(routeService.getRouteByCode("NYC-LA-001")).thenReturn(Optional.of(routeResponse));

        mockMvc.perform(get("/api/routes/code/NYC-LA-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.routeId").value(1))
                .andExpect(jsonPath("$.routeCode").value("NYC-LA-001"));

        verify(routeService, times(1)).getRouteByCode("NYC-LA-001");
    }

    @Test
    void getRouteByCode_NotFound() throws Exception {
        when(routeService.getRouteByCode("INVALID-CODE")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/routes/code/INVALID-CODE"))
                .andExpect(status().isNotFound());

        verify(routeService, times(1)).getRouteByCode("INVALID-CODE");
    }

    @Test
    void searchRoutes_Success() throws Exception {
        List<RouteResponse> routes = Arrays.asList(routeResponse);
        when(routeService.searchRoutesBetweenCities("New York", "Los Angeles"))
                .thenReturn(routes);

        mockMvc.perform(get("/api/routes/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].routeId").value(1));

        verify(routeService, times(1)).searchRoutesBetweenCities("New York", "Los Angeles");
    }

    @Test
    void getRoutesByOrigin_Success() throws Exception {
        List<RouteResponse> routes = Arrays.asList(routeResponse);
        when(routeService.getRoutesByOrigin("New York")).thenReturn(routes);

        mockMvc.perform(get("/api/routes/origin/New York"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].originCity").value("New York"));

        verify(routeService, times(1)).getRoutesByOrigin("New York");
    }

    @Test
    void getRoutesByDestination_Success() throws Exception {
        List<RouteResponse> routes = Arrays.asList(routeResponse);
        when(routeService.getRoutesByDestination("Los Angeles")).thenReturn(routes);

        mockMvc.perform(get("/api/routes/destination/Los Angeles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].destinationCity").value("Los Angeles"));

        verify(routeService, times(1)).getRoutesByDestination("Los Angeles");
    }

    @Test
    void getOriginCities_Success() throws Exception {
        List<String> cities = Arrays.asList("New York", "Chicago", "Miami");
        when(routeService.getOriginCities()).thenReturn(cities);

        mockMvc.perform(get("/api/routes/origins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("New York"));

        verify(routeService, times(1)).getOriginCities();
    }

    @Test
    void getDestinationCities_Success() throws Exception {
        List<String> cities = Arrays.asList("Los Angeles", "Seattle", "Boston");
        when(routeService.getDestinationCities()).thenReturn(cities);

        mockMvc.perform(get("/api/routes/destinations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Los Angeles"));

        verify(routeService, times(1)).getDestinationCities();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateRoute_Success() throws Exception {
        when(routeService.updateRoute(eq(1L), any(RouteRequest.class))).thenReturn(routeResponse);

        mockMvc.perform(put("/api/routes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(routeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Route updated successfully"))
                .andExpect(jsonPath("$.route.routeId").value(1));

        verify(routeService, times(1)).updateRoute(eq(1L), any(RouteRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateRoute_Failure() throws Exception {
        when(routeService.updateRoute(eq(999L), any(RouteRequest.class)))
                .thenThrow(new RuntimeException("Route not found"));

        mockMvc.perform(put("/api/routes/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(routeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Route not found"));

        verify(routeService, times(1)).updateRoute(eq(999L), any(RouteRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteRoute_Success() throws Exception {
        doNothing().when(routeService).deleteRoute(1L);

        mockMvc.perform(delete("/api/routes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Route deleted successfully"));

        verify(routeService, times(1)).deleteRoute(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteRoute_Failure() throws Exception {
        doThrow(new RuntimeException("Route not found")).when(routeService).deleteRoute(999L);

        mockMvc.perform(delete("/api/routes/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Route not found"));

        verify(routeService, times(1)).deleteRoute(999L);
    }

    @Test
    void getRouteStats_Success() throws Exception {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRoutes", 10);
        stats.put("totalCities", 5);
        stats.put("averageDistance", 2500);

        when(routeService.getRouteStats()).thenReturn(stats);

        mockMvc.perform(get("/api/routes/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRoutes").value(10))
                .andExpect(jsonPath("$.totalCities").value(5))
                .andExpect(jsonPath("$.averageDistance").value(2500));

        verify(routeService, times(1)).getRouteStats();
    }

    @Test
    void healthCheck_Success() throws Exception {
        mockMvc.perform(get("/api/routes/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Route Management Service"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getAllRoutes_EmptyList() throws Exception {
        when(routeService.getAllRoutes()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(routeService, times(1)).getAllRoutes();
    }

    @Test
    void searchRoutes_EmptyResult() throws Exception {
        when(routeService.searchRoutesBetweenCities("NonExistent", "City"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/routes/search")
                        .param("origin", "NonExistent")
                        .param("destination", "City"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(routeService, times(1)).searchRoutesBetweenCities("NonExistent", "City");
    }

//    @Test
//    @WithMockUser(roles = "USER")
//    void createRoute_Forbidden() throws Exception {
//        mockMvc.perform(post("/api/routes")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(routeRequest)))
//                .andExpect(status().isForbidden());
//
//        verify(routeService, never()).createRoute(any());
//    }
//
//    @Test
//    @WithMockUser(roles = "USER")
//    void updateRoute_Forbidden() throws Exception {
//        mockMvc.perform(put("/api/routes/1")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(routeRequest)))
//                .andExpect(status().isForbidden());
//
//        verify(routeService, never()).updateRoute(anyLong(), any());
//    }
//
//    @Test
//    @WithMockUser(roles = "USER")
//    void deleteRoute_Forbidden() throws Exception {
//        mockMvc.perform(delete("/api/routes/1"))
//                .andExpect(status().isForbidden());
//
//        verify(routeService, never()).deleteRoute(anyLong());
//    }
}
