package com.airtravel.api_gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ApiGatewayApplicationTest {

    @Test
    @DisplayName("Main method starts application without exceptions")
    void testMainRuns() {
        assertDoesNotThrow(() -> ApiGatewayApplication.main(new String[]{"--server.port=0"}));
    }
}

