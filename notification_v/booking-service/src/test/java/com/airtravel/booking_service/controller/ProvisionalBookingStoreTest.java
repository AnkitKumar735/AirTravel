package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.entity.Booking;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProvisionalBookingStoreTest {
    @Test
    void putGetRemoveSize() {
        ProvisionalBookingStore store = new ProvisionalBookingStore();
        Booking b = new Booking(1L, 2L, "Test", "t@e.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.TEN);
        String ref = b.getBookingReference();
        assertNull(store.get(ref));
        store.put(b);
        assertEquals(1, store.size());
        assertNotNull(store.get(ref));
        store.remove(ref);
        assertNull(store.get(ref));
        assertEquals(0, store.size());
    }
}

