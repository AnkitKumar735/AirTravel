package com.airtravel.flight_service.repository;

import com.airtravel.flight_service.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    Optional<Route> findByRouteCode(String routeCode);
    boolean existsByRouteCode(String routeCode);
    List<Route> findByOriginCity(String originCity);
    List<Route> findByDestinationCity(String destinationCity);

    @Query("SELECT r FROM Route r WHERE r.originCity = :origin AND r.destinationCity = :destination")
    List<Route> findRoutesBetweenCities(@Param("origin") String originCity,
                                       @Param("destination") String destinationCity);

    @Query("SELECT DISTINCT r.originCity FROM Route r ORDER BY r.originCity")
    List<String> findDistinctOriginCities();

    @Query("SELECT DISTINCT r.destinationCity FROM Route r ORDER BY r.destinationCity")
    List<String> findDistinctDestinationCities();
}
