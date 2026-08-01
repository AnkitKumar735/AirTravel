package com.airtravel.booking_service.notification;

import com.airtravel.booking_service.entity.Booking;
import com.airtravel.booking_service.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationEventConsumerTest {
    private NotificationService notificationService;
    private BookingRepository bookingRepository;
    private NotificationEventConsumer consumer;

    @BeforeEach
    void setup() {
        notificationService = Mockito.mock(NotificationService.class);
        bookingRepository = Mockito.mock(BookingRepository.class);
        consumer = new NotificationEventConsumer(notificationService, bookingRepository);
    }

    @Test
    void handleBookingEvents_savesWhenUserPresent() {
        NotificationEvent evt = new NotificationEvent(NotificationEvent.EventType.BOOKING_CONFIRMED, 5L, 10L, 55L, "t", "m", null);
        consumer.handleBookingEvents(evt);
        verify(notificationService, times(1)).save(any());
        // userId null -> ignored
        consumer.handleBookingEvents(new NotificationEvent(NotificationEvent.EventType.BOOKING_CONFIRMED, 5L, 10L, null, "t", "m", null));
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void handleFlightEvents_onlyForConfirmedBookings() {
        Booking confirmed = new Booking(1L, 99L, "A", "a@b.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.TEN);
        confirmed.confirmPayment(Booking.PaymentMethod.CREDIT_CARD, "X"); // sets CONFIRMED
        Booking pending = new Booking(2L, 99L, "B", "b@b.com", 1, Booking.TravelClass.ECONOMY, BigDecimal.TEN);
        when(bookingRepository.findByFlightId(99L)).thenReturn(List.of(confirmed, pending));
        NotificationEvent evt = new NotificationEvent(NotificationEvent.EventType.FLIGHT_DELAYED, 99L, null, null, "Delay", "Flight delayed", null);
        consumer.handleFlightEvents(evt);
        verify(notificationService, times(1)).save(any());
    }
}

