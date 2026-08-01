package com.airtravel.flight_service.config;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration for Flight Service
 * CORS REMOVED - Handled by API Gateway to prevent duplicate headers
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println("[SecurityConfig] Initializing Flight Service security filter chain");
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Documentation & health
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/swagger-resources/**", "/webjars/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // Manufacturer configs - public access
                        .requestMatchers(HttpMethod.GET, "/api/aircraft/manufacturer-configs/**").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/api/aircraft/manufacturer-configs/**").permitAll()
                        // Flight public – allow ALL read-only GETs (search, details, availability, listings)
                        .requestMatchers(HttpMethod.GET, "/api/flights/**").permitAll()
                        // Flight booking integration endpoints (book/release) still require auth
                        .requestMatchers(HttpMethod.POST, "/api/flights/*/book-seats", "/api/flights/*/release-seats").hasAnyRole("ADMIN","PASSENGER")
                        // Remaining flight modification endpoints restricted to ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/flights/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/flights/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/flights/**").hasRole("ADMIN")
                        // Aircraft: allow passengers & staff to view; admin modifies
                        .requestMatchers(HttpMethod.GET, "/api/aircraft/**").hasAnyRole("ADMIN", "PASSENGER", "STAFF")
                        .requestMatchers(HttpMethod.POST, "/api/aircraft/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/aircraft/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/aircraft/**").hasRole("ADMIN")
                        // Crew
                        .requestMatchers(HttpMethod.GET, "/api/crew/**").hasAnyRole("ADMIN", "PASSENGER")
                        .requestMatchers(HttpMethod.POST, "/api/crew/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/crew/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/crew/**").hasRole("ADMIN")
                        // Routes
                        .requestMatchers("/api/routes/**").hasAnyRole("ADMIN", "PASSENGER")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex.accessDeniedHandler((req,res,e)->{
                    System.err.println("[ACCESS DENIED] URI="+req.getRequestURI()+" msg="+e.getMessage());
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden: " + req.getRequestURI());
                }))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}