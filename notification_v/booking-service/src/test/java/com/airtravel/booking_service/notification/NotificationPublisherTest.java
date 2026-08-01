package com.airtravel.booking_service.notification;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;

class NotificationPublisherTest {
    @Test
    void publishSuccessAndFailure() {
        RabbitTemplate template = Mockito.mock(RabbitTemplate.class);
        NotificationPublisher publisher = new NotificationPublisher(template);
        NotificationEvent evt = new NotificationEvent();
        assertDoesNotThrow(() -> publisher.publish("booking.confirmed", evt));
        // Specify matcher types to avoid ambiguous overload
        doThrow(new RuntimeException("fail"))
                .when(template)
                .convertAndSend(eq(NotificationPublisher.EXCHANGE), eq("booking.cancelled"), any(Object.class));
        assertDoesNotThrow(() -> publisher.bookingCancelled(evt));
        assertDoesNotThrow(() -> publisher.bookingConfirmed(evt));
        assertDoesNotThrow(() -> publisher.flightCancelled(evt));
        assertDoesNotThrow(() -> publisher.flightDelayed(evt));
    }
}
