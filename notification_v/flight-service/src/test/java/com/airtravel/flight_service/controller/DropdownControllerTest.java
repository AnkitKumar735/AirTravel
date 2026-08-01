package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.service.AircraftService;
import com.airtravel.flight_service.service.CrewServiceInterface;
import com.airtravel.flight_service.service.RouteServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for DropdownController
 */
@ExtendWith(MockitoExtension.class)
class DropdownControllerTest {

    @Mock
    private AircraftService aircraftService;

    @Mock
    private RouteServiceInterface routeService;

    @Mock
    private CrewServiceInterface crewService;

    @InjectMocks
    private DropdownController dropdownController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(dropdownController).build();
    }

    @Test
    void getAircraftModels_Success() throws Exception {
        List<String> models = Arrays.asList("Boeing 737-800", "Airbus A320", "Boeing 777-300ER");
        when(aircraftService.getDistinctModels()).thenReturn(models);

        mockMvc.perform(get("/api/dropdowns/aircraft-models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Boeing 737-800"))
                .andExpect(jsonPath("$[1]").value("Airbus A320"))
                .andExpect(jsonPath("$[2]").value("Boeing 777-300ER"));

        verify(aircraftService, times(1)).getDistinctModels();
    }

    @Test
    void getAircraftModels_EmptyList() throws Exception {
        when(aircraftService.getDistinctModels()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dropdowns/aircraft-models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(aircraftService, times(1)).getDistinctModels();
    }

    @Test
    void getAircraftManufacturers_Success() throws Exception {
        List<String> manufacturers = Arrays.asList("Boeing", "Airbus", "Embraer");
        when(aircraftService.getDistinctManufacturers()).thenReturn(manufacturers);

        mockMvc.perform(get("/api/dropdowns/aircraft-manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Boeing"))
                .andExpect(jsonPath("$[1]").value("Airbus"))
                .andExpect(jsonPath("$[2]").value("Embraer"));

        verify(aircraftService, times(1)).getDistinctManufacturers();
    }

    @Test
    void getAircraftManufacturers_EmptyList() throws Exception {
        when(aircraftService.getDistinctManufacturers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dropdowns/aircraft-manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(aircraftService, times(1)).getDistinctManufacturers();
    }

    @Test
    void getAircraftForFlights_Success() throws Exception {
        List<AircraftResponse> aircraft = createSampleAircraft();
        when(aircraftService.getAvailableAircraftForFlights()).thenReturn(aircraft);

        mockMvc.perform(get("/api/dropdowns/aircraft-for-flights"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1))
                .andExpect(jsonPath("$[0].aircraftCode").value("B737-001"))
                .andExpect(jsonPath("$[0].model").value("Boeing 737-800"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));

        verify(aircraftService, times(1)).getAvailableAircraftForFlights();
    }

    @Test
    void getAircraftForConfiguration_Success() throws Exception {
        List<AircraftResponse> aircraft = createSampleAircraft();
        when(aircraftService.getAvailableAircraftForConfiguration()).thenReturn(aircraft);

        mockMvc.perform(get("/api/dropdowns/aircraft-for-configuration"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].aircraftId").value(1))
                .andExpect(jsonPath("$[0].manufacturer").value("Boeing"));

        verify(aircraftService, times(1)).getAvailableAircraftForConfiguration();
    }

    @Test
    void getOriginCities_Success() throws Exception {
        List<String> cities = Arrays.asList("New York", "Los Angeles", "Chicago", "Miami");
        when(routeService.getDistinctOriginCities()).thenReturn(cities);

        mockMvc.perform(get("/api/dropdowns/origin-cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("New York"))
                .andExpect(jsonPath("$[1]").value("Los Angeles"))
                .andExpect(jsonPath("$[2]").value("Chicago"))
                .andExpect(jsonPath("$[3]").value("Miami"));

        verify(routeService, times(1)).getDistinctOriginCities();
    }

    @Test
    void getDestinationCities_Success() throws Exception {
        List<String> cities = Arrays.asList("Seattle", "Boston", "Denver", "Phoenix");
        when(routeService.getDistinctDestinationCities()).thenReturn(cities);

        mockMvc.perform(get("/api/dropdowns/destination-cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").value("Seattle"))
                .andExpect(jsonPath("$[1]").value("Boston"))
                .andExpect(jsonPath("$[2]").value("Denver"))
                .andExpect(jsonPath("$[3]").value("Phoenix"));

        verify(routeService, times(1)).getDistinctDestinationCities();
    }

    @Test
    void getRoutes_Success() throws Exception {
        List<RouteResponse> routes = createSampleRoutes();
        when(routeService.getAllRoutes()).thenReturn(routes);

        mockMvc.perform(get("/api/dropdowns/routes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].routeId").value(1))
                .andExpect(jsonPath("$[0].routeCode").value("NYC-LAX-001"))
                .andExpect(jsonPath("$[0].originCity").value("New York"))
                .andExpect(jsonPath("$[0].destinationCity").value("Los Angeles"));

        verify(routeService, times(1)).getAllRoutes();
    }

    @Test
    void getCrewByPosition_Success() throws Exception {
        List<CrewResponse> crew = createSampleCrew();
        when(crewService.getAvailableCrewByPosition("PILOT")).thenReturn(crew);

        mockMvc.perform(get("/api/dropdowns/crew/PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].crewId").value(1))
                .andExpect(jsonPath("$[0].crewCode").value("P001"))
                .andExpect(jsonPath("$[0].name").value("John Smith"))
                .andExpect(jsonPath("$[0].position").value("PILOT"));

        verify(crewService, times(1)).getAvailableCrewByPosition("PILOT");
    }

    @Test
    void getCrewByPosition_InvalidPosition() throws Exception {
        when(crewService.getAvailableCrewByPosition("INVALID_POSITION"))
                .thenThrow(new IllegalArgumentException("Invalid position"));

        mockMvc.perform(get("/api/dropdowns/crew/INVALID_POSITION"))
                .andExpect(status().isBadRequest());

        verify(crewService, times(1)).getAvailableCrewByPosition("INVALID_POSITION");
    }

    @Test
    void getCrewByPosition_FlightAttendant() throws Exception {
        List<CrewResponse> crew = createSampleFlightAttendants();
        when(crewService.getAvailableCrewByPosition("FLIGHT_ATTENDANT")).thenReturn(crew);

        mockMvc.perform(get("/api/dropdowns/crew/FLIGHT_ATTENDANT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].position").value("FLIGHT_ATTENDANT"))
                .andExpect(jsonPath("$[0].name").value("Sarah Johnson"));

        verify(crewService, times(1)).getAvailableCrewByPosition("FLIGHT_ATTENDANT");
    }

    @Test
    void getAvailableCrew_Success() throws Exception {
        List<CrewResponse> crew = createMixedCrew();
        when(crewService.getAvailableCrew()).thenReturn(crew);

        mockMvc.perform(get("/api/dropdowns/crew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].crewId").value(1))
                .andExpect(jsonPath("$[1].crewId").value(2))
                .andExpect(jsonPath("$[0].position").value("PILOT"))
                .andExpect(jsonPath("$[1].position").value("FLIGHT_ATTENDANT"));

        verify(crewService, times(1)).getAvailableCrew();
    }

    @Test
    void getAvailableCrew_EmptyList() throws Exception {
        when(crewService.getAvailableCrew()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dropdowns/crew"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(crewService, times(1)).getAvailableCrew();
    }

    @Test
    void getAllDropdownData_Success() throws Exception {
        // Mock all service calls for the combined endpoint
        when(aircraftService.getDistinctModels()).thenReturn(Arrays.asList("Boeing 737-800", "Airbus A320"));
        when(aircraftService.getDistinctManufacturers()).thenReturn(Arrays.asList("Boeing", "Airbus"));
        when(aircraftService.getAvailableAircraftForFlights()).thenReturn(createSampleAircraft());
        when(routeService.getDistinctOriginCities()).thenReturn(Arrays.asList("New York", "Chicago"));
        when(routeService.getDistinctDestinationCities()).thenReturn(Arrays.asList("Los Angeles", "Miami"));
        when(routeService.getAllRoutes()).thenReturn(createSampleRoutes());
        when(crewService.getAvailableCrew()).thenReturn(createMixedCrew());

        mockMvc.perform(get("/api/dropdowns/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftModels").isArray())
                .andExpect(jsonPath("$.aircraftManufacturers").isArray())
                .andExpect(jsonPath("$.aircraftForFlights").isArray())
                .andExpect(jsonPath("$.originCities").isArray())
                .andExpect(jsonPath("$.destinationCities").isArray())
                .andExpect(jsonPath("$.routes").isArray())
                .andExpect(jsonPath("$.availableCrew").isArray())
                .andExpect(jsonPath("$.aircraftModels[0]").value("Boeing 737-800"))
                .andExpect(jsonPath("$.aircraftManufacturers[0]").value("Boeing"))
                .andExpect(jsonPath("$.originCities[0]").value("New York"))
                .andExpect(jsonPath("$.destinationCities[0]").value("Los Angeles"));

        // Verify all service methods were called
        verify(aircraftService, times(1)).getDistinctModels();
        verify(aircraftService, times(1)).getDistinctManufacturers();
        verify(aircraftService, times(1)).getAvailableAircraftForFlights();
        verify(routeService, times(1)).getDistinctOriginCities();
        verify(routeService, times(1)).getDistinctDestinationCities();
        verify(routeService, times(1)).getAllRoutes();
        verify(crewService, times(1)).getAvailableCrew();
    }

    @Test
    void getRoutesBetweenCities_Success() throws Exception {
        List<RouteResponse> routes = createSampleRoutes();
        when(routeService.getRoutesBetweenCities("New York", "Los Angeles")).thenReturn(routes);

        mockMvc.perform(get("/api/dropdowns/routes/New York/Los Angeles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].originCity").value("New York"))
                .andExpect(jsonPath("$[0].destinationCity").value("Los Angeles"));

        verify(routeService, times(1)).getRoutesBetweenCities("New York", "Los Angeles");
    }

    @Test
    void getRoutesBetweenCities_NoRoutes() throws Exception {
        when(routeService.getRoutesBetweenCities("NonExistent", "City"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dropdowns/routes/NonExistent/City"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(routeService, times(1)).getRoutesBetweenCities("NonExistent", "City");
    }

    @Test
    void getRoutesBetweenCities_WithSpacesInCityNames() throws Exception {
        List<RouteResponse> routes = createSampleRoutes();
        when(routeService.getRoutesBetweenCities("San Francisco", "Las Vegas")).thenReturn(routes);

        mockMvc.perform(get("/api/dropdowns/routes/San Francisco/Las Vegas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        verify(routeService, times(1)).getRoutesBetweenCities("San Francisco", "Las Vegas");
    }

    @Test
    void getCrewByPosition_CoPilot() throws Exception {
        List<CrewResponse> coPilots = createSampleCoPilots();
        when(crewService.getAvailableCrewByPosition("CO_PILOT")).thenReturn(coPilots);

        mockMvc.perform(get("/api/dropdowns/crew/CO_PILOT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].position").value("CO_PILOT"));

        verify(crewService, times(1)).getAvailableCrewByPosition("CO_PILOT");
    }

    @Test
    void getAllDropdownData_PartialFailure() throws Exception {
        // Some services succeed, others return empty lists
        when(aircraftService.getDistinctModels()).thenReturn(Arrays.asList("Boeing 737-800"));
        when(aircraftService.getDistinctManufacturers()).thenReturn(Collections.emptyList());
        when(aircraftService.getAvailableAircraftForFlights()).thenReturn(Collections.emptyList());
        when(routeService.getDistinctOriginCities()).thenReturn(Arrays.asList("New York"));
        when(routeService.getDistinctDestinationCities()).thenReturn(Collections.emptyList());
        when(routeService.getAllRoutes()).thenReturn(Collections.emptyList());
        when(crewService.getAvailableCrew()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/dropdowns/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aircraftModels").isArray())
                .andExpect(jsonPath("$.aircraftModels[0]").value("Boeing 737-800"))
                .andExpect(jsonPath("$.aircraftManufacturers").isEmpty())
                .andExpect(jsonPath("$.aircraftForFlights").isEmpty())
                .andExpect(jsonPath("$.originCities[0]").value("New York"))
                .andExpect(jsonPath("$.destinationCities").isEmpty());

        verify(aircraftService, times(1)).getDistinctModels();
        verify(aircraftService, times(1)).getDistinctManufacturers();
        verify(aircraftService, times(1)).getAvailableAircraftForFlights();
        verify(routeService, times(1)).getDistinctOriginCities();
        verify(routeService, times(1)).getDistinctDestinationCities();
        verify(routeService, times(1)).getAllRoutes();
        verify(crewService, times(1)).getAvailableCrew();
    }

    // Helper methods to create test data
    private List<AircraftResponse> createSampleAircraft() {
        List<AircraftResponse> aircraft = new ArrayList<>();

        AircraftResponse aircraft1 = new AircraftResponse();
        aircraft1.setAircraftId(1L);
        aircraft1.setAircraftCode("B737-001");
        aircraft1.setManufacturer("Boeing");
        aircraft1.setModel("Boeing 737-800");
        aircraft1.setCapacity(180);
        aircraft1.setStatus("AVAILABLE");

        AircraftResponse aircraft2 = new AircraftResponse();
        aircraft2.setAircraftId(2L);
        aircraft2.setAircraftCode("A320-002");
        aircraft2.setManufacturer("Airbus");
        aircraft2.setModel("Airbus A320");
        aircraft2.setCapacity(160);
        aircraft2.setStatus("AVAILABLE");

        aircraft.add(aircraft1);
        aircraft.add(aircraft2);

        return aircraft;
    }

    private List<RouteResponse> createSampleRoutes() {
        List<RouteResponse> routes = new ArrayList<>();

        RouteResponse route1 = new RouteResponse();
        route1.setRouteId(1L);
        route1.setRouteCode("NYC-LAX-001");
        route1.setOriginCity("New York");
        route1.setDestinationCity("Los Angeles");
        route1.setOriginAirport("JFK");
        route1.setDestinationAirport("LAX");
        route1.setDistanceKm(4000);
        route1.setEstimatedDurationMinutes(360);
        route1.setCreatedAt(LocalDateTime.now());

        routes.add(route1);

        return routes;
    }

    private List<CrewResponse> createSampleCrew() {
        List<CrewResponse> crew = new ArrayList<>();

        CrewResponse crew1 = new CrewResponse();
        crew1.setCrewId(1L);
        crew1.setCrewCode("P001");
        crew1.setName("John Smith");
        crew1.setPosition("PILOT");
        crew1.setStatus("AVAILABLE");

        crew.add(crew1);

        return crew;
    }

    private List<CrewResponse> createSampleFlightAttendants() {
        List<CrewResponse> crew = new ArrayList<>();

        CrewResponse crew1 = new CrewResponse();
        crew1.setCrewId(3L);
        crew1.setCrewCode("FA001");
        crew1.setName("Sarah Johnson");
        crew1.setPosition("FLIGHT_ATTENDANT");
        crew1.setStatus("AVAILABLE");

        crew.add(crew1);

        return crew;
    }

    private List<CrewResponse> createSampleCoPilots() {
        List<CrewResponse> crew = new ArrayList<>();

        CrewResponse crew1 = new CrewResponse();
        crew1.setCrewId(2L);
        crew1.setCrewCode("CP001");
        crew1.setName("Mike Davis");
        crew1.setPosition("CO_PILOT");
        crew1.setStatus("AVAILABLE");

        crew.add(crew1);

        return crew;
    }

    private List<CrewResponse> createMixedCrew() {
        List<CrewResponse> crew = new ArrayList<>();

        CrewResponse pilot = new CrewResponse();
        pilot.setCrewId(1L);
        pilot.setCrewCode("P001");
        pilot.setName("John Smith");
        pilot.setPosition("PILOT");
        pilot.setStatus("AVAILABLE");

        CrewResponse attendant = new CrewResponse();
        attendant.setCrewId(2L);
        attendant.setCrewCode("FA001");
        attendant.setName("Sarah Johnson");
        attendant.setPosition("FLIGHT_ATTENDANT");
        attendant.setStatus("AVAILABLE");

        crew.add(pilot);
        crew.add(attendant);

        return crew;
    }
}
