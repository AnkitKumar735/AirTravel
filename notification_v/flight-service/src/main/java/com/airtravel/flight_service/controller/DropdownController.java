package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.AircraftResponse;
import com.airtravel.flight_service.dto.CrewResponse;
import com.airtravel.flight_service.dto.RouteResponse;
import com.airtravel.flight_service.service.AircraftService;
import com.airtravel.flight_service.service.CrewServiceInterface;
import com.airtravel.flight_service.service.RouteServiceInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for providing dropdown data to the frontend
 * Industry standard: All dropdown options should come from backend APIs
 */
@RestController
@RequestMapping("/api/dropdowns")
public class DropdownController {

    @Autowired
    private AircraftService aircraftService;

    @Autowired
    private RouteServiceInterface routeService;

    @Autowired
    private CrewServiceInterface crewService;

    /**
     * Get all available aircraft models for dropdown
     */
    @GetMapping("/aircraft-models")
    public ResponseEntity<List<String>> getAircraftModels() {
        List<String> models = aircraftService.getDistinctModels();
        return ResponseEntity.ok(models);
    }

    /**
     * Get all available aircraft manufacturers for dropdown
     */
    @GetMapping("/aircraft-manufacturers")
    public ResponseEntity<List<String>> getAircraftManufacturers() {
        List<String> manufacturers = aircraftService.getDistinctManufacturers();
        return ResponseEntity.ok(manufacturers);
    }

    /**
     * Get all configured aircraft available for flight creation
     */
    @GetMapping("/aircraft-for-flights")
    public ResponseEntity<List<AircraftResponse>> getAircraftForFlights() {
        List<AircraftResponse> aircraft = aircraftService.getAvailableAircraftForFlights();
        return ResponseEntity.ok(aircraft);
    }

    /**
     * Get all available aircraft for seat configuration
     */
    @GetMapping("/aircraft-for-configuration")
    public ResponseEntity<List<AircraftResponse>> getAircraftForConfiguration() {
        List<AircraftResponse> aircraft = aircraftService.getAvailableAircraftForConfiguration();
        return ResponseEntity.ok(aircraft);
    }

    /**
     * Get all origin cities for dropdown
     */
    @GetMapping("/origin-cities")
    public ResponseEntity<List<String>> getOriginCities() {
        List<String> cities = routeService.getDistinctOriginCities();
        return ResponseEntity.ok(cities);
    }

    /**
     * Get all destination cities for dropdown
     */
    @GetMapping("/destination-cities")
    public ResponseEntity<List<String>> getDestinationCities() {
        List<String> cities = routeService.getDistinctDestinationCities();
        return ResponseEntity.ok(cities);
    }

    /**
     * Get all available routes for dropdown
     */
    @GetMapping("/routes")
    public ResponseEntity<List<RouteResponse>> getRoutes() {
        List<RouteResponse> routes = routeService.getAllRoutes();
        return ResponseEntity.ok(routes);
    }

    /**
     * Get available crew by position for dropdown
     */
    @GetMapping("/crew/{position}")
    public ResponseEntity<List<CrewResponse>> getCrewByPosition(@PathVariable String position) {
        try {
            List<CrewResponse> crew = crewService.getAvailableCrewByPosition(position);
            return ResponseEntity.ok(crew);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get all available crew for dropdown
     */
    @GetMapping("/crew")
    public ResponseEntity<List<CrewResponse>> getAvailableCrew() {
        List<CrewResponse> crew = crewService.getAvailableCrew();
        return ResponseEntity.ok(crew);
    }

    /**
     * Get all dropdown data in one call to reduce API requests
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllDropdownData() {
        Map<String, Object> dropdownData = new HashMap<>();

        dropdownData.put("aircraftModels", aircraftService.getDistinctModels());
        dropdownData.put("aircraftManufacturers", aircraftService.getDistinctManufacturers());
        dropdownData.put("aircraftForFlights", aircraftService.getAvailableAircraftForFlights());
        dropdownData.put("originCities", routeService.getDistinctOriginCities());
        dropdownData.put("destinationCities", routeService.getDistinctDestinationCities());
        dropdownData.put("routes", routeService.getAllRoutes());
        dropdownData.put("availableCrew", crewService.getAvailableCrew());

        return ResponseEntity.ok(dropdownData);
    }

    /**
     * Get routes between specific cities
     */
    @GetMapping("/routes/{origin}/{destination}")
    public ResponseEntity<List<RouteResponse>> getRoutesBetweenCities(
            @PathVariable String origin,
            @PathVariable String destination) {
        List<RouteResponse> routes = routeService.getRoutesBetweenCities(origin, destination);
        return ResponseEntity.ok(routes);
    }
}
