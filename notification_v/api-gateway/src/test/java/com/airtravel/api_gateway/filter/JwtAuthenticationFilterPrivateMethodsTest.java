package com.airtravel.api_gateway.filter;

import com.airtravel.api_gateway.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationFilterPrivateMethodsTest {

    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new JwtService());

    private Object invoke(String name, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = JwtAuthenticationFilter.class.getDeclaredMethod(name, paramTypes);
        m.setAccessible(true);
        return m.invoke(filter, args);
    }

    @Test
    @DisplayName("isAdminOnlyEndpoint returns false for /api/aircraft/health (non-admin branch not reachable via filter path)")
    void testAircraftHealthAdminOnlyFalseBranch() throws Exception {
        boolean result = (boolean) invoke("isAdminOnlyEndpoint", new Class[]{String.class}, "/api/aircraft/health");
        assertFalse(result);
    }

    @Test
    @DisplayName("isAdminOnlyEndpoint returns true for /api/aircraft/model (admin branch)")
    void testAircraftModelAdminOnlyTrueBranch() throws Exception {
        boolean result = (boolean) invoke("isAdminOnlyEndpoint", new Class[]{String.class}, "/api/aircraft/model");
        assertTrue(result);
    }

    @Test
    @DisplayName("hasRequiredRole passenger endpoint accepts PASSENGER role")
    void testHasRequiredRolePassengerEndpoint() throws Exception {
        boolean result = (boolean) invoke("hasRequiredRole", new Class[]{String.class, String.class}, "/api/bookings/create", "PASSENGER");
        assertTrue(result);
    }

    @Test
    @DisplayName("hasRequiredRole admin only endpoint rejects PASSENGER role")
    void testHasRequiredRoleAdminRejectsPassenger() throws Exception {
        boolean result = (boolean) invoke("hasRequiredRole", new Class[]{String.class, String.class}, "/api/aircraft/model", "PASSENGER");
        assertFalse(result);
    }
}

