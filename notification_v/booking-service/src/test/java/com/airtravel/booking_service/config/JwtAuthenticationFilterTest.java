package com.airtravel.booking_service.config;

import com.airtravel.booking_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }

    @Test
    void validTokenSetsAuthentication() throws ServletException, IOException {
        JwtService jwtService = Mockito.spy(new JwtService());
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
        // Inject jwtService via reflection
        try {
            var f = JwtAuthenticationFilter.class.getDeclaredField("jwtService");
            f.setAccessible(true);
            f.set(filter, jwtService);
        } catch (Exception e) { fail(e); }

        String token = io.jsonwebtoken.Jwts.builder()
                .subject("user@example.com")
                .claim("userId", 5L)
                .claim("role", "PASSENGER")
                .expiration(new java.util.Date(System.currentTimeMillis()+60000))
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor("airtravel-secret-key-for-jwt-token-generation-2024-secure-key".getBytes()))
                .compact();

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        verify(chain, times(1)).doFilter(any(HttpServletRequest.class), any(HttpServletResponse.class));
    }

    @Test
    void fallbackHeadersUsed() throws ServletException, IOException {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
        try {
            var f = JwtAuthenticationFilter.class.getDeclaredField("jwtService");
            f.setAccessible(true);
            f.set(filter, new JwtService());
        } catch (Exception e) { fail(e); }
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Email", "alt@example.com");
        request.addHeader("X-User-Role", "PASSENGER");
        request.addHeader("X-User-Id", "42");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, response, chain);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void invalidTokenSkipsAuth() throws ServletException, IOException {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter();
        try {
            var f = JwtAuthenticationFilter.class.getDeclaredField("jwtService");
            f.setAccessible(true);
            f.set(filter, new JwtService());
        } catch (Exception e) { fail(e); }
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid.token");
        FilterChain chain = mock(FilterChain.class);
        filter.doFilterInternal(request, new MockHttpServletResponse(), chain);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
