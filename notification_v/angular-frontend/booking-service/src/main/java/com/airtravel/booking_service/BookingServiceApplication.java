package com.airtravel.booking_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

/**
 * Booking Microservice
 * Handles passenger flight search, booking, and history
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Booking Service API",
        version = "1.0.0",
        description = "Booking Microservice for Passenger Operations"
    )
)
public class BookingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
        System.out.println("\n" +
                "====================================================================\n" +
                "  🎫 BOOKING SERVICE STARTED! (Port 8083) 🎫\n" +
                "====================================================================\n" +
                "  Passenger Operations: Search, Book, Cancel ✅\n" +
                "  📍 Service: http://localhost:8083\n" +
                "  📖 API Docs: http://localhost:8083/swagger-ui.html\n" +
                "  🔗 Gateway Route: http://localhost:8080/api/bookings/**\n" +
                "====================================================================\n"
        );
    }
}
