package com.airtravel.booking_service.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookingServiceConfigTest {
    @Test
    void configLoads() { assertNotNull(new BookingServiceConfig()); }
}

