package com.airtravel.flight_service.repository;

import com.airtravel.flight_service.entity.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {

    Optional<Aircraft> findByAircraftCode(String aircraftCode);
    boolean existsByAircraftCode(String aircraftCode);
    boolean existsByAircraftNumber(String aircraftNumber);
    List<Aircraft> findByStatus(Aircraft.Status status);

    // Seat configuration related queries
    List<Aircraft> findBySeatConfigurationLocked(boolean locked);
    List<Aircraft> findBySeatConfigurationLockedAndStatus(boolean locked, Aircraft.Status status);

    @Query("SELECT a FROM Aircraft a WHERE a.status = 'ACTIVE' AND a.seatConfigurationLocked = false")
    List<Aircraft> findAvailableAircraftForConfiguration();

    @Query("SELECT a FROM Aircraft a WHERE a.status = 'ACTIVE' AND a.seatConfigurationLocked = true")
    List<Aircraft> findAvailableAircraftForFlights();

    @Query("SELECT DISTINCT a.model FROM Aircraft a WHERE a.status = 'ACTIVE' ORDER BY a.model")
    List<String> findDistinctModels();

    @Query("SELECT DISTINCT a.manufacturer FROM Aircraft a WHERE a.status = 'ACTIVE' ORDER BY a.manufacturer")
    List<String> findDistinctManufacturers();

    List<Aircraft> findByModel(String model);
    List<Aircraft> findByManufacturer(String manufacturer);
    long countByStatus(Aircraft.Status status);
}
