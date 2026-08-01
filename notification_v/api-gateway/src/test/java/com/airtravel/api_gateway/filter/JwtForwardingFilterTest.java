package com.airtravel.api_gateway.filter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class JwtForwardingFilterTest {

    @Test
    @DisplayName("Authorization header is forwarded and X-Forwarded-Auth added")
    void testForwarding() {
        JwtForwardingFilter factory = new JwtForwardingFilter();
        GatewayFilter filter = factory.apply(new Object());

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token123")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            assertEquals("Bearer token123", ex.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
            assertEquals("Bearer token123", ex.getRequest().getHeaders().getFirst("X-Forwarded-Auth"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(chainCalled.get());
    }

    @Test
    @DisplayName("No Authorization header leaves request unchanged")
    void testNoHeader() {
        JwtForwardingFilter factory = new JwtForwardingFilter();
        GatewayFilter filter = factory.apply(new Object());

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            assertNull(ex.getRequest().getHeaders().getFirst("X-Forwarded-Auth"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(chainCalled.get());
    }

    @Test
    @DisplayName("Non-Bearer Authorization header passes through without X-Forwarded-Auth")
    void testNonBearerHeader() {
        JwtForwardingFilter factory = new JwtForwardingFilter();
        GatewayFilter filter = factory.apply(new Object());

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/test")
                .header(HttpHeaders.AUTHORIZATION, "Basic abc123")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicBoolean chainCalled = new AtomicBoolean(false);
        GatewayFilterChain chain = ex -> {
            chainCalled.set(true);
            assertEquals("Basic abc123", ex.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
            assertNull(ex.getRequest().getHeaders().getFirst("X-Forwarded-Auth"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertTrue(chainCalled.get());
    }
}
