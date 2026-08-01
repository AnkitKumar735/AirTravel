package com.airtravel.flight_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Flight Management Microservice
 * Epic 2: Flight Management (Admin)
 */
@SpringBootApplication
@EnableScheduling
@OpenAPIDefinition(
		info = @Info(
				title = "Flight Management Service API",
				version = "1.0.0",
				description = "Flight Management Microservice for Admin Operations"
		)
)
public class FlightServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FlightServiceApplication.class, args);
		System.out.println("\n" +
				"====================================================================\n" +
				"  ✈️ FLIGHT MANAGEMENT SERVICE STARTED! (Port 8082) ✈️\n" +
				"====================================================================\n" +
				"  Epic 2: Flight Management (Admin) ✅\n" +
				"  📍 Service: http://localhost:8082\n" +
				"  📖 API Docs: http://localhost:8082/swagger-ui.html\n" +
				"  🔗 Gateway Route: http://localhost:8080/api/flights/**\n" +
				"====================================================================\n"
		);
	}
}
