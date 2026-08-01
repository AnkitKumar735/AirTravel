package com.airtravel.booking_service.mapper;

import com.airtravel.booking_service.dto.BookingRequest;
import com.airtravel.booking_service.entity.Booking;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperTest {
    private final BookingMapper mapper = new BookingMapper();

    private Booking sampleBooking() {
        Booking b = new Booking(5L, 7L, "Jane", "jane@example.com", 3, Booking.TravelClass.FIRST_CLASS, BigDecimal.valueOf(300));
        b.updateFlightDetails("FN100", "AAA", "BBB", null, null);
        return b;
    }

    @Test
    void toEntityAndResponseCycles() {
        BookingRequest req = new BookingRequest();
        req.setFlightId(10L);
        req.setPassengerName("Alex");
        req.setPassengerEmail("alex@example.com");
        req.setSeatsRequested(2);
        Booking entity = mapper.toEntity(req, 9L, BigDecimal.valueOf(500));
        assertNotNull(entity.getBookingReference());
        var resp = mapper.toResponse(entity);
        assertEquals(entity.getBookingReference(), resp.getBookingReference());
        var hist = mapper.toHistoryResponse(entity);
        assertEquals(resp.getBookingReference(), hist.getBookingReference());
    }

    @Test
    void listMappersAndStaticVariantsHandleNull() {
        assertNull(mapper.toResponse(null));
        assertNull(mapper.toHistoryResponse(null));
        assertNull(mapper.toResponseList(null));
        assertNull(mapper.toHistoryResponseList(null));
        assertNull(BookingMapper.toBookingResponse(null));
        assertNull(BookingMapper.toBookingHistoryResponse(null));
        assertNull(BookingMapper.toBookingHistoryResponseList(null));
    }

    @Test
    void staticAndInstanceLists() {
        Booking b = sampleBooking();
        List<Booking> list = List.of(b);
        assertEquals(1, mapper.toResponseList(list).size());
        assertEquals(1, mapper.toHistoryResponseList(list).size());
        assertEquals(1, BookingMapper.toBookingHistoryResponseList(list).size());
    }
}

