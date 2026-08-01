package com.airtravel.flight_service.service;

import com.airtravel.flight_service.dto.ManufacturerSeatConfigRequest;
import com.airtravel.flight_service.dto.ManufacturerSeatConfigResponse;
import com.airtravel.flight_service.entity.ManufacturerSeatConfig;
import com.airtravel.flight_service.repository.ManufacturerSeatConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for ManufacturerSeatConfigService
 * Tests all CRUD operations, validation, and business logic
 */
@ExtendWith(MockitoExtension.class)
class ManufacturerSeatConfigServiceTest {

    @Mock
    private ManufacturerSeatConfigRepository manufacturerSeatConfigRepository;

    @InjectMocks
    private ManufacturerSeatConfigService manufacturerSeatConfigService;

    private ManufacturerSeatConfig testEntity;
    private ManufacturerSeatConfigRequest testRequest;
    private ManufacturerSeatConfigResponse testResponse;
    private final Long testId = 1L;
    private final String testManufacturer = "Boeing";

    @BeforeEach
    void setUp() {
        setupTestData();
    }

    private void setupTestData() {
        LocalDateTime now = LocalDateTime.now();

        // Setup test entity
        testEntity = new ManufacturerSeatConfig();
        testEntity.setManufacturerId(testId);
        testEntity.setManufacturer(testManufacturer);
        testEntity.setEconomySeats(150);
        testEntity.setBusinessSeats(20);
        testEntity.setFirstClassSeats(8);
        testEntity.setCreatedAt(now);
        testEntity.setUpdatedAt(now);

        // Setup test request
        testRequest = new ManufacturerSeatConfigRequest();
        testRequest.setManufacturer(testManufacturer);
        testRequest.setEconomySeats(150);
        testRequest.setBusinessSeats(20);
        testRequest.setFirstClassSeats(8);

        // Setup test response
        testResponse = new ManufacturerSeatConfigResponse();
        testResponse.setManufacturerId(testId);
        testResponse.setManufacturer(testManufacturer);
        testResponse.setEconomySeats(150);
        testResponse.setBusinessSeats(20);
        testResponse.setFirstClassSeats(8);
        testResponse.setTotalCapacity(178);
        testResponse.setCreatedAt(now);
        testResponse.setUpdatedAt(now);
    }

    // ========== GET ALL CONFIGURATIONS TESTS ==========

    @Test
    void getAllConfigurations_Success_ReturnsAllConfigurations() {
        // Given
        ManufacturerSeatConfig config2 = new ManufacturerSeatConfig();
        config2.setManufacturerId(2L);
        config2.setManufacturer("Airbus");
        config2.setEconomySeats(162);
        config2.setBusinessSeats(28);
        config2.setFirstClassSeats(12);

        List<ManufacturerSeatConfig> entities = Arrays.asList(testEntity, config2);
        when(manufacturerSeatConfigRepository.findAll()).thenReturn(entities);

        // When
        List<ManufacturerSeatConfigResponse> result = manufacturerSeatConfigService.getAllConfigurations();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(testManufacturer, result.get(0).getManufacturer());
        assertEquals("Airbus", result.get(1).getManufacturer());
        verify(manufacturerSeatConfigRepository).findAll();
    }

    @Test
    void getAllConfigurations_EmptyRepository_ReturnsEmptyList() {
        // Given
        when(manufacturerSeatConfigRepository.findAll()).thenReturn(Collections.emptyList());

        // When
        List<ManufacturerSeatConfigResponse> result = manufacturerSeatConfigService.getAllConfigurations();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(manufacturerSeatConfigRepository).findAll();
    }

    // ========== GET CONFIGURATION BY MANUFACTURER TESTS ==========

    @Test
    void getConfigurationByManufacturer_ExistingManufacturer_ReturnsConfiguration() {
        // Given
        when(manufacturerSeatConfigRepository.findByManufacturerIgnoreCase(testManufacturer))
                .thenReturn(Optional.of(testEntity));

        // When
        Optional<ManufacturerSeatConfigResponse> result =
                manufacturerSeatConfigService.getConfigurationByManufacturer(testManufacturer);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testManufacturer, result.get().getManufacturer());
        assertEquals(150, result.get().getEconomySeats());
        verify(manufacturerSeatConfigRepository).findByManufacturerIgnoreCase(testManufacturer);
    }

    @Test
    void getConfigurationByManufacturer_CaseInsensitive_ReturnsConfiguration() {
        // Given
        when(manufacturerSeatConfigRepository.findByManufacturerIgnoreCase("boeing"))
                .thenReturn(Optional.of(testEntity));

        // When
        Optional<ManufacturerSeatConfigResponse> result =
                manufacturerSeatConfigService.getConfigurationByManufacturer("boeing");

        // Then
        assertTrue(result.isPresent());
        assertEquals(testManufacturer, result.get().getManufacturer());
        verify(manufacturerSeatConfigRepository).findByManufacturerIgnoreCase("boeing");
    }

    @Test
    void getConfigurationByManufacturer_NonExistingManufacturer_ReturnsEmpty() {
        // Given
        when(manufacturerSeatConfigRepository.findByManufacturerIgnoreCase("NonExistent"))
                .thenReturn(Optional.empty());

        // When
        Optional<ManufacturerSeatConfigResponse> result =
                manufacturerSeatConfigService.getConfigurationByManufacturer("NonExistent");

        // Then
        assertFalse(result.isPresent());
        verify(manufacturerSeatConfigRepository).findByManufacturerIgnoreCase("NonExistent");
    }

    // ========== GET CONFIGURATION BY ID TESTS ==========

    @Test
    void getConfigurationById_ExistingId_ReturnsConfiguration() {
        // Given
        when(manufacturerSeatConfigRepository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        Optional<ManufacturerSeatConfigResponse> result =
                manufacturerSeatConfigService.getConfigurationById(testId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testId, result.get().getManufacturerId());
        assertEquals(testManufacturer, result.get().getManufacturer());
        verify(manufacturerSeatConfigRepository).findById(testId);
    }

    @Test
    void getConfigurationById_NonExistingId_ReturnsEmpty() {
        // Given
        Long nonExistentId = 999L;
        when(manufacturerSeatConfigRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        Optional<ManufacturerSeatConfigResponse> result =
                manufacturerSeatConfigService.getConfigurationById(nonExistentId);

        // Then
        assertFalse(result.isPresent());
        verify(manufacturerSeatConfigRepository).findById(nonExistentId);
    }

    // ========== CREATE CONFIGURATION TESTS ==========

    @Test
    void createConfiguration_ValidRequest_ReturnsCreatedConfiguration() {
        // Given
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase(testManufacturer))
                .thenReturn(false);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(testEntity);

        // When
        ManufacturerSeatConfigResponse result = manufacturerSeatConfigService.createConfiguration(testRequest);

        // Then
        assertNotNull(result);
        assertEquals(testManufacturer, result.getManufacturer());
        assertEquals(150, result.getEconomySeats());
        assertEquals(20, result.getBusinessSeats());
        assertEquals(8, result.getFirstClassSeats());

        verify(manufacturerSeatConfigRepository).existsByManufacturerIgnoreCase(testManufacturer);
        verify(manufacturerSeatConfigRepository).save(any(ManufacturerSeatConfig.class));
    }

    @Test
    void createConfiguration_DuplicateManufacturer_ThrowsException() {
        // Given
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase(testManufacturer))
                .thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> manufacturerSeatConfigService.createConfiguration(testRequest));

        assertTrue(exception.getMessage().contains("Configuration for manufacturer 'Boeing' already exists"));
        verify(manufacturerSeatConfigRepository).existsByManufacturerIgnoreCase(testManufacturer);
        verify(manufacturerSeatConfigRepository, never()).save(any());
    }

    @Test
    void createConfiguration_CaseInsensitiveDuplicateCheck_ThrowsException() {
        // Given
        ManufacturerSeatConfigRequest lowerCaseRequest = new ManufacturerSeatConfigRequest();
        lowerCaseRequest.setManufacturer("boeing");
        lowerCaseRequest.setEconomySeats(150);
        lowerCaseRequest.setBusinessSeats(20);
        lowerCaseRequest.setFirstClassSeats(8);

        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase("boeing"))
                .thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> manufacturerSeatConfigService.createConfiguration(lowerCaseRequest));

        assertTrue(exception.getMessage().contains("Configuration for manufacturer 'boeing' already exists"));
    }

    // ========== UPDATE CONFIGURATION TESTS ==========

    @Test
    void updateConfiguration_ValidRequest_ReturnsUpdatedConfiguration() {
        // Given
        ManufacturerSeatConfigRequest updateRequest = new ManufacturerSeatConfigRequest();
        updateRequest.setManufacturer("Boeing Updated");
        updateRequest.setEconomySeats(160);
        updateRequest.setBusinessSeats(25);
        updateRequest.setFirstClassSeats(10);

        ManufacturerSeatConfig updatedEntity = new ManufacturerSeatConfig();
        updatedEntity.setManufacturerId(testId);
        updatedEntity.setManufacturer("Boeing Updated");
        updatedEntity.setEconomySeats(160);
        updatedEntity.setBusinessSeats(25);
        updatedEntity.setFirstClassSeats(10);

        when(manufacturerSeatConfigRepository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCaseAndIdNot("Boeing Updated", testId))
                .thenReturn(false);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(updatedEntity);

        // When
        ManufacturerSeatConfigResponse result =
                manufacturerSeatConfigService.updateConfiguration(testId, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals("Boeing Updated", result.getManufacturer());
        assertEquals(160, result.getEconomySeats());
        assertEquals(25, result.getBusinessSeats());
        assertEquals(10, result.getFirstClassSeats());

        verify(manufacturerSeatConfigRepository).findById(testId);
        verify(manufacturerSeatConfigRepository).existsByManufacturerIgnoreCaseAndIdNot("Boeing Updated", testId);
        verify(manufacturerSeatConfigRepository).save(any(ManufacturerSeatConfig.class));
    }

    @Test
    void updateConfiguration_NonExistingId_ThrowsException() {
        // Given
        Long nonExistentId = 999L;
        when(manufacturerSeatConfigRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> manufacturerSeatConfigService.updateConfiguration(nonExistentId, testRequest));

        assertEquals("Configuration with ID 999 not found", exception.getMessage());
        verify(manufacturerSeatConfigRepository).findById(nonExistentId);
        verify(manufacturerSeatConfigRepository, never()).save(any());
    }

    @Test
    void updateConfiguration_ConflictingManufacturerName_ThrowsException() {
        // Given
        ManufacturerSeatConfigRequest conflictRequest = new ManufacturerSeatConfigRequest();
        conflictRequest.setManufacturer("Airbus");
        conflictRequest.setEconomySeats(150);
        conflictRequest.setBusinessSeats(20);
        conflictRequest.setFirstClassSeats(8);

        when(manufacturerSeatConfigRepository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCaseAndIdNot("Airbus", testId))
                .thenReturn(true);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> manufacturerSeatConfigService.updateConfiguration(testId, conflictRequest));

        assertTrue(exception.getMessage().contains("Another configuration for manufacturer 'Airbus' already exists"));
        verify(manufacturerSeatConfigRepository).findById(testId);
        verify(manufacturerSeatConfigRepository).existsByManufacturerIgnoreCaseAndIdNot("Airbus", testId);
        verify(manufacturerSeatConfigRepository, never()).save(any());
    }

    // ========== DELETE CONFIGURATION TESTS ==========

    @Test
    void deleteConfiguration_ExistingId_DeletesSuccessfully() {
        // Given
        when(manufacturerSeatConfigRepository.existsById(testId)).thenReturn(true);

        // When
        manufacturerSeatConfigService.deleteConfiguration(testId);

        // Then
        verify(manufacturerSeatConfigRepository).existsById(testId);
        verify(manufacturerSeatConfigRepository).deleteById(testId);
    }

    @Test
    void deleteConfiguration_NonExistingId_ThrowsException() {
        // Given
        Long nonExistentId = 999L;
        when(manufacturerSeatConfigRepository.existsById(nonExistentId)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> manufacturerSeatConfigService.deleteConfiguration(nonExistentId));

        assertEquals("Configuration with ID 999 not found", exception.getMessage());
        verify(manufacturerSeatConfigRepository).existsById(nonExistentId);
        verify(manufacturerSeatConfigRepository, never()).deleteById(any());
    }

    // ========== GET AVAILABLE MANUFACTURERS TESTS ==========

    @Test
    void getAvailableManufacturers_MultipleConfigurations_ReturnsManufacturerNames() {
        // Given
        ManufacturerSeatConfig config1 = new ManufacturerSeatConfig();
        config1.setManufacturer("Boeing");
        ManufacturerSeatConfig config2 = new ManufacturerSeatConfig();
        config2.setManufacturer("Airbus");
        ManufacturerSeatConfig config3 = new ManufacturerSeatConfig();
        config3.setManufacturer("Embraer");

        when(manufacturerSeatConfigRepository.findAll())
                .thenReturn(Arrays.asList(config1, config2, config3));

        // When
        List<String> result = manufacturerSeatConfigService.getAvailableManufacturers();

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Boeing"));
        assertTrue(result.contains("Airbus"));
        assertTrue(result.contains("Embraer"));
        verify(manufacturerSeatConfigRepository).findAll();
    }

    @Test
    void getAvailableManufacturers_EmptyRepository_ReturnsEmptyList() {
        // Given
        when(manufacturerSeatConfigRepository.findAll()).thenReturn(Collections.emptyList());

        // When
        List<String> result = manufacturerSeatConfigService.getAvailableManufacturers();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(manufacturerSeatConfigRepository).findAll();
    }

    // ========== INITIALIZE DEFAULT CONFIGURATIONS TESTS ==========

    @Test
    void initializeDefaultConfigurations_EmptyRepository_CreatesDefaultConfigurations() {
        // Given
        when(manufacturerSeatConfigRepository.count()).thenReturn(0L);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(new ManufacturerSeatConfig());

        // When
        manufacturerSeatConfigService.initializeDefaultConfigurations();

        // Then
        verify(manufacturerSeatConfigRepository).count();
        verify(manufacturerSeatConfigRepository, times(8)).save(any(ManufacturerSeatConfig.class));
    }

    @Test
    void initializeDefaultConfigurations_ExistingConfigurations_SkipsInitialization() {
        // Given
        when(manufacturerSeatConfigRepository.count()).thenReturn(5L);

        // When
        manufacturerSeatConfigService.initializeDefaultConfigurations();

        // Then
        verify(manufacturerSeatConfigRepository).count();
        verify(manufacturerSeatConfigRepository, never()).save(any(ManufacturerSeatConfig.class));
    }

    @Test
    void initializeDefaultConfigurations_DefaultConfigurationValues_AreCorrect() {
        // Given
        when(manufacturerSeatConfigRepository.count()).thenReturn(0L);

        // When
        manufacturerSeatConfigService.initializeDefaultConfigurations();

        // Then
        verify(manufacturerSeatConfigRepository, times(8)).save(argThat(config -> {
            // Verify that saved configurations have expected manufacturers
            String manufacturer = config.getManufacturer();
            return manufacturer.equals("Boeing") || manufacturer.equals("Airbus") ||
                   manufacturer.equals("Embraer") || manufacturer.equals("Bombardier") ||
                   manufacturer.equals("ATR") || manufacturer.equals("Cessna") ||
                   manufacturer.equals("Gulfstream") || manufacturer.equals("Dassault");
        }));
    }

    // ========== INTEGRATION TESTS ==========

    @Test
    void completeWorkflow_CreateReadUpdateDelete_Success() {
        // Given - Create
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase("TestManufacturer"))
                .thenReturn(false);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(testEntity);

        ManufacturerSeatConfigRequest createRequest = new ManufacturerSeatConfigRequest();
        createRequest.setManufacturer("TestManufacturer");
        createRequest.setEconomySeats(100);
        createRequest.setBusinessSeats(15);
        createRequest.setFirstClassSeats(5);

        // When - Create
        ManufacturerSeatConfigResponse created = manufacturerSeatConfigService.createConfiguration(createRequest);

        // Then - Verify Create
        assertNotNull(created);

        // Given - Read
        when(manufacturerSeatConfigRepository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When - Read
        Optional<ManufacturerSeatConfigResponse> found = manufacturerSeatConfigService.getConfigurationById(testId);

        // Then - Verify Read
        assertTrue(found.isPresent());

        // Given - Update
        ManufacturerSeatConfigRequest updateRequest = new ManufacturerSeatConfigRequest();
        updateRequest.setManufacturer("TestManufacturer Updated");
        updateRequest.setEconomySeats(120);
        updateRequest.setBusinessSeats(18);
        updateRequest.setFirstClassSeats(6);

        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCaseAndIdNot("TestManufacturer Updated", testId))
                .thenReturn(false);

        // When - Update
        ManufacturerSeatConfigResponse updated = manufacturerSeatConfigService.updateConfiguration(testId, updateRequest);

        // Then - Verify Update
        assertNotNull(updated);

        // Given - Delete
        when(manufacturerSeatConfigRepository.existsById(testId)).thenReturn(true);

        // When - Delete
        assertDoesNotThrow(() -> manufacturerSeatConfigService.deleteConfiguration(testId));

        // Then - Verify all operations were called
        verify(manufacturerSeatConfigRepository, times(2)).save(any(ManufacturerSeatConfig.class)); // Called twice: create + update
        verify(manufacturerSeatConfigRepository, times(2)).findById(testId); // Called twice: read + update
        verify(manufacturerSeatConfigRepository).deleteById(testId);
    }

    // ========== EDGE CASES TESTS ==========

    @Test
    void createConfiguration_ZeroSeatsAllowed_Success() {
        // Given
        ManufacturerSeatConfigRequest zeroSeatsRequest = new ManufacturerSeatConfigRequest();
        zeroSeatsRequest.setManufacturer("ZeroSeats");
        zeroSeatsRequest.setEconomySeats(0);
        zeroSeatsRequest.setBusinessSeats(0);
        zeroSeatsRequest.setFirstClassSeats(0);

        ManufacturerSeatConfig zeroSeatsEntity = new ManufacturerSeatConfig();
        zeroSeatsEntity.setManufacturerId(2L);
        zeroSeatsEntity.setManufacturer("ZeroSeats");
        zeroSeatsEntity.setEconomySeats(0);
        zeroSeatsEntity.setBusinessSeats(0);
        zeroSeatsEntity.setFirstClassSeats(0);

        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCase("ZeroSeats"))
                .thenReturn(false);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(zeroSeatsEntity);

        // When
        ManufacturerSeatConfigResponse result = manufacturerSeatConfigService.createConfiguration(zeroSeatsRequest);

        // Then
        assertNotNull(result);
        assertEquals("ZeroSeats", result.getManufacturer());
        assertEquals(0, result.getEconomySeats());
        assertEquals(0, result.getBusinessSeats());
        assertEquals(0, result.getFirstClassSeats());
    }

    @Test
    void updateConfiguration_SameManufacturerName_Success() {
        // Given - Update with same manufacturer name should not conflict
        when(manufacturerSeatConfigRepository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(manufacturerSeatConfigRepository.existsByManufacturerIgnoreCaseAndIdNot(testManufacturer, testId))
                .thenReturn(false);
        when(manufacturerSeatConfigRepository.save(any(ManufacturerSeatConfig.class)))
                .thenReturn(testEntity);

        // When
        ManufacturerSeatConfigResponse result = manufacturerSeatConfigService.updateConfiguration(testId, testRequest);

        // Then
        assertNotNull(result);
        assertEquals(testManufacturer, result.getManufacturer());
        verify(manufacturerSeatConfigRepository).save(any(ManufacturerSeatConfig.class));
    }
}
