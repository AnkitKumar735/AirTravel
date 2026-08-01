package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.service.PassengerFlightServiceInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for PassengerFlightController
 */
@ExtendWith(MockitoExtension.class)
class PassengerFlightControllerTest {

    @Mock
    private PassengerFlightServiceInterface passengerFlightService;

    @InjectMocks
    private PassengerFlightController passengerFlightController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(passengerFlightController).build();
    }

    @Test
    void searchFlights_Success() throws Exception {
        // Prepare test data
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("message", "Flights found successfully");
        successResult.put("flights", createSampleFlights());
        successResult.put("totalElements", 5);
        successResult.put("totalPages", 1);
        successResult.put("currentPage", 0);
        successResult.put("pageSize", 10);

        when(passengerFlightService.searchFlights(
                "New York", "Los Angeles", LocalDate.of(2025, 10, 15),
                null, 1, "ECONOMY", 0, 10, "departureTime"))
                .thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "2025-10-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Flights found successfully"))
                .andExpect(jsonPath("$.flights").isArray())
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(1));

        verify(passengerFlightService, times(1)).searchFlights(
                "New York", "Los Angeles", LocalDate.of(2025, 10, 15),
                null, 1, "ECONOMY", 0, 10, "departureTime");
    }

    @Test
    void searchFlights_WithAllParameters() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("flights", createSampleFlights());
        successResult.put("totalElements", 3);

        when(passengerFlightService.searchFlights(
                "New York", "Los Angeles", LocalDate.of(2025, 10, 15),
                LocalDate.of(2025, 10, 25), 2, "BUSINESS", 1, 5, "price"))
                .thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "2025-10-15")
                        .param("returnDate", "2025-10-25")
                        .param("passengers", "2")
                        .param("travelClass", "BUSINESS")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalElements").value(3));

        verify(passengerFlightService, times(1)).searchFlights(
                "New York", "Los Angeles", LocalDate.of(2025, 10, 15),
                LocalDate.of(2025, 10, 25), 2, "BUSINESS", 1, 5, "price");
    }

    @Test
    void searchFlights_NoFlightsFound() throws Exception {
        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "No flights found for the given criteria");
        failureResult.put("flights", Collections.emptyList());

        when(passengerFlightService.searchFlights(
                anyString(), anyString(), any(LocalDate.class), isNull(),
                anyInt(), anyString(), anyInt(), anyInt(), anyString()))
                .thenReturn(failureResult);

        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "NonExistent")
                        .param("destination", "City")
                        .param("departureDate", "2025-12-31"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("No flights found for the given criteria"));

        verify(passengerFlightService, times(1)).searchFlights(
                anyString(), anyString(), any(LocalDate.class), isNull(),
                anyInt(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    void searchFlights_InvalidDate() throws Exception {
        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "New York")
                        .param("destination", "Los Angeles")
                        .param("departureDate", "invalid-date"))
                .andExpect(status().isBadRequest());

        verify(passengerFlightService, never()).searchFlights(
                anyString(), anyString(), any(), any(), anyInt(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    void searchFlights_MissingRequiredParams() throws Exception {
        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "New York"))
                .andExpect(status().isBadRequest());

        verify(passengerFlightService, never()).searchFlights(
                anyString(), anyString(), any(), any(), anyInt(), anyString(), anyInt(), anyInt(), anyString());
    }

    @Test
    void getFlightDetails_Success() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("flight", createSampleFlightDetails());
        successResult.put("classAvailability", createClassAvailability());

        when(passengerFlightService.getFlightDetails(1L)).thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.flight").exists())
                .andExpect(jsonPath("$.classAvailability").exists())
                .andExpect(jsonPath("$.flight.flightNumber").value("AA101"));

        verify(passengerFlightService, times(1)).getFlightDetails(1L);
    }

    @Test
    void getFlightDetails_FlightNotFound() throws Exception {
        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Flight not found");

        when(passengerFlightService.getFlightDetails(999L)).thenReturn(failureResult);

        mockMvc.perform(get("/api/passenger/flights/999/details"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Flight not found"));

        verify(passengerFlightService, times(1)).getFlightDetails(999L);
    }

    @Test
    void getFlightDetails_InvalidFlightId() throws Exception {
        mockMvc.perform(get("/api/passenger/flights/invalid/details"))
                .andExpect(status().isBadRequest());

        verify(passengerFlightService, never()).getFlightDetails(anyLong());
    }

    @Test
    void getPopularDestinations_Success() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("destinations", createPopularDestinations());
        successResult.put("message", "Popular destinations retrieved successfully");

        when(passengerFlightService.getPopularDestinations()).thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/destinations/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.destinations").isArray())
                .andExpect(jsonPath("$.destinations[0].city").value("Los Angeles"))
                .andExpect(jsonPath("$.destinations[0].country").value("USA"));

        verify(passengerFlightService, times(1)).getPopularDestinations();
    }

    @Test
    void getPopularDestinations_Empty() throws Exception {
        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "No popular destinations available");
        failureResult.put("destinations", Collections.emptyList());

        when(passengerFlightService.getPopularDestinations()).thenReturn(failureResult);

        mockMvc.perform(get("/api/passenger/flights/destinations/popular"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("No popular destinations available"));

        verify(passengerFlightService, times(1)).getPopularDestinations();
    }

    @Test
    void getFlightClasses_Success() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("classes", createFlightClasses());
        successResult.put("flightId", 1L);

        when(passengerFlightService.getFlightClasses(1L)).thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/1/classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.classes").isArray())
                .andExpect(jsonPath("$.classes[0].className").value("ECONOMY"))
                .andExpect(jsonPath("$.classes[0].price").value(299.99))
                .andExpect(jsonPath("$.flightId").value(1));

        verify(passengerFlightService, times(1)).getFlightClasses(1L);
    }

    @Test
    void getFlightClasses_FlightNotFound() throws Exception {
        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Flight not found or no classes available");

        when(passengerFlightService.getFlightClasses(999L)).thenReturn(failureResult);

        mockMvc.perform(get("/api/passenger/flights/999/classes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Flight not found or no classes available"));

        verify(passengerFlightService, times(1)).getFlightClasses(999L);
    }

    @Test
    void getFlightClasses_InvalidFlightId() throws Exception {
        mockMvc.perform(get("/api/passenger/flights/invalid/classes"))
                .andExpect(status().isBadRequest());

        verify(passengerFlightService, never()).getFlightClasses(anyLong());
    }

//    @Test
//    void searchFlights_WithFirstClassFilter() throws Exception {
//        Map<String, Object> successResult = new HashMap<>();
//        successResult.put("success", true);
//        successResult.put("flights", createSampleFlights());
//
//        when(passengerFlightService.searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                1, "FIRST_CLASS", 0, 10, "departureTime"))
//                .thenReturn(successResult);
//
//        mockMvc.perform(get("/api/passenger/flights/search")
//                        .param("origin", "New York")
//                        .param("destination", "Los Angeles")
//                        .param("departureDate", "2025-10-15")
//                        .param("travelClass", "FIRST_CLASS"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true));
//
//        verify(passengerFlightService, times(1)).searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                1, "FIRST_CLASS", 0, 10, "departureTime");
//    }

//    @Test
//    void searchFlights_WithMultiplePassengers() throws Exception {
//        Map<String, Object> successResult = new HashMap<>();
//        successResult.put("success", true);
//        successResult.put("flights", createSampleFlights());
//        successResult.put("passengerCount", 4);
//
//        when(passengerFlightService.searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                4, anyString(), anyInt(), anyInt(), anyString()))
//                .thenReturn(successResult);
//
//        mockMvc.perform(get("/api/passenger/flights/search")
//                        .param("origin", "Chicago")
//                        .param("destination", "Miami")
//                        .param("departureDate", "2025-11-20")
//                        .param("passengers", "4"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.passengerCount").value(4));
//
//        verify(passengerFlightService, times(1)).searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                4, anyString(), anyInt(), anyInt(), anyString());
//    }

//    @Test
//    void searchFlights_SortByPrice() throws Exception {
//        Map<String, Object> successResult = new HashMap<>();
//        successResult.put("success", true);
//        successResult.put("flights", createSampleFlights());
//        successResult.put("sortBy", "price");
//
//        when(passengerFlightService.searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                anyInt(), anyString(), anyInt(), anyInt(), "price"))
//                .thenReturn(successResult);
//
//        mockMvc.perform(get("/api/passenger/flights/search")
//                        .param("origin", "Boston")
//                        .param("destination", "Seattle")
//                        .param("departureDate", "2025-12-01")
//                        .param("sortBy", "price"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.sortBy").value("price"));
//
//        verify(passengerFlightService, times(1)).searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                anyInt(), anyString(), anyInt(), anyInt(), "price");
//    }

    @Test
    void searchFlights_RoundTrip() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("outboundFlights", createSampleFlights());
        successResult.put("returnFlights", createSampleFlights());
        successResult.put("tripType", "ROUND_TRIP");

        when(passengerFlightService.searchFlights(
                anyString(), anyString(), any(LocalDate.class), any(LocalDate.class),
                anyInt(), anyString(), anyInt(), anyInt(), anyString()))
                .thenReturn(successResult);

        mockMvc.perform(get("/api/passenger/flights/search")
                        .param("origin", "New York")
                        .param("destination", "London")
                        .param("departureDate", "2025-10-15")
                        .param("returnDate", "2025-10-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.tripType").value("ROUND_TRIP"))
                .andExpect(jsonPath("$.outboundFlights").exists())
                .andExpect(jsonPath("$.returnFlights").exists());

        verify(passengerFlightService, times(1)).searchFlights(
                anyString(), anyString(), any(LocalDate.class), any(LocalDate.class),
                anyInt(), anyString(), anyInt(), anyInt(), anyString());
    }

//    @Test
//    void searchFlights_PaginationAndSorting() throws Exception {
//        Map<String, Object> successResult = new HashMap<>();
//        successResult.put("success", true);
//        successResult.put("flights", createSampleFlights());
//        successResult.put("currentPage", 2);
//        successResult.put("totalPages", 5);
//        successResult.put("totalElements", 50);
//
//        when(passengerFlightService.searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                anyInt(), anyString(), 2, 15, "duration"))
//                .thenReturn(successResult);
//
//        mockMvc.perform(get("/api/passenger/flights/search")
//                        .param("origin", "Dallas")
//                        .param("destination", "Denver")
//                        .param("departureDate", "2025-11-15")
//                        .param("page", "2")
//                        .param("size", "15")
//                        .param("sortBy", "duration"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.success").value(true))
//                .andExpect(jsonPath("$.currentPage").value(2))
//                .andExpect(jsonPath("$.totalPages").value(5))
//                .andExpect(jsonPath("$.totalElements").value(50));
//
//        verify(passengerFlightService, times(1)).searchFlights(
//                anyString(), anyString(), any(LocalDate.class), isNull(),
//                anyInt(), anyString(), 2, 15, "duration");
//    }

    // Helper methods to create test data
    private List<Map<String, Object>> createSampleFlights() {
        List<Map<String, Object>> flights = new ArrayList<>();

        Map<String, Object> flight1 = new HashMap<>();
        flight1.put("flightId", 1L);
        flight1.put("flightNumber", "AA101");
        flight1.put("origin", "New York");
        flight1.put("destination", "Los Angeles");
        flight1.put("departureTime", "2025-10-15T08:00:00");
        flight1.put("arrivalTime", "2025-10-15T11:30:00");
        flight1.put("price", 299.99);
        flight1.put("availableSeats", 45);

        Map<String, Object> flight2 = new HashMap<>();
        flight2.put("flightId", 2L);
        flight2.put("flightNumber", "DL205");
        flight2.put("origin", "New York");
        flight2.put("destination", "Los Angeles");
        flight2.put("departureTime", "2025-10-15T14:00:00");
        flight2.put("arrivalTime", "2025-10-15T17:30:00");
        flight2.put("price", 349.99);
        flight2.put("availableSeats", 32);

        flights.add(flight1);
        flights.add(flight2);

        return flights;
    }

    private Map<String, Object> createSampleFlightDetails() {
        Map<String, Object> flight = new HashMap<>();
        flight.put("flightId", 1L);
        flight.put("flightNumber", "AA101");
        flight.put("origin", "New York");
        flight.put("destination", "Los Angeles");
        flight.put("departureTime", "2025-10-15T08:00:00");
        flight.put("arrivalTime", "2025-10-15T11:30:00");
        flight.put("aircraft", "Boeing 737-800");
        flight.put("duration", "5h 30m");
        return flight;
    }

    private Map<String, Object> createClassAvailability() {
        Map<String, Object> availability = new HashMap<>();
        availability.put("economy", Map.of("available", 45, "price", 299.99));
        availability.put("business", Map.of("available", 12, "price", 599.99));
        availability.put("firstClass", Map.of("available", 8, "price", 1199.99));
        return availability;
    }

    private List<Map<String, Object>> createPopularDestinations() {
        List<Map<String, Object>> destinations = new ArrayList<>();

        Map<String, Object> dest1 = new HashMap<>();
        dest1.put("city", "Los Angeles");
        dest1.put("country", "USA");
        dest1.put("flightCount", 156);
        dest1.put("averagePrice", 325.50);

        Map<String, Object> dest2 = new HashMap<>();
        dest2.put("city", "London");
        dest2.put("country", "UK");
        dest2.put("flightCount", 89);
        dest2.put("averagePrice", 785.99);

        destinations.add(dest1);
        destinations.add(dest2);

        return destinations;
    }

    private List<Map<String, Object>> createFlightClasses() {
        List<Map<String, Object>> classes = new ArrayList<>();

        Map<String, Object> economy = new HashMap<>();
        economy.put("className", "ECONOMY");
        economy.put("price", 299.99);
        economy.put("availableSeats", 45);
        economy.put("features", List.of("Standard seat", "In-flight meal", "Entertainment"));

        Map<String, Object> business = new HashMap<>();
        business.put("className", "BUSINESS");
        business.put("price", 599.99);
        business.put("availableSeats", 12);
        business.put("features", List.of("Premium seat", "Priority boarding", "Lounge access"));

        Map<String, Object> firstClass = new HashMap<>();
        firstClass.put("className", "FIRST_CLASS");
        firstClass.put("price", 1199.99);
        firstClass.put("availableSeats", 8);
        firstClass.put("features", List.of("Luxury suite", "Gourmet dining", "Personal service"));

        classes.add(economy);
        classes.add(business);
        classes.add(firstClass);

        return classes;
    }
}
