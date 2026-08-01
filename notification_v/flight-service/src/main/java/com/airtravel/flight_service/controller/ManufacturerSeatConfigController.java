package com.airtravel.flight_service.controller;

import com.airtravel.flight_service.dto.ManufacturerSeatConfigRequest;
import com.airtravel.flight_service.dto.ManufacturerSeatConfigResponse;
import com.airtravel.flight_service.service.ManufacturerSeatConfigService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/aircraft/manufacturer-configs")
@Validated
public class ManufacturerSeatConfigController {
    private static final Logger logger = Logger.getLogger(ManufacturerSeatConfigController.class.getName());
    private final ManufacturerSeatConfigService manufacturerSeatConfigService;

    public ManufacturerSeatConfigController(ManufacturerSeatConfigService manufacturerSeatConfigService) {
        this.manufacturerSeatConfigService = manufacturerSeatConfigService;
    }

    /**
     * GET /api/aircraft/manufacturer-configs
     * Get all manufacturer seat configurations
     */
    @GetMapping
    public ResponseEntity<List<ManufacturerSeatConfigResponse>> getAllConfigurations() {
        logger.info("REST request to get all manufacturer seat configurations");
        try {
            List<ManufacturerSeatConfigResponse> configurations = manufacturerSeatConfigService.getAllConfigurations();
            logger.info("Successfully retrieved " + configurations.size() + " manufacturer configurations");
            return ResponseEntity.ok(configurations);
        } catch (Exception e) {
            logger.severe("Error retrieving manufacturer configurations: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/aircraft/manufacturer-configs/by-manufacturer/{manufacturer}
     * Get manufacturer seat configuration by manufacturer name
     */
    @GetMapping("/by-manufacturer/{manufacturer}")
    public ResponseEntity<ManufacturerSeatConfigResponse> getConfigurationByManufacturer(@PathVariable String manufacturer) {
        logger.info("REST request to get seat configuration for manufacturer: " + manufacturer);
        try {
            Optional<ManufacturerSeatConfigResponse> configuration = manufacturerSeatConfigService.getConfigurationByManufacturer(manufacturer);
            if (configuration.isPresent()) {
                logger.info("Successfully found configuration for manufacturer: " + manufacturer);
                return ResponseEntity.ok(configuration.get());
            } else {
                logger.warning("No configuration found for manufacturer: " + manufacturer);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.severe("Error retrieving configuration for manufacturer " + manufacturer + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/aircraft/manufacturer-configs/{id}
     * Get manufacturer seat configuration by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ManufacturerSeatConfigResponse> getConfigurationById(@PathVariable Long id) {
        logger.info("REST request to get seat configuration with ID: " + id);
        try {
            Optional<ManufacturerSeatConfigResponse> configuration = manufacturerSeatConfigService.getConfigurationById(id);
            if (configuration.isPresent()) {
                logger.info("Successfully found configuration with ID: " + id);
                return ResponseEntity.ok(configuration.get());
            } else {
                logger.warning("No configuration found with ID: " + id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.severe("Error retrieving configuration with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /api/aircraft/manufacturer-configs
     * Create a new manufacturer seat configuration
     */
    @PostMapping
    public ResponseEntity<ManufacturerSeatConfigResponse> createConfiguration(@Valid @RequestBody ManufacturerSeatConfigRequest request) {
        logger.info("REST request to create seat configuration for manufacturer: " + request.getManufacturer());
        try {
            ManufacturerSeatConfigResponse response = manufacturerSeatConfigService.createConfiguration(request);
            logger.info("Successfully created configuration for manufacturer: " + response.getManufacturer() + " with ID: " + response.getManufacturerId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid request for creating configuration: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error creating configuration for manufacturer " + request.getManufacturer() + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * PUT /api/aircraft/manufacturer-configs/{id}
     * Update an existing manufacturer seat configuration
     */
    @PutMapping("/{id}")
    public ResponseEntity<ManufacturerSeatConfigResponse> updateConfiguration(@PathVariable Long id, @Valid @RequestBody ManufacturerSeatConfigRequest request) {
        logger.info("REST request to update seat configuration with ID: " + id + " for manufacturer: " + request.getManufacturer());
        try {
            ManufacturerSeatConfigResponse response = manufacturerSeatConfigService.updateConfiguration(id, request);
            logger.info("Successfully updated configuration with ID: " + id + " for manufacturer: " + response.getManufacturer());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid request for updating configuration with ID " + id + ": " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error updating configuration with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * DELETE /api/aircraft/manufacturer-configs/{id}
     * Delete a manufacturer seat configuration
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConfiguration(@PathVariable Long id) {
        logger.info("REST request to delete seat configuration with ID: " + id);
        try {
            manufacturerSeatConfigService.deleteConfiguration(id);
            logger.info("Successfully deleted configuration with ID: " + id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid request for deleting configuration with ID " + id + ": " + e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.severe("Error deleting configuration with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/aircraft/manufacturer-configs/manufacturers
     * Get all available manufacturer names
     */
    @GetMapping("/manufacturers")
    public ResponseEntity<List<String>> getAvailableManufacturers() {
        logger.info("REST request to get all available manufacturer names");
        try {
            List<String> manufacturers = manufacturerSeatConfigService.getAvailableManufacturers();
            logger.info("Successfully retrieved " + manufacturers.size() + " manufacturer names");
            return ResponseEntity.ok(manufacturers);
        } catch (Exception e) {
            logger.severe("Error retrieving manufacturer names: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * POST /api/aircraft/manufacturer-configs/initialize
     * Initialize default manufacturer configurations (Admin only)
     */
    @PostMapping("/initialize")
    public ResponseEntity<String> initializeDefaultConfigurations() {
        logger.info("REST request to initialize default manufacturer configurations");
        try {
            manufacturerSeatConfigService.initializeDefaultConfigurations();
            logger.info("Successfully initialized default manufacturer configurations");
            return ResponseEntity.ok("Default manufacturer configurations initialized successfully");
        } catch (Exception e) {
            logger.severe("Error initializing default configurations: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error initializing default configurations: " + e.getMessage());
        }
    }
}
