package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.FlightRequest;
import com.airtravel.flight_service.dto.FlightResponse;
import com.airtravel.flight_service.entity.*;
import com.airtravel.flight_service.repository.*;
import com.airtravel.flight_service.mapper.FlightMapper;
import com.airtravel.flight_service.notification.NotificationPublisher;
import com.airtravel.flight_service.notification.NotificationEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Flight Management Service for Epic 2 - Complete Flight Operations
 */
@Service
@Transactional
public class FlightManagementService implements FlightManagementServiceInterface {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AircraftRepository aircraftRepository;

    @Autowired
    private CrewRepository crewRepository;

    @Autowired
    private RouteRepository routeRepository;

    @Autowired
    private FlightMapper flightMapper;

    @Autowired
    private NotificationPublisher notificationPublisher;

    /**
     * Centralized status refresh to ensure admin views match passenger view and DB reality.
     * Uses bulk update queries (clearAutomatically=true) to update SCHEDULED->DEPARTED and DEPARTED->ARRIVED.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    private void refreshFlightStatuses() {
        LocalDateTime now = LocalDateTime.now();
        flightRepository.bulkMarkDeparted(now);
        flightRepository.bulkMarkArrived(now);
    }

    /**
     * Story 2.1.1: Create new flight with crew assignment
     */
    public FlightResponse createFlight(FlightRequest request, Long adminId) {
        refreshFlightStatuses();
        // Validate flight number uniqueness first
        if (flightRepository.existsByFlightNumber(request.getFlightNumber())) {
            throw new IllegalArgumentException("Flight number '" + request.getFlightNumber() + "' already exists. Flight numbers must be unique.");
        }

        // Validate aircraft first and ensure it has proper seat configuration
        if (request.getAircraftId() != null) {
            Aircraft aircraft = aircraftRepository.findById(request.getAircraftId())
                    .orElseThrow(() -> new RuntimeException("Aircraft not found"));
            if (aircraft.getStatus() != Aircraft.Status.ACTIVE) {
                throw new IllegalStateException("Aircraft is not ACTIVE for assignment");
            }

            // Check if seat configuration exists and auto-lock if configured but not locked
            if (aircraft.getEconomySeats() != null && aircraft.getBusinessSeats() != null &&
                    aircraft.getFirstClassSeats() != null && !aircraft.getSeatConfigurationLocked()) {
                // Auto-lock seat configuration if it's configured but not locked
                aircraft.setSeatConfigurationLocked(true);
                aircraftRepository.save(aircraft);
            }

            if (!aircraft.getSeatConfigurationLocked()) {
                throw new IllegalStateException("Aircraft seat configuration must be finalized before creating flights. Please configure seats first.");
            }
            // Set total seats from aircraft capacity (read-only field)
            request.setTotalSeats(aircraft.getCapacity());
        } else {
            throw new IllegalArgumentException("Aircraft must be selected for flight creation");
        }

        Flight flight = flightMapper.toEntity(request);
        flight.setCreatedBy(adminId);

        // Assign aircraft (this will use aircraft's predefined seat configuration)
        Aircraft aircraft = aircraftRepository.findById(request.getAircraftId()).get();
        flight.assignAircraft(aircraft);


        // Assign route if provided (overrides origin/destination)
        if (request.getRouteId() != null) {
            Route route = routeRepository.findById(request.getRouteId())
                    .orElseThrow(() -> new RuntimeException("Route not found"));
            flight.assignRoute(route);
        }

        // If route not supplied ensure origin/destination present already from request
        if (flight.getOriginCity() == null || flight.getDestinationCity() == null) {
            throw new IllegalStateException("Origin and destination must be provided if no route is selected");
        }

        // Handle crew assignment if provided
        if (request.getCrewIds() != null && !request.getCrewIds().isEmpty()) {
            assignCrewToFlight(flight, request.getCrewIds());
        }

        Flight savedFlight = flightRepository.save(flight);
        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Enhanced flight editing validation with detailed business rules
     */
    public FlightResponse updateFlight(Long flightId, FlightRequest request) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Capture pre-update snapshot for delay detection & bookings
        Flight.FlightStatus previousStatus = flight.getStatus();
        LocalDateTime previousDeparture = flight.getDepartureTime();
        int bookedEconomy = flight.getEconomySeats() - flight.getAvailableEconomySeats();
        int bookedBusiness = flight.getBusinessSeats() - flight.getAvailableBusinessSeats();
        int bookedFirst = flight.getFirstClassSeats() - flight.getAvailableFirstClassSeats();

        validateFlightEditability(flight);

        boolean aircraftChanging = request.getAircraftId() != null && !request.getAircraftId().equals(flight.getAircraft().getAircraftId());
        if (aircraftChanging) {
            Aircraft newAircraft = aircraftRepository.findById(request.getAircraftId())
                    .orElseThrow(() -> new RuntimeException("Aircraft not found"));
            if (newAircraft.getStatus() != Aircraft.Status.ACTIVE) {
                throw new IllegalStateException("Aircraft is not ACTIVE for assignment");
            }
            request.setTotalSeats(newAircraft.getCapacity());
        } else {
            request.setTotalSeats(flight.getAircraft().getCapacity());
        }

        validateSeatDistribution(request);
        validateSeatChangesAgainstBookings(flight, request);

        // Map scalar/time fields (may set DELAYED status)
        flightMapper.updateEntityFromRequest(flight, request);

        // Only change aircraft reference if different (avoid wiping availability)
        if (aircraftChanging) {
            Aircraft newAircraft = aircraftRepository.findById(request.getAircraftId())
                    .orElseThrow(() -> new RuntimeException("Aircraft not found"));
            flight.setAircraft(newAircraft); // don't call assignAircraft to preserve availability context
        }

        // Apply new seat distribution
        flight.setEconomySeats(request.getEconomySeats());
        flight.setBusinessSeats(request.getBusinessSeats());
        flight.setFirstClassSeats(request.getFirstClassSeats());
        flight.setTotalSeats(request.getTotalSeats());

        // Recalculate available seats (keep existing bookings intact)
        flight.setAvailableEconomySeats(Math.max(0, flight.getEconomySeats() - bookedEconomy));
        flight.setAvailableBusinessSeats(Math.max(0, flight.getBusinessSeats() - bookedBusiness));
        flight.setAvailableFirstClassSeats(Math.max(0, flight.getFirstClassSeats() - bookedFirst));
        flight.setAvailableSeats(flight.getAvailableEconomySeats() + flight.getAvailableBusinessSeats() + flight.getAvailableFirstClassSeats());

        // Route reassignment
        if (request.getRouteId() != null) {
            Route route = routeRepository.findById(request.getRouteId())
                    .orElseThrow(() -> new RuntimeException("Route not found"));
            flight.assignRoute(route);
        }

        // Crew update
        if (request.getCrewIds() != null) {
            flight.getAssignedCrew().clear();
            if (!request.getCrewIds().isEmpty()) {
                assignCrewToFlight(flight, request.getCrewIds());
            }
        }

        flight.setUpdatedAt(LocalDateTime.now());
        Flight savedFlight = flightRepository.save(flight);

        // Notification logic
        try {
            boolean departureChanged = previousDeparture != null && savedFlight.getDepartureTime() != null && !savedFlight.getDepartureTime().isEqual(previousDeparture);
            if (savedFlight.getStatus() == Flight.FlightStatus.DELAYED && (previousStatus != Flight.FlightStatus.DELAYED || departureChanged)) {
                notifyPassengersOfStatusChange(savedFlight, Flight.FlightStatus.DELAYED);
            } else if (departureChanged) {
                Map<String,Object> meta = new java.util.HashMap<>();
                meta.put("flightNumber", savedFlight.getFlightNumber());
                meta.put("status", savedFlight.getStatus().name());
                meta.put("departureTime", savedFlight.getDepartureTime() != null ? savedFlight.getDepartureTime().toString() : null);
                if (savedFlight.getOriginalDepartureTime() != null) meta.put("originalDepartureTime", savedFlight.getOriginalDepartureTime().toString());
                meta.put("rescheduled", true);
                NotificationEvent evt = new NotificationEvent(
                        NotificationEvent.EventType.FLIGHT_DELAYED,
                        savedFlight.getFlightId(),
                        null,
                        null,
                        "Flight Rescheduled",
                        "Flight " + savedFlight.getFlightNumber() + " rescheduled to " + savedFlight.getDepartureTime(),
                        meta
                );
                notificationPublisher.flightDelayed(evt);
            }
        } catch (Exception ex) {
            System.err.println("[FlightManagementService] Failed to publish delay/reschedule notification on updateFlight: " + ex.getMessage());
        }

        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Validate if flight can be edited based on status and time constraints
     */
    private void validateFlightEditability(Flight flight) {
        // Check if flight can be edited (not departed/arrived)
        if (flight.getStatus() == Flight.FlightStatus.DEPARTED ||
                flight.getStatus() == Flight.FlightStatus.ARRIVED) {
            throw new IllegalStateException("Cannot edit flight that has already departed or arrived");
        }

        // Prevent editing cancelled flights
        if (flight.getStatus() == Flight.FlightStatus.CANCELLED) {
            throw new IllegalStateException("Cannot edit cancelled flights");
        }

        // Allow editing anytime before the original scheduled departure time
        LocalDateTime now = LocalDateTime.now();
        if (flight.getDepartureTime() != null && flight.getDepartureTime().isBefore(now)) {
            throw new IllegalStateException("Cannot edit flights that have already passed their scheduled departure time. Current time: " +
                    now + ", Scheduled departure: " + flight.getDepartureTime());
        }
    }

    /**
     * Validate seat changes against existing bookings
     */
    private void validateSeatChangesAgainstBookings(Flight flight, FlightRequest request) {
        // Calculate current bookings for each class
        int bookedEconomy = flight.getEconomySeats() - flight.getAvailableEconomySeats();
        int bookedBusiness = flight.getBusinessSeats() - flight.getAvailableBusinessSeats();
        int bookedFirst = flight.getFirstClassSeats() - flight.getAvailableFirstClassSeats();

        // Validate new seat distribution can accommodate existing bookings
        if (request.getEconomySeats() < bookedEconomy) {
            throw new IllegalStateException(
                    String.format("Cannot reduce economy seats to %d. Currently %d economy seats are booked.",
                            request.getEconomySeats(), bookedEconomy));
        }
        if (request.getBusinessSeats() < bookedBusiness) {
            throw new IllegalStateException(
                    String.format("Cannot reduce business seats to %d. Currently %d business seats are booked.",
                            request.getBusinessSeats(), bookedBusiness));
        }
        if (request.getFirstClassSeats() < bookedFirst) {
            throw new IllegalStateException(
                    String.format("Cannot reduce first class seats to %d. Currently %d first class seats are booked.",
                            request.getFirstClassSeats(), bookedFirst));
        }

        // Log seat changes for audit
        System.out.println(String.format("Flight %s seat distribution change: " +
                        "Economy: %d->%d (booked: %d), Business: %d->%d (booked: %d), First: %d->%d (booked: %d)",
                flight.getFlightNumber(),
                flight.getEconomySeats(), request.getEconomySeats(), bookedEconomy,
                flight.getBusinessSeats(), request.getBusinessSeats(), bookedBusiness,
                flight.getFirstClassSeats(), request.getFirstClassSeats(), bookedFirst));
    }

    /**
     * Story 2.1.1: Delete flight (Admin only) - PROPER BUSINESS LOGIC
     */
    public void deleteFlight(Long flightId) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Check if flight has existing bookings - PREVENT deletion if bookings exist
        int bookedSeats = flight.getTotalSeats() - flight.getAvailableSeats();
        if (bookedSeats > 0) {
            throw new IllegalStateException("Cannot delete flight with existing bookings. " +
                    bookedSeats + " seats are already booked. " +
                    "Please cancel all bookings first or change flight status to CANCELLED.");
        }

        // Check if flight has already departed/arrived - PREVENT deletion
        if (flight.getStatus() == Flight.FlightStatus.DEPARTED ||
                flight.getStatus() == Flight.FlightStatus.ARRIVED) {
            throw new IllegalStateException("Cannot delete flight that has already departed or arrived. " +
                    "Use status updates instead.");
        }

        // Only allow deletion if:
        // 1. No existing bookings (availableSeats == totalSeats)
        // 2. Flight hasn't departed/arrived yet
        // Release crew (set AVAILABLE) before deletion
        try { releaseFlightCrew(flight); } catch (Exception ex) { System.err.println("[FlightManagementService] Crew release on delete failed: " + ex.getMessage()); }
        flightRepository.delete(flight);
        System.out.println("Flight " + flight.getFlightNumber() + " deleted successfully. No bookings were affected.");
    }

    /**
     * Alternative: Cancel flight instead of deleting (when bookings exist)
     */
    public FlightResponse cancelFlightWithBookings(Long flightId, String reason) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        int bookedSeats = flight.getTotalSeats() - flight.getAvailableSeats();
        if (bookedSeats > 0) {
            // Mark flight as cancelled instead of deleting
            flight.updateStatus(Flight.FlightStatus.CANCELLED);
            try { releaseFlightCrew(flight); } catch (Exception ex) { System.err.println("[FlightManagementService] Crew release on cancel failed: " + ex.getMessage()); }
            Flight savedFlight = flightRepository.save(flight);

            System.out.println("Flight " + flight.getFlightNumber() + " cancelled. " +
                    bookedSeats + " passengers will be notified and refunded.");
            System.out.println("Cancellation reason: " + reason);

            // Publish cancellation event
            notifyPassengersOfStatusChange(savedFlight, Flight.FlightStatus.CANCELLED);
            return flightMapper.toResponse(savedFlight);
        } else {
            // No bookings: still standardize by marking as CANCELLED (keep record for audit), release crew
            flight.updateStatus(Flight.FlightStatus.CANCELLED);
            try { releaseFlightCrew(flight); } catch (Exception ex) { System.err.println("[FlightManagementService] Crew release on no-booking cancel failed: " + ex.getMessage()); }
            Flight savedFlight = flightRepository.save(flight);
            System.out.println("Flight " + flight.getFlightNumber() + " cancelled (had no bookings). Crew released.");
            // No passengers to notify, but we can skip notification safely or send cancellation (skip to avoid noise)
            return flightMapper.toResponse(savedFlight);
        }
    }

    /**
     * Get all flights
     */
    public List<FlightResponse> getAllFlights() {
        refreshFlightStatuses();
        List<Flight> flights = flightRepository.findAll();
        return flightMapper.toResponseList(flights);
    }

    /**
     * Get flight by ID
     */
    public FlightResponse getFlightById(Long flightId) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
        return flightMapper.toResponse(flight);
    }

    /**
     * Story 2.2.1: Assign aircraft to flight
     */
    public FlightResponse assignAircraftToFlight(Long flightId, Long aircraftId) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        if (aircraft.getStatus() != Aircraft.Status.ACTIVE) {
            throw new IllegalStateException("Aircraft is not available for assignment");
        }

        flight.assignAircraft(aircraft);
        Flight savedFlight = flightRepository.save(flight);
        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Story 2.2.1: Assign crew to flight
     */
    public FlightResponse assignCrewToFlight(Long flightId, Long crewId) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        Crew crew = crewRepository.findById(crewId)
                .orElseThrow(() -> new RuntimeException("Crew member not found"));

        if (crew.getStatus() != Crew.Status.AVAILABLE) {
            throw new IllegalStateException("Crew member is not available for assignment");
        }

        flight.getAssignedCrew().add(crew);
        crew.setStatus(Crew.Status.ASSIGNED);

        Flight savedFlight = flightRepository.save(flight);
        crewRepository.save(crew);
        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Story 2.2.1: Assign route to flight
     */
    public FlightResponse assignRouteToFlight(Long flightId, Long routeId) {
        refreshFlightStatuses();
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        flight.assignRoute(route);
        Flight savedFlight = flightRepository.save(flight);
        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Story 2.3.1: Update flight status
     */
    public FlightResponse updateFlightStatus(Long flightId, String status) {
        refreshFlightStatuses(); // optional pre-refresh for consistency, not strictly required
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        Flight.FlightStatus currentStatus = flight.getStatus();
        Flight.FlightStatus newStatus = Flight.FlightStatus.valueOf(status.toUpperCase());

        // NEW GUARD: Prevent any status change once flight is CANCELLED (idempotent CANCELLED allowed)
        if (currentStatus == Flight.FlightStatus.CANCELLED) {
            if (newStatus != Flight.FlightStatus.CANCELLED) {
                throw new IllegalStateException("Cannot change status of a cancelled flight");
            }
            // Idempotent request; just return existing state
            return flightMapper.toResponse(flight);
        }

        if (newStatus == Flight.FlightStatus.CANCELLED) {
            try { releaseFlightCrew(flight); } catch (Exception ex) { System.err.println("[FlightManagementService] Crew release on status cancel failed: " + ex.getMessage()); }
        }
        flight.updateStatus(newStatus);

        Flight savedFlight = flightRepository.save(flight);
        notifyPassengersOfStatusChange(flight, newStatus);
        return flightMapper.toResponse(savedFlight);
    }

    /**
     * Search flights for passengers
     */
    public List<FlightResponse> searchFlights(String originCity, String destinationCity, LocalDateTime departureDate) {
        refreshFlightStatuses();
        LocalDateTime searchDate = departureDate != null ? departureDate : LocalDateTime.now();
        // Hide any flights for past calendar dates entirely
        if (searchDate.toLocalDate().isBefore(LocalDateTime.now().toLocalDate())) {
            return List.of();
        }
        List<Flight> flights = flightRepository.findAvailableFlights(originCity, destinationCity, searchDate);
        LocalDateTime now = LocalDateTime.now();
        flights = flights.stream()
                .filter(f -> f.getStatus() == Flight.FlightStatus.SCHEDULED && f.getDepartureTime().isAfter(now))
                .toList();
        return flightMapper.toResponseList(flights);
    }

    /**
     * Get available destinations
     */
    public List<String> getAvailableDestinations() {
        refreshFlightStatuses();
        return flightRepository.findDistinctDestinationCities();
    }

    /**
     * Get available origins
     */
    public List<String> getAvailableOrigins() {
        refreshFlightStatuses();
        return flightRepository.findDistinctOriginCities();
    }

    private void notifyPassengersOfStatusChange(Flight flight, Flight.FlightStatus newStatus) {
        System.out.println("Notifying passengers of status change for flight " +
                flight.getFlightNumber() + " to " + newStatus);
        try {
            if (newStatus == Flight.FlightStatus.DELAYED) {
                Map<String,Object> meta = new java.util.HashMap<>();
                meta.put("flightNumber", flight.getFlightNumber());
                meta.put("status", newStatus.name());
                if (flight.getOriginalDepartureTime() != null) meta.put("originalDepartureTime", flight.getOriginalDepartureTime().toString());
                meta.put("departureTime", flight.getDepartureTime() != null ? flight.getDepartureTime().toString() : null);
                if (flight.getDelayMinutes() != null) meta.put("delayMinutes", flight.getDelayMinutes());
                NotificationEvent evt = new NotificationEvent(
                        NotificationEvent.EventType.FLIGHT_DELAYED,
                        flight.getFlightId(),
                        null,
                        null,
                        "Flight Delayed",
                        "Flight " + flight.getFlightNumber() + " delayed to " + flight.getDepartureTime() + (flight.getDelayMinutes()!=null?" ( +"+ flight.getDelayMinutes() +" min )":""),
                        meta
                );
                notificationPublisher.flightDelayed(evt);
            } else if (newStatus == Flight.FlightStatus.CANCELLED) {
                NotificationEvent evt = new NotificationEvent(
                        NotificationEvent.EventType.FLIGHT_CANCELLED,
                        flight.getFlightId(),
                        null,
                        null,
                        "Flight Cancelled",
                        "Flight " + flight.getFlightNumber() + " has been cancelled.",
                        Map.of("flightNumber", flight.getFlightNumber(), "status", newStatus.name())
                );
                notificationPublisher.flightCancelled(evt);
            }
        } catch (Exception e) {
            System.err.println("[FlightManagementService] Failed to publish flight status notification: " + e.getMessage());
        }
    }

    /**
     * Helper method to assign crew to flight
     */
    private void assignCrewToFlight(Flight flight, List<Long> crewIds) {
        for (Long crewId : crewIds) {
            Crew crew = crewRepository.findById(crewId)
                    .orElseThrow(() -> new RuntimeException("Crew member not found with ID: " + crewId));

            if (crew.getStatus() != Crew.Status.AVAILABLE) {
                throw new IllegalStateException("Crew member " + crew.getName() + " (" + crew.getCrewCode() + ") is not available for assignment");
            }

            flight.getAssignedCrew().add(crew);
            crew.setStatus(Crew.Status.ASSIGNED);
            crewRepository.save(crew);
        }
    }

    /**
     * Helper method to release crew from flight
     */
    private void releaseFlightCrew(Flight flight) {
        for (Crew crew : flight.getAssignedCrew()) {
            crew.setStatus(Crew.Status.AVAILABLE);
            crewRepository.save(crew);
        }
        flight.getAssignedCrew().clear();
    }

    /**
     * Validate that seat distribution equals aircraft capacity
     */
    private void validateSeatDistribution(FlightRequest request) {
        if (request.getEconomySeats() == null || request.getBusinessSeats() == null ||
                request.getFirstClassSeats() == null || request.getTotalSeats() == null) {
            throw new IllegalArgumentException("All seat class distributions must be specified");
        }

        int seatSum = request.getEconomySeats() + request.getBusinessSeats() + request.getFirstClassSeats();
        if (seatSum != request.getTotalSeats()) {
            throw new IllegalArgumentException(
                    String.format("Seat distribution must equal aircraft capacity. " +
                                    "Economy(%d) + Business(%d) + First(%d) = %d, but aircraft capacity is %d. " +
                                    "100%% capacity utilization is required.",
                            request.getEconomySeats(), request.getBusinessSeats(), request.getFirstClassSeats(),
                            seatSum, request.getTotalSeats()));
        }
    }

    /**
     * Update available seats when seat distribution changes
     */
    private void updateAvailableSeats(Flight flight, FlightRequest request) {
        // Calculate current bookings (this would integrate with passenger service)
        int bookedEconomy = flight.getEconomySeats() - flight.getAvailableEconomySeats();
        int bookedBusiness = flight.getBusinessSeats() - flight.getAvailableBusinessSeats();
        int bookedFirst = flight.getFirstClassSeats() - flight.getAvailableFirstClassSeats();

        // Validate new seat distribution can accommodate existing bookings
        if (request.getEconomySeats() < bookedEconomy) {
            throw new IllegalStateException("Cannot reduce economy seats below current bookings: " + bookedEconomy);
        }
        if (request.getBusinessSeats() < bookedBusiness) {
            throw new IllegalStateException("Cannot reduce business seats below current bookings: " + bookedBusiness);
        }
        if (request.getFirstClassSeats() < bookedFirst) {
            throw new IllegalStateException("Cannot reduce first class seats below current bookings: " + bookedFirst);
        }

        // Update available seats
        flight.setAvailableEconomySeats(request.getEconomySeats() - bookedEconomy);
        flight.setAvailableBusinessSeats(request.getBusinessSeats() - bookedBusiness);
        flight.setAvailableFirstClassSeats(request.getFirstClassSeats() - bookedFirst);
    }

    /**
     * Get aircraft capacity information for frontend
     */
    public FlightResponse getAircraftCapacity(Long aircraftId) {
        refreshFlightStatuses();
        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        if (aircraft.getStatus() != Aircraft.Status.ACTIVE) {
            throw new IllegalStateException("Aircraft is not active");
        }

        // Create a minimal response with aircraft info
        FlightResponse response = new FlightResponse();
        response.setAircraftId(aircraft.getAircraftId());
        response.setAircraftCode(aircraft.getAircraftCode());
        response.setAircraftModel(aircraft.getModel());
        response.setTotalSeats(aircraft.getCapacity());

        return response;
    }

    /**
     * Get flights assigned to a specific aircraft (for constraint checking)
     */
    public List<Flight> getFlightsByAircraftId(Long aircraftId) {
        refreshFlightStatuses();
        return flightRepository.findByAircraft_AircraftId(aircraftId);
    }
}
