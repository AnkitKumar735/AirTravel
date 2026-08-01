package com.airtravel.booking_service.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookingRequestDtoTest {
    @Test
    void seatsSyncBetweenRequestedAndBooked() {
        BookingRequest req = new BookingRequest();
        req.setSeatsRequested(3);
        assertEquals(3, req.getSeatsBooked());
        req.setSeatsBooked(5);
        assertEquals(5, req.getSeatsRequested());
    }
}

