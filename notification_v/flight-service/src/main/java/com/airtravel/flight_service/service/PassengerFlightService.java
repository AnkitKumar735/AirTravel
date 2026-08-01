package com.airtravel.flight_service.service;

import com.airtravel.flight_service.entity.Flight;
import com.airtravel.flight_service.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Passenger Flight Service Implementation
 * Contains business logic for passenger flight search and booking operations
 */
@Service
@Transactional
public class PassengerFlightService implements PassengerFlightServiceInterface {

    @Autowired
    private FlightRepository flightRepository;

    // Allowed sort fields to prevent invalid property errors
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "departureTime", "arrivalTime", "price", "economyPrice", "businessPrice", "firstClassPrice", "flightNumber"
    );

    /**
     * Refresh statuses in bulk (DB-level) to keep consistency across admin & passenger views
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void refreshFlightStatuses() {
        LocalDateTime now = LocalDateTime.now();
        // Bulk queries will update matching rows and clear persistence context (clearAutomatically=true)
        flightRepository.bulkMarkDeparted(now);
        flightRepository.bulkMarkArrived(now);
    }

    @Override
    @Transactional
    public Map<String, Object> searchFlights(String origin, String destination, LocalDate departureDate,
                                             LocalDate returnDate, int passengers, String travelClass,
                                             int page, int size, String sortBy) {
        try {
            // 1. Refresh global statuses so both admin & passenger sides are consistent
            refreshFlightStatuses();

            // 2. Validate inputs
            if (origin == null || destination == null || departureDate == null) {
                return Map.of("success", false, "message", "Origin, destination and departure date are required");
            }
            if (passengers <= 0 || passengers > 9) {
                return Map.of(
                        "success", false,
                        "message", "Number of passengers must be between 1 and 9"
                );
            }

            // Early return: if searching a date strictly before today, return empty results (hide departed flights)
            LocalDate today = LocalDate.now();
            if (departureDate.isBefore(today)) {
                return Map.of(
                        "success", true,
                        "flights", List.of(),
                        "totalElements", 0,
                        "totalPages", 0,
                        "currentPage", page,
                        "pageSize", size,
                        "searchCriteria", Map.of(
                                "origin", origin.toUpperCase(),
                                "destination", destination.toUpperCase(),
                                "departureDate", departureDate,
                                "passengers", passengers,
                                "travelClass", (travelClass == null || travelClass.isBlank()) ? "ECONOMY" : travelClass.toUpperCase(),
                                "sortBy", sortBy == null ? "departureTime" : sortBy
                        )
                );
            }

            // 3. Normalize inputs
            origin = origin.trim().toUpperCase();
            destination = destination.trim().toUpperCase();
            if (travelClass == null || travelClass.isBlank()) travelClass = "ECONOMY"; // default

            // 4. Date range for the departure day (no support for return yet here)
            LocalDateTime startOfDay = departureDate.atStartOfDay();
            LocalDateTime endOfDay = departureDate.atTime(23, 59, 59);

            // 5. Safe sort fallback
            if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
                sortBy = "departureTime"; // default sort
            }
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());

            // 6. Base search (scheduled flights in date window)
            Page<Flight> flightsPage = flightRepository.findAvailableFlights(
                    origin,
                    destination,
                    startOfDay,
                    endOfDay,
                    Flight.FlightStatus.SCHEDULED,
                    pageable
            );

            LocalDateTime now = LocalDateTime.now();
            // 7. Filter flights that are still in the future AND have seats in desired class
            Flight.TravelClass requestedClass;
            try {
                requestedClass = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            } catch (IllegalArgumentException ex) {
                requestedClass = Flight.TravelClass.ECONOMY; // fallback
            }

            // Make variables effectively final for lambda usage
            final Flight.TravelClass requestedClassFinal = requestedClass;
            final int passengersFinal = passengers;
            final LocalDateTime nowFinal = now;

            List<Flight> filtered = flightsPage.getContent().stream()
                    // ensure still scheduled (bulk update already ran) and departure in future
                    .filter(f -> f.getStatus() == Flight.FlightStatus.SCHEDULED && f.getDepartureTime().isAfter(nowFinal))
                    .filter(f -> f.hasAvailableSeats(requestedClassFinal, passengersFinal))
                    .collect(Collectors.toList());

            // 8. Map to search results (no DB writes here)
            List<Map<String, Object>> flightResults = filtered.stream()
                    .map(f -> createFlightSearchResult(f, requestedClassFinal, passengersFinal))
                    .collect(Collectors.toList());

            // 9. Build response (counts reflect filtered list for UX clarity)
            int filteredTotal = flightResults.size();
            int filteredTotalPages = (int) Math.ceil((double) filteredTotal / (double) size);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("flights", flightResults);
            response.put("totalElements", filteredTotal); // use filtered count
            response.put("totalPages", filteredTotalPages);
            response.put("currentPage", page);
            response.put("pageSize", size);
            response.put("searchCriteria", Map.of(
                    "origin", origin,
                    "destination", destination,
                    "departureDate", departureDate,
                    "passengers", passengers,
                    "travelClass", requestedClass.name(),
                    "sortBy", sortBy
            ));

            return response;

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", "Error searching flights: " + e.getMessage()
            );
        }
    }

    @Override
    @Transactional
    public Map<String, Object> getFlightDetails(Long flightId) {
        try {
            // Always refresh statuses first for consistency
            refreshFlightStatuses();

            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found"));

            Map<String, Object> flightDetails = createDetailedFlightInfo(flight);

            boolean canBook = (flight.getStatus() == Flight.FlightStatus.SCHEDULED &&
                    flight.getDepartureTime().isAfter(LocalDateTime.now()));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("flight", flightDetails);
            response.put("canBook", canBook);
            if (!canBook) {
                String reason;
                if (flight.getStatus() != Flight.FlightStatus.SCHEDULED) {
                    reason = "Flight status is " + flight.getStatus() + ", booking not allowed";
                } else if (!flight.getDepartureTime().isAfter(LocalDateTime.now())) {
                    reason = "Flight departure time has already passed";
                } else {
                    reason = "Flight not bookable";
                }
                response.put("reason", reason);
            }
            return response;

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", e.getMessage()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPopularDestinations() {
        try {
            // Popular destinations are based on scheduled flights; refresh to keep accuracy
            refreshFlightStatuses();
            List<Object[]> popularDestinations = flightRepository.findPopularDestinations();

            List<Map<String, Object>> destinations = popularDestinations.stream()
                    .map(dest -> Map.of(
                            "city", dest[0],
                            "flightCount", dest[1]
                    ))
                    .collect(Collectors.toList());

            return Map.of(
                    "success", true,
                    "destinations", destinations
            );

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", e.getMessage()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getFlightClasses(Long flightId) {
        try {
            refreshFlightStatuses();
            Flight flight = flightRepository.findById(flightId)
                    .orElseThrow(() -> new RuntimeException("Flight not found"));

            Map<String, Object> classInfo = flight.getClassAvailability();

            return Map.of(
                    "success", true,
                    "flightId", flightId,
                    "flightNumber", flight.getFlightNumber(),
                    "classes", classInfo
            );

        } catch (Exception e) {
            return Map.of(
                    "success", false,
                    "message", e.getMessage()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Flight> getFlightById(Long flightId) {
        refreshFlightStatuses();
        return flightRepository.findById(flightId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Flight> findAvailableFlights(String origin, String destination,
                                             LocalDateTime startTime, LocalDateTime endTime,
                                             Flight.FlightStatus status, Pageable pageable) {
        refreshFlightStatuses();
        return flightRepository.findAvailableFlights(origin, destination, startTime, endTime, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAvailableSeats(Flight flight, String travelClass, int passengers) {
        if (flight == null) return false;
        // Disallow booking if flight already departed or departure time passed
        if (flight.getStatus() != Flight.FlightStatus.SCHEDULED || !flight.getDepartureTime().isAfter(LocalDateTime.now())) {
            return false;
        }
        try {
            Flight.TravelClass tc = Flight.TravelClass.valueOf(travelClass.toUpperCase());
            return flight.hasAvailableSeats(tc, passengers);
        } catch (IllegalArgumentException e) {
            return flight.hasAvailableSeats(Flight.TravelClass.ECONOMY, passengers);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableSeatsForClass(Flight flight, Flight.TravelClass travelClass) {
        return switch (travelClass) {
            case ECONOMY -> flight.getAvailableEconomySeats();
            case BUSINESS -> flight.getAvailableBusinessSeats();
            case FIRST_CLASS -> flight.getAvailableFirstClassSeats();
        };
    }

    @Override
    public String calculateDuration(LocalDateTime departure, LocalDateTime arrival) {
        if (departure == null || arrival == null) return "N/A";
        long minutes = Duration.between(departure, arrival).toMinutes();
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        return String.format("%dh %dm", hours, remainingMinutes);
    }

    // Helper methods
    private Map<String, Object> createFlightSearchResult(Flight flight, Flight.TravelClass requestedClass, int passengers) {
        Map<String, Object> result = new HashMap<>();
        result.put("flightId", flight.getFlightId());
        result.put("flightNumber", flight.getFlightNumber());
        result.put("origin", flight.getOriginCity());
        result.put("destination", flight.getDestinationCity());
        result.put("departureTime", flight.getDepartureTime());
        result.put("arrivalTime", flight.getArrivalTime());
        result.put("duration", calculateDuration(flight.getDepartureTime(), flight.getArrivalTime()));
        result.put("status", flight.getStatus());
        // Add delay tracking
        result.put("originalDepartureTime", flight.getOriginalDepartureTime());
        result.put("delayMinutes", flight.getDelayMinutes());
        result.put("aircraft", flight.getAircraft() != null ?
                Map.of("model", flight.getAircraft().getModel(),
                        "manufacturer", flight.getAircraft().getManufacturer()) : null);

        result.put("selectedClass", requestedClass.getDisplayName());
        result.put("pricePerSeat", flight.getPriceForClass(requestedClass));
        result.put("totalPrice", flight.getPriceForClass(requestedClass).multiply(java.math.BigDecimal.valueOf(passengers)));
        result.put("availableSeats", getAvailableSeatsForClass(flight, requestedClass));

        boolean canBook = flight.getStatus() == Flight.FlightStatus.SCHEDULED &&
                flight.getDepartureTime().isAfter(LocalDateTime.now()) &&
                flight.hasAvailableSeats(requestedClass, passengers);
        result.put("canBook", canBook);

        result.put("classOptions", flight.getClassAvailability());
        return result;
    }

    private Map<String, Object> createDetailedFlightInfo(Flight flight) {
        Map<String, Object> details = new HashMap<>();
        details.put("flightId", flight.getFlightId());
        details.put("flightNumber", flight.getFlightNumber());
        details.put("origin", flight.getOriginCity());
        details.put("destination", flight.getDestinationCity());
        details.put("departureTime", flight.getDepartureTime());
        details.put("arrivalTime", flight.getArrivalTime());
        details.put("duration", calculateDuration(flight.getDepartureTime(), flight.getArrivalTime()));
        details.put("status", flight.getStatus());
        details.put("canBook", flight.getStatus() == Flight.FlightStatus.SCHEDULED && flight.getDepartureTime().isAfter(LocalDateTime.now()));
        // Add delay tracking
        details.put("originalDepartureTime", flight.getOriginalDepartureTime());
        details.put("delayMinutes", flight.getDelayMinutes());

        if (flight.getAircraft() != null) {
            details.put("aircraft", Map.of(
                    "model", flight.getAircraft().getModel(),
                    "manufacturer", flight.getAircraft().getManufacturer(),
                    "capacity", flight.getAircraft().getCapacity()
            ));
        }

        details.put("classAvailability", flight.getClassAvailability());
        return details;
    }
}
