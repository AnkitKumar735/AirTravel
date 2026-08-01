package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.ManufacturerSeatConfigRequest;
import com.airtravel.flight_service.dto.ManufacturerSeatConfigResponse;
import com.airtravel.flight_service.entity.ManufacturerSeatConfig;
import com.airtravel.flight_service.repository.ManufacturerSeatConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
@Transactional
public class ManufacturerSeatConfigService {
    private static final Logger logger = Logger.getLogger(ManufacturerSeatConfigService.class.getName());
    private final ManufacturerSeatConfigRepository manufacturerSeatConfigRepository;

    public ManufacturerSeatConfigService(ManufacturerSeatConfigRepository manufacturerSeatConfigRepository) {
        this.manufacturerSeatConfigRepository = manufacturerSeatConfigRepository;
    }

    /**
     * Get all manufacturer seat configurations
     */
    @Transactional(readOnly = true)
    public List<ManufacturerSeatConfigResponse> getAllConfigurations() {
        logger.info("Fetching all manufacturer seat configurations");
        List<ManufacturerSeatConfig> configs = manufacturerSeatConfigRepository.findAll();
        return configs.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get manufacturer seat configuration by manufacturer name
     */
    @Transactional(readOnly = true)
    public Optional<ManufacturerSeatConfigResponse> getConfigurationByManufacturer(String manufacturer) {
        logger.info("Fetching seat configuration for manufacturer: " + manufacturer);
        return manufacturerSeatConfigRepository.findByManufacturerIgnoreCase(manufacturer)
                .map(this::convertToResponse);
    }

    /**
     * Get manufacturer seat configuration by ID
     */
    @Transactional(readOnly = true)
    public Optional<ManufacturerSeatConfigResponse> getConfigurationById(Long id) {
        logger.info("Fetching seat configuration with ID: " + id);
        return manufacturerSeatConfigRepository.findById(id)
                .map(this::convertToResponse);
    }

    /**
     * Create a new manufacturer seat configuration
     */
    public ManufacturerSeatConfigResponse createConfiguration(ManufacturerSeatConfigRequest request) {
        logger.info("Creating new seat configuration for manufacturer: " + request.getManufacturer());

        // Check if manufacturer already exists
        if (manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase(request.getManufacturer())) {
            throw new IllegalArgumentException("Configuration for manufacturer '" + request.getManufacturer() + "' already exists");
        }

        ManufacturerSeatConfig config = convertToEntity(request);
        ManufacturerSeatConfig savedConfig = manufacturerSeatConfigRepository.save(config);

        logger.info("Successfully created seat configuration for manufacturer: " + savedConfig.getManufacturer() + " with ID: " + savedConfig.getManufacturerId());

        return convertToResponse(savedConfig);
    }

    /**
     * Update an existing manufacturer seat configuration
     */
    public ManufacturerSeatConfigResponse updateConfiguration(Long id, ManufacturerSeatConfigRequest request) {
        logger.info("Updating seat configuration with ID: " + id + " for manufacturer: " + request.getManufacturer());

        ManufacturerSeatConfig existingConfig = manufacturerSeatConfigRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration with ID " + id + " not found"));

        // Check if manufacturer name conflicts with another configuration
        if (manufacturerSeatConfigRepository.existsByManufacturerIgnoreCaseAndIdNot(request.getManufacturer(), id)) {
            throw new IllegalArgumentException("Another configuration for manufacturer '" + request.getManufacturer() + "' already exists");
        }

        // Update the existing configuration
        existingConfig.setManufacturer(request.getManufacturer());
        existingConfig.setEconomySeats(request.getEconomySeats());
        existingConfig.setBusinessSeats(request.getBusinessSeats());
        existingConfig.setFirstClassSeats(request.getFirstClassSeats());

        ManufacturerSeatConfig updatedConfig = manufacturerSeatConfigRepository.save(existingConfig);

        logger.info("Successfully updated seat configuration for manufacturer: " + updatedConfig.getManufacturer());

        return convertToResponse(updatedConfig);
    }

    /**
     * Delete a manufacturer seat configuration
     */
    public void deleteConfiguration(Long id) {
        logger.info("Deleting seat configuration with ID: " + id);

        if (!manufacturerSeatConfigRepository.existsById(id)) {
            throw new IllegalArgumentException("Configuration with ID " + id + " not found");
        }

        manufacturerSeatConfigRepository.deleteById(id);
        logger.info("Successfully deleted seat configuration with ID: " + id);
    }

    /**
     * Get all available manufacturer names
     */
    @Transactional(readOnly = true)
    public List<String> getAvailableManufacturers() {
        logger.info("Fetching all available manufacturer names");
        return manufacturerSeatConfigRepository.findAll()
                .stream()
                .map(ManufacturerSeatConfig::getManufacturer)
                .collect(Collectors.toList());
    }

    /**
     * Initialize default manufacturer configurations if none exist
     */
    public void initializeDefaultConfigurations() {
        logger.info("Checking if default manufacturer configurations need to be initialized");

        if (manufacturerSeatConfigRepository.count() == 0) {
            logger.info("No manufacturer configurations found. Initializing default configurations...");

            // Default configurations
            createDefaultConfiguration("Boeing", 150, 20, 8);
            createDefaultConfiguration("Airbus", 162, 28, 12);
            createDefaultConfiguration("Embraer", 76, 12, 4);
            createDefaultConfiguration("Bombardier", 70, 10, 4);
            createDefaultConfiguration("ATR", 68, 4, 0);
            createDefaultConfiguration("Cessna", 8, 4, 0);
            createDefaultConfiguration("Gulfstream", 12, 8, 4);
            createDefaultConfiguration("Dassault", 10, 6, 2);

            logger.info("Default manufacturer configurations initialized successfully");
        } else {
            logger.info("Manufacturer configurations already exist. Skipping initialization.");
        }
    }

    private void createDefaultConfiguration(String manufacturer, int economy, int business, int firstClass) {
        ManufacturerSeatConfig config = new ManufacturerSeatConfig();
        config.setManufacturer(manufacturer);
        config.setEconomySeats(economy);
        config.setBusinessSeats(business);
        config.setFirstClassSeats(firstClass);
        manufacturerSeatConfigRepository.save(config);
    }

    private ManufacturerSeatConfigResponse convertToResponse(ManufacturerSeatConfig entity) {
        return new ManufacturerSeatConfigResponse(
                entity.getManufacturerId(),
                entity.getManufacturer(),
                entity.getEconomySeats(),
                entity.getBusinessSeats(),
                entity.getFirstClassSeats(),
                entity.getTotalCapacity(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private ManufacturerSeatConfig convertToEntity(ManufacturerSeatConfigRequest request) {
        ManufacturerSeatConfig entity = new ManufacturerSeatConfig();
        entity.setManufacturer(request.getManufacturer());
        entity.setEconomySeats(request.getEconomySeats());
        entity.setBusinessSeats(request.getBusinessSeats());
        entity.setFirstClassSeats(request.getFirstClassSeats());
        return entity;
    }
}
