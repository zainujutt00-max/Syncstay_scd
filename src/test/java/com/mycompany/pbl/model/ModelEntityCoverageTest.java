package com.mycompany.pbl.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelEntityCoverageTest {

    @Test
    void paymentRecordAndInboxItem() {
        PaymentRecord payment = new PaymentRecord("s1", 100, PaymentRecord.Kind.STUDENT_ROOM);
        assertEquals("s1", payment.getUserId());
        assertEquals(100, payment.getAmount());
        payment.setPaymentMethod("Bank");
        assertEquals("Bank", payment.getPaymentMethod());
        payment.setStatus(PaymentRecord.Status.PAID);
        assertEquals(PaymentRecord.Status.PAID, payment.getStatus());

        InboxItem item = new InboxItem();
        item.setRequestId("R1");
        item.setKind(InboxItem.Kind.ROOMMATE);
        item.setDirection(InboxItem.Direction.INCOMING);
        item.setOtherPartyId("other");
        item.setOtherPartyName("Other");
        item.setStatus("PENDING");
        item.setCompatibilityScore(88.5);
        item.setSkillName("Java");
        item.setSkillMode("TEACH");
        item.setActionable(true);
        assertEquals(InboxItem.Kind.ROOMMATE, item.getKind());
        assertTrue(item.isActionable());
    }

    @Test
    void hostelReviewAndRegistrationRequest() {
        HostelReview review = new HostelReview("s1", "Ali", "B1", "Hostel", 4, "Good");
        assertEquals(4, review.getRating());
        review.setComment("Updated");
        assertEquals("Updated", review.getComment());

        HostelRegistrationRequest req = new HostelRegistrationRequest("o1", "Owner", "o@test.com",
                "Tower", "Boys", 3, 4, "Karachi");
        req.setRentPerMonth(30000);
        req.setFloorRoomLayout("3,4,5");
        req.setStatus(RequestStatus.APPROVED);
        assertEquals(30000, req.getRentPerMonth());
        assertEquals(RequestStatus.APPROVED, req.getStatus());
    }

    @Test
    void ownerAccountAndOsmPlace() {
        OwnerAccount owner = new OwnerAccount("o1", "o@test.com", "pass", "Owner");
        owner.setAccountBlocked(true);
        owner.setBlockReason("Test");
        owner.setBlockedAt("now");
        owner.setCreatedByAdmin(true);
        assertTrue(owner.isAccountBlocked());
        assertTrue(owner.isCreatedByAdmin());

        OsmPlace place = new OsmPlace("Lahore, Pakistan", 31.5, 74.3);
        assertEquals("Lahore, Pakistan", place.getDisplayName());
        assertEquals(31.5, place.getLat());
        assertEquals(74.3, place.getLon());
    }

    @Test
    void appMetaAndRoommatePair() {
        AppMeta meta = new AppMeta("key", "value");
        assertEquals("key", meta.getKey());
        assertEquals("value", meta.getValue());

        RoommatePair pair = new RoommatePair("a", "b", "A", "B", 90.0);
        assertEquals("a", pair.getStudent1Id());
        assertEquals("b", pair.getStudent2Id());
        assertNotNull(pair.pairKey());
    }

    @Test
    void paymentRecordAllFields() {
        PaymentRecord payment = new PaymentRecord("u1", 2500, PaymentRecord.Kind.WARDEN_HOSTEL);
        payment.setPaymentId("PAY-1");
        payment.setRoomId("R1");
        payment.setHostelId("H1");
        payment.setOwnerId("o1");
        payment.setAdminShare(500);
        payment.setOwnerShare(2000);
        payment.setCardLast4Digits("4242");
        payment.setTimestamp(java.time.LocalDateTime.now());
        assertEquals("PAY-1", payment.getPaymentId());
        assertEquals("R1", payment.getRoomId());
        assertEquals("H1", payment.getHostelId());
        assertEquals("o1", payment.getOwnerId());
        assertEquals(500, payment.getAdminShare());
        assertEquals(2000, payment.getOwnerShare());
        assertEquals("4242", payment.getCardLast4Digits());
        assertEquals(PaymentRecord.Kind.WARDEN_HOSTEL, payment.getKind());
    }

    @Test
    void appNotificationAndUnblockRequest() {
        AppNotification n = new AppNotification("Title", "Body", AppNotification.Type.PAYMENT, "u1");
        n.setRead(true);
        assertEquals("Title", n.getTitle());
        assertEquals("Body", n.getMessage());
        assertTrue(n.isRead());
        assertNotNull(n.getCreatedAt());

        UnblockRequest req = new UnblockRequest("s1", "Reason");
        req.setStudentName("Ali");
        req.setTargetRole("warden");
        req.setWardenId("w1");
        req.setAdminNote("Note");
        req.setStatus(UnblockRequest.Status.REJECTED);
        assertEquals("s1", req.getStudentId());
        assertEquals("Reason", req.getReason());
        assertEquals("warden", req.getTargetRole());
        assertEquals(UnblockRequest.Status.REJECTED, req.getStatus());
    }

    @Test
    void adminAccountAndHostelReview() {
        AdminAccount admin = new AdminAccount(1L, "a@test.com", "pass", "Admin");
        admin.setHostelSide("Boys");
        admin.setManagedByOwnerId("owner@test.com");
        admin.setBlockReason("Test");
        admin.setBlockedAt("now");
        admin.setAccountBlocked(true);
        assertEquals("Boys", admin.getHostelSide());
        assertTrue(admin.isAccountBlocked());
        assertNotNull(admin.getLegacyAdminId());

        HostelReview review = new HostelReview("s1", "Ali", "B1", "Hostel", 5, "Great");
        review.setId("REV-1");
        review.setCreatedAt(java.time.LocalDateTime.now());
        assertEquals("REV-1", review.getId());
        assertEquals("Ali", review.getStudentName());
        assertEquals(5, review.getRating());
    }
}
