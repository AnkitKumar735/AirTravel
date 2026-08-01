package com.airtravel.flight_service.scheduler;

import com.airtravel.flight_service.repository.FlightRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightStatusSchedulerTest {

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private FlightStatusScheduler scheduler;

    @Test
    void updateStatuses_NoUpdates_DoesNotThrow() {
        when(flightRepository.bulkMarkDeparted(any())).thenReturn(0);
        when(flightRepository.bulkMarkArrived(any())).thenReturn(0);
        scheduler.updateStatuses();
        verify(flightRepository).bulkMarkDeparted(any());
        verify(flightRepository).bulkMarkArrived(any());
    }

    @Test
    void updateStatuses_WithUpdates_LogsAndCompletes() {
        when(flightRepository.bulkMarkDeparted(any())).thenReturn(2);
        when(flightRepository.bulkMarkArrived(any())).thenReturn(1);
        scheduler.updateStatuses();
        verify(flightRepository).bulkMarkDeparted(any());
        verify(flightRepository).bulkMarkArrived(any());
    }
}

