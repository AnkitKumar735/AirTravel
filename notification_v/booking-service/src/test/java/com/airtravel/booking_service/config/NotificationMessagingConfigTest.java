package com.airtravel.booking_service.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.*;

class NotificationMessagingConfigTest {
    private final NotificationMessagingConfig config = new NotificationMessagingConfig();

    @Test
    void beansCreated() {
        var exchange = config.notificationExchange();
        var flightQueue = config.flightEventsQueue();
        var bookingQueue = config.bookingEventsQueue();
        assertNotNull(exchange);assertNotNull(flightQueue);assertNotNull(bookingQueue);
        assertNotNull(config.flightEventsBinding(exchange, flightQueue));
        assertNotNull(config.bookingEventsBinding(exchange, bookingQueue));
        var converter = config.jackson2JsonMessageConverter();
        assertNotNull(converter);
        RabbitTemplate template = config.rabbitTemplate(new CachingConnectionFactory("localhost"), converter);
        assertNotNull(template.getMessageConverter());
    }
}

