package com.airtravel.flight_service.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private NotificationPublisher publisher;

    @Test
    void flightDelayed_PublishesEvent_NoException() {
        NotificationEvent event = new NotificationEvent(
                NotificationEvent.EventType.FLIGHT_DELAYED,
                1L, null, null,
                "Delayed", "Flight delayed", Map.of("k","v")
        );
        assertDoesNotThrow(() -> publisher.flightDelayed(event));
    }

    @Test
    void flightCancelled_PublishesEvent_NoException() {
        NotificationEvent event = new NotificationEvent(
                NotificationEvent.EventType.FLIGHT_CANCELLED,
                2L, null, null,
                "Cancelled", "Flight cancelled", Map.of()
        );
        assertDoesNotThrow(() -> publisher.flightCancelled(event));
    }

    @Test
    void publish_ExceptionIsCaughtAndDoesNotPropagate() {
        doThrow(new RuntimeException("broker down"))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(NotificationEvent.class));
        NotificationEvent event = new NotificationEvent(
                NotificationEvent.EventType.FLIGHT_DELAYED,
                3L, null, null,
                "Delayed", "Flight delayed", Map.of()
        );
        assertDoesNotThrow(() -> publisher.flightDelayed(event));
    }
}
