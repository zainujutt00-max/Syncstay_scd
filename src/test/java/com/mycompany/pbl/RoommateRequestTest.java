package com.mycompany.pbl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class RoommateRequestTest {

    @Test
    public void testRequestCreationAndStatus() {
        RoommateRequest r = new RoommateRequest("s1", "s2", "Alice", 0.85);
        assertEquals("s1", r.getSenderId());
        assertEquals("s2", r.getReceiverId());
        assertEquals("Alice", r.getSenderName());
        assertEquals(0.85, r.getCompatibilityScore());
        assertEquals(RoommateRequest.Status.PENDING, r.getStatus());

        r.setStatus(RoommateRequest.Status.ACCEPTED);
        assertEquals(RoommateRequest.Status.ACCEPTED, r.getStatus());
    }
}
