package com.airtravel.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway Route Configuration with Security Headers
 * Enhanced routing with security context propagation
 */
@Configuration
public class GatewayConfig {

    private static final String X_GATEWAY_SOURCE = "X-Gateway-Source";
    private static final String API_GATEWAY = "api-gateway";
    private static final String PORT_8081 = "http://localhost:8081";
    private static final String PORT_8082 = "http://localhost:8082";
    private static final String PORT_8083 = "http://localhost:8083";
    private static final String PORT_8084 = "http://localhost:8084";

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth Service Routes (Port 8081)
                .route("auth-service", r -> r.path("/api/auth/**")
                        .filters(f -> f
                                .removeRequestHeader("Authorization") // Remove for auth endpoints
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8081))

                // Flight Service Routes (Port 8082) - Includes Aircraft, Crew, Routes
                .route("flight-service", r -> r.path("/api/flights/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8082))

                // Passenger Flight Search Routes (Port 8082) - Epic 4.1
                .route("passenger-flight-service", r -> r.path("/api/passenger/flights/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8082))

                .route("aircraft-service", r -> r.path("/api/aircraft/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8082))

                .route("crew-service", r -> r.path("/api/crew/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8082))

                .route("routes-service", r -> r.path("/api/routes/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8082))

                // Booking Service Routes (Port 8083)
                .route("booking-service", r -> r.path("/api/bookings/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8083))

                // Notification Service Routes (Port 8084)
                .route("notification-service", r -> r.path("/api/notifications/**")
                        .filters(f -> f
                                .preserveHostHeader()
                                .addRequestHeader(X_GATEWAY_SOURCE, API_GATEWAY))
                        .uri(PORT_8084))

                .build();
    }
}
