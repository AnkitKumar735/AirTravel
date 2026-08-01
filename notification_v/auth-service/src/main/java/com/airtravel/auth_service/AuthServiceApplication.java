package com.airtravel.auth_service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthServiceApplication {

	private static final Logger logger = LoggerFactory.getLogger(AuthServiceApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(AuthServiceApplication.class, args);

		logger.info("""
				====================================================================
				  🔐 AUTHENTICATION SERVICE STARTED! (Port 8081) 🔐
				====================================================================
				  Epic 1: User Authentication & Management ✅
				  📍 Service: http://localhost:8081
				  📖 API Docs: http://localhost:8081/swagger-ui.html
				  🔗 Gateway Route: http://localhost:8080/api/auth/**
				===================================================================="""
		);
	}

}
