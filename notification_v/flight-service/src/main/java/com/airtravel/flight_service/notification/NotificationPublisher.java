package com.airtravel.flight_service.notification;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.airtravel.flight_service.config.NotificationMessagingConfig.EXCHANGE;

@Component
public class NotificationPublisher {
    private static final Logger log = LoggerFactory.getLogger(NotificationPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public NotificationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    private void publish(String routingKey, NotificationEvent event) {
        // Structured log before publish
        if (log.isInfoEnabled()) {
            log.info("[RabbitMQ][Publish] routingKey={} eventType={} flightId={} bookingId={} userId={} title={} msg={} metadataKeys={}",
                    routingKey,
                    event != null ? event.getEventType() : null,
                    event != null ? event.getFlightId() : null,
                    event != null ? event.getBookingId() : null,
                    event != null ? event.getUserId() : null,
                    event != null ? event.getTitle() : null,
                    event != null ? abbreviate(event.getMessage(), 160) : null,
                    event != null && event.getMetadata() != null ? event.getMetadata().keySet() : null);
        }
        try {
            rabbitTemplate.convertAndSend(EXCHANGE, routingKey, event);
            if (log.isDebugEnabled() && event != null && event.getMetadata() != null) {
                log.debug("[RabbitMQ][Publish] metadata={} ", event.getMetadata());
            }
        } catch (Exception e) {
            log.error("[RabbitMQ][Publish][FAIL] routingKey={} reason={} eventType={} flightId={} bookingId={}",
                    routingKey, e.getMessage(),
                    event != null ? event.getEventType() : null,
                    event != null ? event.getFlightId() : null,
                    event != null ? event.getBookingId() : null, e);
        }
    }

    private String abbreviate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }

    public void flightDelayed(NotificationEvent event) { publish("flight.delayed", event); }
    public void flightCancelled(NotificationEvent event) { publish("flight.cancelled", event); }
}
