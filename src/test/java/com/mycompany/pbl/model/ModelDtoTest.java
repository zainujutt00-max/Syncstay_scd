package com.mycompany.pbl.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelDtoTest {

    @Test
    void sessionUserAndRoles() {
        SessionUser user = new SessionUser(UserRole.ADMIN, "a1", "Admin", "a@admin.com");
        assertEquals(UserRole.ADMIN, user.getRole());
        assertEquals("a1", user.getUserId());
        assertEquals("Admin", user.getDisplayName());
        assertEquals("a@admin.com", user.getEmail());
        assertEquals(UserRole.STUDENT, UserRole.valueOf("STUDENT"));
    }

    @Test
    void adminAccountAndNotification() {
        AdminAccount admin = new AdminAccount("id1", "x@admin.com", "pass", "Name");
        assertEquals("id1", admin.getLegacyAdminId());
        assertEquals("x@admin.com", admin.getEmail());

        AppNotification n = new AppNotification("Hello", AppNotification.Type.INFO, "u1");
        assertEquals("u1", n.getTargetUserId());
        assertEquals(AppNotification.Type.INFO, n.getType());
        assertFalse(n.isRead());
        n.setRead(true);
        assertTrue(n.isRead());
    }

    @Test
    void hostelJoinAndUnblockRequests() {
        HostelJoinRequest join = new HostelJoinRequest("B1", "s1", "admin", "Boys", false);
        assertEquals(HostelJoinRequest.Status.PENDING, join.getStatus());
        join.setStatus(HostelJoinRequest.Status.BOOKED);
        assertFalse(join.isAdminToOwner());

        UnblockRequest unblock = new UnblockRequest("s1", "reason");
        assertEquals("s1", unblock.getStudentId());
        assertEquals(UnblockRequest.Status.PENDING, unblock.getStatus());
    }

    @Test
    void bookingStatusValues() {
        assertNotNull(BookingStatus.NONE);
        assertNotNull(BookingStatus.CONFIRMED);
    }
}
