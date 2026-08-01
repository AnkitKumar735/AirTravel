package com.airtravel.flight_service.scheduler;

import com.airtravel.flight_service.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDateTime;

/**
 * Periodically updates flight statuses based on current time.
 * - SCHEDULED -> DEPARTED when departureTime <= now
 * - DEPARTED  -> ARRIVED  when arrivalTime   <= now
 */
@Component
public class FlightStatusScheduler {

    @Autowired
    private FlightRepository flightRepository;

    // Run every minute with its own transaction so flush is valid
    @Scheduled(fixedDelay = 60_000)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateStatuses() {
        LocalDateTime now = LocalDateTime.now();
        int departed = flightRepository.bulkMarkDeparted(now);
        int arrived  = flightRepository.bulkMarkArrived(now);
        if (departed > 0 || arrived > 0) {
            System.out.println("[FlightStatusScheduler] Updated statuses - Departed: " + departed + ", Arrived: " + arrived + " at " + now);
        }
    }
}
