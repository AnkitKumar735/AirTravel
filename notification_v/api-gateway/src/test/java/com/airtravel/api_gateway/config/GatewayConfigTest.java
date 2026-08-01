package com.airtravel.api_gateway.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.factory.AddRequestHeaderGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.PreserveHostHeaderGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.RemoveRequestHeaderGatewayFilterFactory;
import org.springframework.cloud.gateway.handler.predicate.PathRoutePredicateFactory;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class GatewayConfigTest {

    @Configuration
    static class MinimalGatewayBeans {
        @Bean PathRoutePredicateFactory pathRoutePredicateFactory() { return new PathRoutePredicateFactory(); }
        @Bean AddRequestHeaderGatewayFilterFactory addRequestHeaderGatewayFilterFactory() { return new AddRequestHeaderGatewayFilterFactory(); }
        @Bean RemoveRequestHeaderGatewayFilterFactory removeRequestHeaderGatewayFilterFactory() { return new RemoveRequestHeaderGatewayFilterFactory(); }
        @Bean PreserveHostHeaderGatewayFilterFactory preserveHostHeaderGatewayFilterFactory() { return new PreserveHostHeaderGatewayFilterFactory(); }
    }

    @Test
    @DisplayName("Programmatic routes in GatewayConfig are registered with expected IDs")
    void testRouteDefinitions() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(MinimalGatewayBeans.class);
            context.refresh();
            RouteLocatorBuilder builder = new RouteLocatorBuilder(context);
            GatewayConfig config = new GatewayConfig();
            RouteLocator locator = config.customRouteLocator(builder);
            Set<String> ids = locator.getRoutes().map(Route::getId).collect(Collectors.toSet()).block();
            assertNotNull(ids);
            assertEquals(8, ids.size());
            assertTrue(ids.contains("auth-service"));
            assertTrue(ids.contains("flight-service"));
            assertTrue(ids.contains("passenger-flight-service"));
            assertTrue(ids.contains("aircraft-service"));
            assertTrue(ids.contains("crew-service"));
            assertTrue(ids.contains("routes-service"));
            assertTrue(ids.contains("booking-service"));
            assertTrue(ids.contains("notification-service"));
        }
    }
}
