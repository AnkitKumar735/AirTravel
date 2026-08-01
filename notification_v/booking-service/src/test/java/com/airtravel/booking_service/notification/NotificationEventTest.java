package com.airtravel.booking_service.notification;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationEventTest {
    @Test
    void constructorsAndGetters() {
        NotificationEvent evt = new NotificationEvent(NotificationEvent.EventType.BOOKING_CONFIRMED, 1L, 2L, 3L,
                "Title", "Message", Map.of("k","v"));
        assertEquals(NotificationEvent.EventType.BOOKING_CONFIRMED, evt.getEventType());
        assertEquals(1L, evt.getFlightId());
        assertEquals(2L, evt.getBookingId());
        assertEquals(3L, evt.getUserId());
        assertEquals("Title", evt.getTitle());
        assertEquals("Message", evt.getMessage());
        assertNotNull(evt.getOccurredAt());
        assertEquals("v", evt.getMetadata().get("k"));
        // setters
        evt.setEventType(NotificationEvent.EventType.FLIGHT_DELAYED);
        evt.setFlightId(5L); evt.setBookingId(6L); evt.setUserId(7L);
        evt.setTitle("T2"); evt.setMessage("M2");
        Instant now = Instant.now(); evt.setOccurredAt(now);
        evt.setMetadata(Map.of());
        assertEquals(NotificationEvent.EventType.FLIGHT_DELAYED, evt.getEventType());
        assertEquals(5L, evt.getFlightId());
        assertEquals(6L, evt.getBookingId());
        assertEquals(7L, evt.getUserId());
        assertEquals("T2", evt.getTitle());
        assertEquals("M2", evt.getMessage());
        assertEquals(now, evt.getOccurredAt());
        assertTrue(evt.getMetadata().isEmpty());
    }
}

