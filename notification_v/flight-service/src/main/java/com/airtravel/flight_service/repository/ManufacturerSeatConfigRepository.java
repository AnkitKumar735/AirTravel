package com.airtravel.flight_service.repository;

import com.airtravel.flight_service.entity.ManufacturerSeatConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManufacturerSeatConfigRepository extends JpaRepository<ManufacturerSeatConfig, Long> {

    /**
     * Find manufacturer seat configuration by manufacturer name (case-insensitive)
     */
    @Query("SELECT m FROM ManufacturerSeatConfig m WHERE LOWER(m.manufacturer) = LOWER(:manufacturer)")
    Optional<ManufacturerSeatConfig> findByManufacturerIgnoreCase(@Param("manufacturer") String manufacturer);

    /**
     * Check if manufacturer configuration exists (case-insensitive)
     */
    @Query("SELECT COUNT(m) > 0 FROM ManufacturerSeatConfig m WHERE LOWER(m.manufacturer) = LOWER(:manufacturer)")
    boolean existsByManufacturerIgnoreCase(@Param("manufacturer") String manufacturer);

    /**
     * Check if manufacturer configuration exists excluding a specific ID (for updates)
     */
    @Query("SELECT COUNT(m) > 0 FROM ManufacturerSeatConfig m WHERE LOWER(m.manufacturer) = LOWER(:manufacturer) AND m.manufacturerId != :id")
    boolean existsByManufacturerIgnoreCaseAndIdNot(@Param("manufacturer") String manufacturer, @Param("id") Long id);
}
