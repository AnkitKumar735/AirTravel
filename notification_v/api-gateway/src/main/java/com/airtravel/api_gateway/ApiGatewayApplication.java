package com.airtravel.api_gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ApiGatewayApplication {

    private static final Logger log = LoggerFactory.getLogger(ApiGatewayApplication.class);

    public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
		log.info("""
                ====================================================================
                  🌐 SECURE API GATEWAY STARTED SUCCESSFULLY! 🌐
                ====================================================================
                  📍 Gateway: http://localhost:8080
                  🔒 Security: JWT Authentication Enabled
                  🔀 Routing to:
                     🔐 Auth Service: http://localhost:8081
                     ✈️ Flight Service: http://localhost:8082
                        ├── Aircraft Management: /api/aircraft/**
                        ├── Crew Management: /api/crew/**
                        ├── Route Management: /api/routes/**
                        └── Flight Management: /api/flights/**
                     🎫 Booking Service: http://localhost:8083
                     📧 Notification Service: http://localhost:8084
                  📚 API Docs: http://localhost:8080/swagger-ui.html
                  🔑 Authentication:
                     • Public Endpoints: /api/auth/login, /api/auth/register
                     • Protected Endpoints: All others require JWT token
                     • Admin Only: Aircraft, Crew, Route management
                     • Passenger Access: Bookings, Profile management
                ====================================================================
                """);
	}

}
