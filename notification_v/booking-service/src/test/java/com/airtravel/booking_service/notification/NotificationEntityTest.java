package com.airtravel.booking_service.notification;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotificationEntityTest {
    @Test
    void gettersAndSetters() {
        Notification n = new Notification();
        n.setUserId(1L); n.setFlightId(2L); n.setBookingId(3L);
        n.setType(NotificationEvent.EventType.BOOKING_CANCELLED);
        n.setTitle("T"); n.setMessage("M"); n.setRead(true);
        assertEquals(1L, n.getUserId());
        assertEquals(2L, n.getFlightId());
        assertEquals(3L, n.getBookingId());
        assertEquals(NotificationEvent.EventType.BOOKING_CANCELLED, n.getType());
        assertEquals("T", n.getTitle());
        assertEquals("M", n.getMessage());
        assertTrue(n.isRead());
        assertNotNull(n.getCreatedAt());
    }
}

