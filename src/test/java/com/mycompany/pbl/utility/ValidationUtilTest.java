package com.mycompany.pbl.utility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validStudentEmail() {
        assertTrue(ValidationUtil.isValidStudentEmail("ali@student.com"));
        assertFalse(ValidationUtil.isValidStudentEmail("ali@gmail.com"));
    }

    @Test
    void validAdminEmail() {
        assertTrue(ValidationUtil.isValidAdminEmail("x@admin.com"));
        assertFalse(ValidationUtil.isValidAdminEmail("x@student.com"));
    }

    @Test
    void validPasswordMinLength() {
        assertTrue(ValidationUtil.isValidPassword("123456"));
        assertFalse(ValidationUtil.isValidPassword("12345"));
    }

    @Test
    void requireNonBlankThrows() {
        assertEquals("Ali", ValidationUtil.requireNonBlank("  Ali ", "name"));
        assertThrows(IllegalArgumentException.class, () -> ValidationUtil.requireNonBlank("  ", "name"));
    }

    @Test
    void validOwnerEmailAndBlank() {
        assertTrue(ValidationUtil.isValidOwnerEmail("owner@owner.com"));
        assertFalse(ValidationUtil.isValidOwnerEmail("owner@gmail.com"));
        assertFalse(ValidationUtil.isValidOwnerEmail(null));
        assertTrue(ValidationUtil.isBlank(null));
        assertTrue(ValidationUtil.isBlank("   "));
        assertFalse(ValidationUtil.isBlank("x"));
    }

    @Test
    void wardenAndPlatformAdminEmails() {
        assertTrue(ValidationUtil.isValidWardenEmail("x@warden.com"));
        assertTrue(ValidationUtil.isValidPlatformAdminEmail("admin@syncstay.com"));
        assertFalse(ValidationUtil.isValidPlatformAdminEmail("other@syncstay.com"));
        assertFalse(ValidationUtil.isValidAdminEmail(null));
    }
}
