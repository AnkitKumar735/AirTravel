package com.airtravel.api_gateway.exception;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * Global Exception Handler for API Gateway
 * Provides consistent error responses across all gateway operations
 */
@Component
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        // Set response headers
        response.getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        // Removed wildcard CORS headers that caused duplicate Access-Control-Allow-Origin with SecurityConfig
        // response.getHeaders().add("Access-Control-Allow-Origin", "*");
        // response.getHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        // response.getHeaders().add("Access-Control-Allow-Headers", "Authorization, Content-Type");

        String errorMessage;
        HttpStatus status;

        // Handle different types of exceptions
        if (ex instanceof org.springframework.security.access.AccessDeniedException) {
            status = HttpStatus.FORBIDDEN;
            errorMessage = "Access denied: Insufficient permissions";
        } else if (ex instanceof org.springframework.security.authentication.AuthenticationCredentialsNotFoundException) {
            status = HttpStatus.UNAUTHORIZED;
            errorMessage = "Authentication required: Missing or invalid JWT token";
        } else if (ex instanceof java.net.ConnectException) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            errorMessage = "Service temporarily unavailable: " + ex.getMessage();
        } else if (ex instanceof org.springframework.web.server.ResponseStatusException statusException) {
            status = HttpStatus.valueOf(statusException.getStatusCode().value());
            errorMessage = statusException.getReason() != null ? statusException.getReason() : "Gateway error";
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorMessage = "Internal gateway error: " + ex.getMessage();
        }

        response.setStatusCode(status);

        // Create error response body
        String errorBody = String.format(
            "{\"error\":\"%s\",\"message\":\"%s\",\"timestamp\":\"%s\",\"path\":\"%s\",\"status\":%d}",
            status.getReasonPhrase(),
            errorMessage,
            LocalDateTime.now(),
            exchange.getRequest().getPath(),
            status.value()
        );

        DataBuffer buffer = response.bufferFactory().wrap(errorBody.getBytes());
        return response.writeWith(Mono.just(buffer));
    }
}
