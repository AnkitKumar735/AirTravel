package com.airtravel.api_gateway.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    @DisplayName("CORS configuration values are set as expected")
    void testCorsConfiguration() {
        CorsConfigurationSource source = securityConfig.corsConfigurationSource();
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build());
        CorsConfiguration config = source.getCorsConfiguration(exchange);
        assertNotNull(config);
        assertEquals(1, config.getAllowedOrigins().size());
        assertTrue(config.getAllowedOrigins().contains("http://localhost:4200"));
        assertTrue(config.getAllowedMethods().contains("GET"));
        assertTrue(config.getAllowedHeaders().contains("*"));
        assertTrue(config.getExposedHeaders().contains("X-User-Email"));
        assertEquals(3600L, config.getMaxAge());
    }

    @Test
    @DisplayName("SecurityWebFilterChain builds successfully")
    void testSecurityWebFilterChainBuilds() {
        ServerHttpSecurity http = ServerHttpSecurity.http();
        SecurityWebFilterChain chain = securityConfig.securityWebFilterChain(http);
        assertNotNull(chain);
    }
}
