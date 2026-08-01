package com.airtravel.booking_service.controller;

import com.airtravel.booking_service.entity.Booking;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for provisional (not yet persisted) bookings.
 * Keyed by bookingReference. Cleared only when confirmed or manually removed.
 * NOTE: For production, move this to a distributed cache / DB with TTL.
 */
@Component
public class ProvisionalBookingStore {

    private static class Entry {
        Booking booking;
        Instant created = Instant.now();
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public void put(Booking booking) {
        Entry e = new Entry();
        e.booking = booking;
        store.put(booking.getBookingReference(), e);
    }

    public Booking get(String bookingReference) {
        Entry e = store.get(bookingReference);
        return e == null ? null : e.booking;
    }

    public void remove(String bookingReference) {
        store.remove(bookingReference);
    }

    public int size() { return store.size(); }
}

