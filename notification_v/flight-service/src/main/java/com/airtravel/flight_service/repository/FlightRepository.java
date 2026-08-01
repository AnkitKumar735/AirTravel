package com.airtravel.flight_service.repository;

import com.airtravel.flight_service.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Enhanced Flight repository for Epic 4 - Passenger Flight Operations
 * Supports CRUD operations, search, and passenger flight search functionality
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumber(String flightNumber);

    boolean existsByFlightNumber(String flightNumber);

    // Enhanced search for passenger operations
    @Query("SELECT f FROM Flight f WHERE f.originCity = :origin AND f.destinationCity = :destination " +
           "AND f.departureTime BETWEEN :startTime AND :endTime AND f.status = :status " +
           "ORDER BY f.departureTime ASC")
    Page<Flight> findAvailableFlights(@Param("origin") String originCity,
                                    @Param("destination") String destinationCity,
                                    @Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime,
                                    @Param("status") Flight.FlightStatus status,
                                    Pageable pageable);

    // Legacy method for backward compatibility
    @Query("SELECT f FROM Flight f WHERE f.originCity = :origin AND f.destinationCity = :destination AND f.departureTime >= :fromDate AND f.status = 'SCHEDULED'")
    List<Flight> findAvailableFlights(@Param("origin") String originCity,
                                    @Param("destination") String destinationCity,
                                    @Param("fromDate") LocalDateTime fromDate);

    List<Flight> findByStatus(Flight.FlightStatus status);

    @Query("SELECT f FROM Flight f WHERE f.departureTime BETWEEN :startDate AND :endDate ORDER BY f.departureTime")
    List<Flight> findByDepartureDateRange(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT f FROM Flight f WHERE f.createdBy = :adminId ORDER BY f.createdAt DESC")
    List<Flight> findByCreatedBy(@Param("adminId") Long adminId);

    @Query("SELECT f FROM Flight f WHERE f.availableSeats > 0 AND f.status = 'SCHEDULED' AND f.departureTime > :currentTime")
    List<Flight> findFlightsWithAvailableSeats(@Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT DISTINCT f.originCity FROM Flight f WHERE f.status = 'SCHEDULED' ORDER BY f.originCity")
    List<String> findDistinctOriginCities();

    @Query("SELECT DISTINCT f.destinationCity FROM Flight f WHERE f.status = 'SCHEDULED' ORDER BY f.destinationCity")
    List<String> findDistinctDestinationCities();

    // Popular destinations query for passenger search
    @Query("SELECT f.destinationCity, COUNT(f) as flightCount FROM Flight f " +
           "WHERE f.status = 'SCHEDULED' AND f.departureTime > :currentTime " +
           "GROUP BY f.destinationCity ORDER BY flightCount DESC")
    List<Object[]> findPopularDestinations(@Param("currentTime") LocalDateTime currentTime);

    // Default popular destinations (without time filter)
    @Query("SELECT f.destinationCity, COUNT(f) as flightCount FROM Flight f " +
           "WHERE f.status = 'SCHEDULED' " +
           "GROUP BY f.destinationCity ORDER BY flightCount DESC")
    List<Object[]> findPopularDestinations();

    // Find flights with available seats in specific class
    @Query("SELECT f FROM Flight f WHERE f.originCity = :origin AND f.destinationCity = :destination " +
           "AND f.departureTime BETWEEN :startTime AND :endTime AND f.status = 'SCHEDULED' " +
           "AND ((UPPER(:travelClass) = 'ECONOMY' AND f.availableEconomySeats >= :passengers) " +
           "OR (UPPER(:travelClass) = 'BUSINESS' AND f.availableBusinessSeats >= :passengers) " +
           "OR (UPPER(:travelClass) = 'FIRST_CLASS' AND f.availableFirstClassSeats >= :passengers))")
    Page<Flight> findAvailableFlightsByClass(@Param("origin") String originCity,
                                           @Param("destination") String destinationCity,
                                           @Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime,
                                           @Param("travelClass") String travelClass,
                                           @Param("passengers") int passengers,
                                           Pageable pageable);

    // Find flights assigned to a specific aircraft (for foreign key constraint checking)
    List<Flight> findByAircraft_AircraftId(Long aircraftId);

    long countByStatus(Flight.FlightStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Flight f SET f.status='DEPARTED' WHERE f.status='SCHEDULED' AND f.departureTime <= :now")
    int bulkMarkDeparted(@Param("now") LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Flight f SET f.status='ARRIVED' WHERE f.status='DEPARTED' AND f.arrivalTime <= :now")
    int bulkMarkArrived(@Param("now") LocalDateTime now);
}
