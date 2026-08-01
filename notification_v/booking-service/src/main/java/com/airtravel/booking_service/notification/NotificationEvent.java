package com.airtravel.booking_service.notification;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;

/**
 * Generic notification event published to RabbitMQ.
 * Produced by booking-service (booking confirmed / cancelled) and flight-service (flight delayed / cancelled).
 */
public class NotificationEvent implements Serializable {
    public enum EventType {
        BOOKING_CONFIRMED,
        BOOKING_CANCELLED,
        FLIGHT_DELAYED,
        FLIGHT_CANCELLED
    }

    private EventType eventType;
    private Long flightId;
    private Long bookingId;
    private Long userId; // For booking scoped events. Null for broadcast (flight events)
    private String title;
    private String message;
    private Instant occurredAt = Instant.now();
    private Map<String, Object> metadata;

    public NotificationEvent() {}

    public NotificationEvent(EventType eventType, Long flightId, Long bookingId, Long userId, String title, String message, Map<String,Object> metadata) {
        this.eventType = eventType;
        this.flightId = flightId;
        this.bookingId = bookingId;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.metadata = metadata;
        this.occurredAt = Instant.now();
    }

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    public Long getFlightId() { return flightId; }
    public void setFlightId(Long flightId) { this.flightId = flightId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}

