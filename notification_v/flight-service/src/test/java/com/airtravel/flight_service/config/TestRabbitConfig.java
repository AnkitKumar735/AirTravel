package com.airtravel.flight_service.config;

import org.mockito.Mockito;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;

/**
 * Provides mock AMQP infrastructure beans for tests so that the application context
 * can load without a real RabbitMQ broker.
 */
@TestConfiguration
public class TestRabbitConfig {

    @Bean
    public ConnectionFactory connectionFactory() {
        return Mockito.mock(ConnectionFactory.class);
    }
}

