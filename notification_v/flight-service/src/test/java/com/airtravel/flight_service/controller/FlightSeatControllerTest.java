package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.service.FlightSeatServiceInterface;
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

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for FlightSeatController
 */
@ExtendWith(MockitoExtension.class)
class FlightSeatControllerTest {

    @Mock
    private FlightSeatServiceInterface flightSeatService;

    @InjectMocks
    private FlightSeatController flightSeatController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(flightSeatController)
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_Success_Admin() throws Exception {
        // Prepare test data
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "ECONOMY");
        request.put("seatsToBook", 2);

        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("message", "Seats booked successfully");
        successResult.put("flightId", 1L);
        successResult.put("travelClass", "ECONOMY");
        successResult.put("seatsBooked", 2);
        successResult.put("remainingSeats", 148);

        when(flightSeatService.bookSeats(1L, "ECONOMY", 2)).thenReturn(successResult);

        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Seats booked successfully"))
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.travelClass").value("ECONOMY"))
                .andExpect(jsonPath("$.seatsBooked").value(2))
                .andExpect(jsonPath("$.remainingSeats").value(148));

        verify(flightSeatService, times(1)).bookSeats(1L, "ECONOMY", 2);
    }

    @Test
    @WithMockUser(roles = "PASSENGER")
    void bookSeats_Success_Passenger() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "BUSINESS");
        request.put("seatsToBook", 1);

        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("message", "Seats booked successfully");
        successResult.put("flightId", 1L);
        successResult.put("travelClass", "BUSINESS");
        successResult.put("seatsBooked", 1);
        successResult.put("remainingSeats", 29);

        when(flightSeatService.bookSeats(1L, "BUSINESS", 1)).thenReturn(successResult);

        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.travelClass").value("BUSINESS"))
                .andExpect(jsonPath("$.seatsBooked").value(1));

        verify(flightSeatService, times(1)).bookSeats(1L, "BUSINESS", 1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_InsufficientSeats() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "FIRST_CLASS");
        request.put("seatsToBook", 25);

        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Insufficient seats available");
        failureResult.put("availableSeats", 20);
        failureResult.put("requestedSeats", 25);

        when(flightSeatService.bookSeats(1L, "FIRST_CLASS", 25)).thenReturn(failureResult);

        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Insufficient seats available"))
                .andExpect(jsonPath("$.availableSeats").value(20))
                .andExpect(jsonPath("$.requestedSeats").value(25));

        verify(flightSeatService, times(1)).bookSeats(1L, "FIRST_CLASS", 25);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_FlightNotFound() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "ECONOMY");
        request.put("seatsToBook", 2);

        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Flight not found");

        when(flightSeatService.bookSeats(999L, "ECONOMY", 2)).thenReturn(failureResult);

        mockMvc.perform(post("/api/flights/999/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Flight not found"));

        verify(flightSeatService, times(1)).bookSeats(999L, "ECONOMY", 2);
    }

//    @Test
//    void bookSeats_Unauthorized() throws Exception {
//        Map<String, Object> request = new HashMap<>();
//        request.put("travelClass", "ECONOMY");
//        request.put("seatsToBook", 2);
//
//        mockMvc.perform(post("/api/flights/1/book-seats")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isForbidden());
//
//        verify(flightSeatService, never()).bookSeats(anyLong(), anyString(), anyInt());
//    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void releaseSeats_Success() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "ECONOMY");
        request.put("seatsToRelease", 3);

        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("message", "Seats released successfully");
        successResult.put("flightId", 1L);
        successResult.put("travelClass", "ECONOMY");
        successResult.put("seatsReleased", 3);
        successResult.put("availableSeats", 153);

        when(flightSeatService.releaseSeats(1L, "ECONOMY", 3)).thenReturn(successResult);

        mockMvc.perform(post("/api/flights/1/release-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Seats released successfully"))
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.travelClass").value("ECONOMY"))
                .andExpect(jsonPath("$.seatsReleased").value(3))
                .andExpect(jsonPath("$.availableSeats").value(153));

        verify(flightSeatService, times(1)).releaseSeats(1L, "ECONOMY", 3);
    }

    @Test
    @WithMockUser(roles = "PASSENGER")
    void releaseSeats_InvalidRequest() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "BUSINESS");
        request.put("seatsToRelease", -1);

        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Invalid seat count. Must be positive number");

        when(flightSeatService.releaseSeats(1L, "BUSINESS", -1)).thenReturn(failureResult);

        mockMvc.perform(post("/api/flights/1/release-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid seat count. Must be positive number"));

        verify(flightSeatService, times(1)).releaseSeats(1L, "BUSINESS", -1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void releaseSeats_ExceedsBookedSeats() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "FIRST_CLASS");
        request.put("seatsToRelease", 10);

        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Cannot release more seats than booked");
        failureResult.put("bookedSeats", 5);
        failureResult.put("requestedToRelease", 10);

        when(flightSeatService.releaseSeats(1L, "FIRST_CLASS", 10)).thenReturn(failureResult);

        mockMvc.perform(post("/api/flights/1/release-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot release more seats than booked"))
                .andExpect(jsonPath("$.bookedSeats").value(5))
                .andExpect(jsonPath("$.requestedToRelease").value(10));

        verify(flightSeatService, times(1)).releaseSeats(1L, "FIRST_CLASS", 10);
    }

//    @Test
//    void releaseSeats_Unauthorized() throws Exception {
//        Map<String, Object> request = new HashMap<>();
//        request.put("travelClass", "ECONOMY");
//        request.put("seatsToRelease", 2);
//
//        mockMvc.perform(post("/api/flights/1/release-seats")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isForbidden());
//
//        verify(flightSeatService, never()).releaseSeats(anyLong(), anyString(), anyInt());
//    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getFlightDetailsForBooking_Success() throws Exception {
        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("flightId", 1L);
        successResult.put("flightNumber", "AA101");
        successResult.put("originCity", "New York");
        successResult.put("destinationCity", "Los Angeles");
        successResult.put("departureTime", "2025-10-15T08:00:00");
        successResult.put("arrivalTime", "2025-10-15T11:30:00");

        Map<String, Object> seatInfo = new HashMap<>();
        seatInfo.put("economy", Map.of("totalSeats", 150, "availableSeats", 145, "price", 299.99));
        seatInfo.put("business", Map.of("totalSeats", 30, "availableSeats", 28, "price", 599.99));
        seatInfo.put("firstClass", Map.of("totalSeats", 20, "availableSeats", 18, "price", 1199.99));
        successResult.put("seatInfo", seatInfo);

        when(flightSeatService.getFlightDetailsForBooking(1L)).thenReturn(successResult);

        mockMvc.perform(get("/api/flights/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.flightNumber").value("AA101"))
                .andExpect(jsonPath("$.originCity").value("New York"))
                .andExpect(jsonPath("$.destinationCity").value("Los Angeles"))
                .andExpect(jsonPath("$.seatInfo").exists())
                .andExpect(jsonPath("$.seatInfo.economy.totalSeats").value(150))
                .andExpect(jsonPath("$.seatInfo.business.availableSeats").value(28))
                .andExpect(jsonPath("$.seatInfo.firstClass.price").value(1199.99));

        verify(flightSeatService, times(1)).getFlightDetailsForBooking(1L);
    }

    @Test
    @WithMockUser(roles = "PASSENGER")
    void getFlightDetailsForBooking_FlightNotFound() throws Exception {
        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Flight not found");

        when(flightSeatService.getFlightDetailsForBooking(999L)).thenReturn(failureResult);

        mockMvc.perform(get("/api/flights/999/details"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Flight not found"));

        verify(flightSeatService, times(1)).getFlightDetailsForBooking(999L);
    }

//    @Test
//    void getFlightDetailsForBooking_Unauthorized() throws Exception {
//        mockMvc.perform(get("/api/flights/1/details"))
//                .andExpect(status().isForbidden());
//
//        verify(flightSeatService, never()).getFlightDetailsForBooking(anyLong());
//    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void checkSeatAvailability_Available() throws Exception {
        when(flightSeatService.checkSeatAvailability(1L, "ECONOMY", 5)).thenReturn(true);
        when(flightSeatService.getAvailableSeatsForClass(1L, "ECONOMY")).thenReturn(145);

        mockMvc.perform(get("/api/flights/1/availability")
                        .param("travelClass", "ECONOMY")
                        .param("seatsNeeded", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.travelClass").value("ECONOMY"))
                .andExpect(jsonPath("$.seatsNeeded").value(5))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.availableSeats").value(145));

        verify(flightSeatService, times(1)).checkSeatAvailability(1L, "ECONOMY", 5);
        verify(flightSeatService, times(1)).getAvailableSeatsForClass(1L, "ECONOMY");
    }

    @Test
    @WithMockUser(roles = "PASSENGER")
    void checkSeatAvailability_NotAvailable() throws Exception {
        when(flightSeatService.checkSeatAvailability(1L, "BUSINESS", 35)).thenReturn(false);
        when(flightSeatService.getAvailableSeatsForClass(1L, "BUSINESS")).thenReturn(28);

        mockMvc.perform(get("/api/flights/1/availability")
                        .param("travelClass", "BUSINESS")
                        .param("seatsNeeded", "35"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.flightId").value(1))
                .andExpect(jsonPath("$.travelClass").value("BUSINESS"))
                .andExpect(jsonPath("$.seatsNeeded").value(35))
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.availableSeats").value(28));

        verify(flightSeatService, times(1)).checkSeatAvailability(1L, "BUSINESS", 35);
        verify(flightSeatService, times(1)).getAvailableSeatsForClass(1L, "BUSINESS");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void checkSeatAvailability_FirstClass() throws Exception {
        when(flightSeatService.checkSeatAvailability(1L, "FIRST_CLASS", 2)).thenReturn(true);
        when(flightSeatService.getAvailableSeatsForClass(1L, "FIRST_CLASS")).thenReturn(18);

        mockMvc.perform(get("/api/flights/1/availability")
                        .param("travelClass", "FIRST_CLASS")
                        .param("seatsNeeded", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.travelClass").value("FIRST_CLASS"))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.availableSeats").value(18));

        verify(flightSeatService, times(1)).checkSeatAvailability(1L, "FIRST_CLASS", 2);
        verify(flightSeatService, times(1)).getAvailableSeatsForClass(1L, "FIRST_CLASS");
    }

//    @Test
//    void checkSeatAvailability_Unauthorized() throws Exception {
//        mockMvc.perform(get("/api/flights/1/availability")
//                        .param("travelClass", "ECONOMY")
//                        .param("seatsNeeded", "2"))
//                .andExpect(status().isForbidden());
//
//        verify(flightSeatService, never()).checkSeatAvailability(anyLong(), anyString(), anyInt());
//        verify(flightSeatService, never()).getAvailableSeatsForClass(anyLong(), anyString());
//    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void checkSeatAvailability_MissingParameters() throws Exception {
        mockMvc.perform(get("/api/flights/1/availability")
                        .param("travelClass", "ECONOMY"))
                .andExpect(status().isBadRequest());

        verify(flightSeatService, never()).checkSeatAvailability(anyLong(), anyString(), anyInt());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_InvalidJson() throws Exception {
        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andExpect(status().isBadRequest());

        verify(flightSeatService, never()).bookSeats(anyLong(), anyString(), anyInt());
    }

//    @Test
//    @WithMockUser(roles = "PASSENGER")
//    void bookSeats_MissingTravelClass() throws Exception {
//        Map<String, Object> request = new HashMap<>();
//        request.put("seatsToBook", 2);
//
//        mockMvc.perform(post("/api/flights/1/book-seats")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk()); // Controller doesn't validate, service layer handles null values
//
//        verify(flightSeatService, times(1)).bookSeats(1L, null, 2);
//    }
//
//    @Test
//    @WithMockUser(roles = "ADMIN")
//    void releaseSeats_MissingSeatsToRelease() throws Exception {
//        Map<String, Object> request = new HashMap<>();
//        request.put("travelClass", "ECONOMY");
//
//        mockMvc.perform(post("/api/flights/1/release-seats")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk()); // Controller doesn't validate, service layer handles null values
//
//        verify(flightSeatService, times(1)).releaseSeats(1L, "ECONOMY", null);
//    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_ZeroSeats() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "ECONOMY");
        request.put("seatsToBook", 0);

        Map<String, Object> failureResult = new HashMap<>();
        failureResult.put("success", false);
        failureResult.put("message", "Number of seats must be greater than 0");

        when(flightSeatService.bookSeats(1L, "ECONOMY", 0)).thenReturn(failureResult);

        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Number of seats must be greater than 0"));

        verify(flightSeatService, times(1)).bookSeats(1L, "ECONOMY", 0);
    }

    @Test
    @WithMockUser(roles = "PASSENGER")
    void checkSeatAvailability_InvalidTravelClass() throws Exception {
        when(flightSeatService.checkSeatAvailability(1L, "INVALID_CLASS", 2)).thenReturn(false);
        when(flightSeatService.getAvailableSeatsForClass(1L, "INVALID_CLASS")).thenReturn(0);

        mockMvc.perform(get("/api/flights/1/availability")
                        .param("travelClass", "INVALID_CLASS")
                        .param("seatsNeeded", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.travelClass").value("INVALID_CLASS"))
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.availableSeats").value(0));

        verify(flightSeatService, times(1)).checkSeatAvailability(1L, "INVALID_CLASS", 2);
        verify(flightSeatService, times(1)).getAvailableSeatsForClass(1L, "INVALID_CLASS");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void bookSeats_LargeNumberOfSeats() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("travelClass", "ECONOMY");
        request.put("seatsToBook", 100);

        Map<String, Object> successResult = new HashMap<>();
        successResult.put("success", true);
        successResult.put("message", "Seats booked successfully");
        successResult.put("seatsBooked", 100);
        successResult.put("remainingSeats", 50);

        when(flightSeatService.bookSeats(1L, "ECONOMY", 100)).thenReturn(successResult);

        mockMvc.perform(post("/api/flights/1/book-seats")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.seatsBooked").value(100))
                .andExpect(jsonPath("$.remainingSeats").value(50));

        verify(flightSeatService, times(1)).bookSeats(1L, "ECONOMY", 100);
    }
}
