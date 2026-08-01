package com.airtravel.booking_service.notification;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class NotificationServiceTest {
    @Test
    void saveAndFind() {
        NotificationRepository repo = Mockito.mock(NotificationRepository.class);
        NotificationService service = new NotificationService(repo);
        Notification n = new Notification(1L, 2L, 3L, NotificationEvent.EventType.BOOKING_CONFIRMED, "Title", "Msg");
        when(repo.save(n)).thenReturn(n);
        assertEquals(n, service.save(n));
        when(repo.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(n));
        assertEquals(1, service.findForUser(1L).size());
        assertEquals(1, service.findRecentForUser(1L, 10).size());
    }
}

