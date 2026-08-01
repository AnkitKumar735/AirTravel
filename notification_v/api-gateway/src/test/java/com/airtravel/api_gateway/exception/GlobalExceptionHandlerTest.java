package com.airtravel.api_gateway.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.net.ConnectException;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.http.HttpStatus;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private String handleAndRead(Throwable ex) {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test").build());
        handler.handle(exchange, ex).block();
        ServerHttpResponse response = exchange.getResponse();
        assertNotNull(response.getStatusCode());
        return response.bufferFactory().wrap(exchange.getResponse().getBody().blockFirst().asByteBuffer()).toString();
    }

    @Test
    @DisplayName("AccessDeniedException -> 403")
    void testAccessDenied() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test").build());
        handler.handle(exchange, new AccessDeniedException("Denied"))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.FORBIDDEN, exchange.getResponse().getStatusCode())))
                .block();
    }

    @Test
    @DisplayName("AuthenticationCredentialsNotFoundException -> 401")
    void testAuthCredentialsMissing() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test" ).build());
        handler.handle(exchange, new AuthenticationCredentialsNotFoundException("No creds"))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode())))
                .block();
    }

    @Test
    @DisplayName("ConnectException -> 503")
    void testConnectException() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test" ).build());
        handler.handle(exchange, new ConnectException("Refused"))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exchange.getResponse().getStatusCode())))
                .block();
    }

    @Test
    @DisplayName("ResponseStatusException -> status propagated")
    void testResponseStatusException() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test" ).build());
        handler.handle(exchange, new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.NOT_FOUND, exchange.getResponse().getStatusCode())))
                .block();
    }

    @Test
    @DisplayName("ResponseStatusException without explicit reason uses default message")
    void testResponseStatusExceptionNullReason() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test").build());
        handler.handle(exchange, new ResponseStatusException(HttpStatus.BAD_REQUEST))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.BAD_REQUEST, exchange.getResponse().getStatusCode())))
                .block();
    }

    @Test
    @DisplayName("Generic exception -> 500")
    void testGenericException() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/test" ).build());
        handler.handle(exchange, new RuntimeException("Boom"))
                .then(Mono.fromRunnable(() -> assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exchange.getResponse().getStatusCode())))
                .block();
    }
}
