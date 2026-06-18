package com.mycompany.pbl.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private final AuthService authService = new AuthService();

    @Test
    void adminIdFromEmail() {
        assertEquals("example", authService.adminIdFromEmail("example@admin.com"));
        assertEquals("ali", authService.adminIdFromEmail("ali@admin.com"));
    }

    @Test
    void validateStudentSignup() {
        assertTrue(authService.validateStudentSignup("a@student.com", "secret1"));
        assertFalse(authService.validateStudentSignup("a@gmail.com", "secret1"));
        assertFalse(authService.validateStudentSignup("a@student.com", "123"));
    }

    @Test
    void validateLoginCredentials() {
        assertTrue(authService.validateLoginCredentials("u@student.com", "pass"));
        assertFalse(authService.validateLoginCredentials("", "pass"));
    }

    @Test
    void validateAdminSignup() {
        assertTrue(authService.validateAdminSignup("a@admin.com", "secret1"));
        assertFalse(authService.validateAdminSignup("a@student.com", "secret1"));
    }

    @Test
    void adminIdFromEmailWithoutAt() {
        assertEquals("admin", authService.adminIdFromEmail(null));
        assertEquals("admin", authService.adminIdFromEmail("nouser"));
    }
}
