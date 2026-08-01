package com.airtravel.booking_service.notification;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.repository.BookingRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static com.airtravel.booking_service.config.NotificationMessagingConfig.BOOKING_EVENTS_QUEUE;
import static com.airtravel.booking_service.config.NotificationMessagingConfig.FLIGHT_EVENTS_QUEUE;

@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationService notificationService;
    private final BookingRepository bookingRepository;

    public NotificationEventConsumer(NotificationService notificationService, BookingRepository bookingRepository) {
        this.notificationService = notificationService;
        this.bookingRepository = bookingRepository;
    }

    @RabbitListener(queues = BOOKING_EVENTS_QUEUE)
    @Transactional
    public void handleBookingEvents(NotificationEvent event) {
        if (event == null) {
            log.warn("[RabbitMQ][Consume][Booking] Received null event");
            return;
        }
        log.info("[RabbitMQ][Consume][Booking] eventType={} bookingId={} flightId={} userId={} title={} msg={}",
                event.getEventType(), event.getBookingId(), event.getFlightId(), event.getUserId(),
                event.getTitle(), abbreviate(event.getMessage(),160));
        try {
            if (event.getUserId() == null) {
                log.debug("[RabbitMQ][Consume][Booking] Skipping event without userId bookingId={} flightId={}", event.getBookingId(), event.getFlightId());
                return; // booking events always targeted
            }
            Notification notification = new Notification(
                    event.getUserId(),
                    event.getFlightId(),
                    event.getBookingId(),
                    event.getEventType(),
                    event.getTitle(),
                    event.getMessage()
            );
            notificationService.save(notification);
            log.info("[RabbitMQ][Persist][Booking] notificationId={} userId={} bookingId={} flightId={}",
                    notification.getId(), notification.getUserId(), notification.getBookingId(), notification.getFlightId());
        } catch (Exception e) {
            log.error("[RabbitMQ][Consume][Booking][FAIL] bookingId={} flightId={} reason={}", event.getBookingId(), event.getFlightId(), e.getMessage(), e);
        }
    }

    @RabbitListener(queues = FLIGHT_EVENTS_QUEUE)
    @Transactional
    public void handleFlightEvents(NotificationEvent event) {
        if (event == null) {
            log.warn("[RabbitMQ][Consume][Flight] Received null event");
            return;
        }
        log.info("[RabbitMQ][Consume][Flight] eventType={} flightId={} title={} msg={} metadataKeys={}",
                event.getEventType(), event.getFlightId(), event.getTitle(), abbreviate(event.getMessage(),160),
                event.getMetadata() != null ? event.getMetadata().keySet() : null);
        try {
            if (event.getEventType() == NotificationEvent.EventType.FLIGHT_DELAYED ||
                event.getEventType() == NotificationEvent.EventType.FLIGHT_CANCELLED) {
                if (event.getFlightId() == null) {
                    log.debug("[RabbitMQ][Consume][Flight] Skipping event without flightId eventType={}", event.getEventType());
                    return;
                }
                List<Booking> bookings = bookingRepository.findByFlightId(event.getFlightId());
                log.debug("[RabbitMQ][Consume][Flight] Found {} bookings for flightId={}", bookings.size(), event.getFlightId());

                java.time.LocalDateTime newDeparture = null;
                java.time.LocalDateTime originalDeparture = null;
                Integer delayMinutes = null;
                if (event.getMetadata() != null) {
                    Object depObj = event.getMetadata().get("departureTime");
                    Object origObj = event.getMetadata().get("originalDepartureTime");
                    Object delayObj = event.getMetadata().get("delayMinutes");
                    if (depObj instanceof String s && !s.isBlank()) {
                        try { newDeparture = java.time.LocalDateTime.parse(s.replace("Z", "")); } catch (Exception ignore) {}
                    }
                    if (origObj instanceof String s2 && !s2.isBlank()) {
                        try { originalDeparture = java.time.LocalDateTime.parse(s2.replace("Z", "")); } catch (Exception ignore) {}
                    }
                    if (delayObj instanceof Number n) delayMinutes = n.intValue();
                    else if (delayObj instanceof String ds && !ds.isBlank()) {
                        try { delayMinutes = Integer.parseInt(ds); } catch (NumberFormatException ignore) {}
                    }
                }

                int notificationsPersisted = 0;
                for (Booking b : bookings) {
                    if (b.getBookingStatus() == Booking.BookingStatus.CONFIRMED) {
                        boolean updated = false;
                        if (newDeparture != null && (b.getDepartureTime() == null || !b.getDepartureTime().isEqual(newDeparture))) {
                            var arrival = b.getArrivalTime(); // preserve existing arrival snapshot
                            if (originalDeparture != null || delayMinutes != null) {
                                b.updateFlightDetails(b.getFlightNumber(), b.getOriginCity(), b.getDestinationCity(), newDeparture, arrival, originalDeparture, delayMinutes);
                            } else {
                                b.updateFlightDetails(b.getFlightNumber(), b.getOriginCity(), b.getDestinationCity(), newDeparture, arrival);
                            }
                            updated = true;
                        }
                        if (updated) {
                            bookingRepository.save(b); // persist booking snapshot change
                        }
                        Notification notification = new Notification(
                                b.getUserId(),
                                b.getFlightId(),
                                b.getBookingId(),
                                event.getEventType(),
                                event.getTitle(),
                                event.getMessage()
                        );
                        notificationService.save(notification);
                        notificationsPersisted++;
                    }
                }
                log.info("[RabbitMQ][Persist][Flight] flightId={} eventType={} notificationsPersisted={} delayMinutes={} newDeparture={} originalDeparture={}",
                        event.getFlightId(), event.getEventType(), notificationsPersisted, delayMinutes, newDeparture, originalDeparture);
            }
        } catch (Exception e) {
            log.error("[RabbitMQ][Consume][Flight][FAIL] flightId={} eventType={} reason={}", event.getFlightId(), event.getEventType(), e.getMessage(), e);
        }
    }

    private String abbreviate(String s, int max) { return s == null || s.length() <= max ? s : s.substring(0, max - 3) + "..."; }
}
