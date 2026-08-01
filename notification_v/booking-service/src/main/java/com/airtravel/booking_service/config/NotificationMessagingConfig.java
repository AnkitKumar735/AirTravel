package com.airtravel.booking_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class NotificationMessagingConfig {
    public static final String EXCHANGE = "notifications.exchange";
    public static final String FLIGHT_EVENTS_QUEUE = "notifications.flight";
    public static final String BOOKING_EVENTS_QUEUE = "notifications.booking";

    @Bean
    public TopicExchange notificationExchange() { return new TopicExchange(EXCHANGE, true, false); }

    @Bean
    public Queue flightEventsQueue() { return QueueBuilder.durable(FLIGHT_EVENTS_QUEUE).build(); }

    @Bean
    public Queue bookingEventsQueue() { return QueueBuilder.durable(BOOKING_EVENTS_QUEUE).build(); }

    @Bean
    public Binding flightEventsBinding(TopicExchange notificationExchange, Queue flightEventsQueue) {
        return BindingBuilder.bind(flightEventsQueue).to(notificationExchange).with("flight.*");
    }

    @Bean
    public Binding bookingEventsBinding(TopicExchange notificationExchange, Queue bookingEventsQueue) {
        return BindingBuilder.bind(bookingEventsQueue).to(notificationExchange).with("booking.*");
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() { return new Jackson2JsonMessageConverter(); }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
