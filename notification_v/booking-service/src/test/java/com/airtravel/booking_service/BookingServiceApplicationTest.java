package com.airtravel.booking_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class BookingServiceApplicationTest {
    @Test
    void main_runsWithInMemoryH2() {
        // Ensure repository beans load (H2 in-memory) and then run & close context
        assertDoesNotThrow(() -> {
            var ctx = new SpringApplicationBuilder(BookingServiceApplication.class)
                    .properties(
                            "spring.datasource.url=jdbc:h2:mem:bookingtest;DB_CLOSE_DELAY=-1;MODE=MySQL",
                            "spring.datasource.driverClassName=org.h2.Driver",
                            "spring.datasource.username=sa",
                            "spring.datasource.password=",
                            "spring.jpa.hibernate.ddl-auto=create-drop",
                            "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
                            "spring.main.web-application-type=none",
                            "spring.main.lazy-initialization=true",
                            "logging.level.org.springframework=ERROR"
                    )
                    .run();
            ctx.close();
        });
    }
}
