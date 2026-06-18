package com.mycompany.pbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RequestManagerTest {

    @Test
    void sendAcceptDeclineFlow() {
        String s1 = "rm-s1-" + System.nanoTime();
        String s2 = "rm-s2-" + System.nanoTime();
        RequestManager.sendRequest(s1, s2, "Sender", 90.0);
        assertNotNull(RequestManager.findPendingBetween(s1, s2));
        assertEquals(1, RequestManager.getIncomingRequests(s2).size());
        RoommateRequest req = RequestManager.getIncomingRequests(s2).stream()
                .filter(r -> s1.equals(r.getSenderId()))
                .findFirst()
                .orElseThrow();
        RequestManager.acceptRequest(req);
        assertEquals(RoommateRequest.Status.ACCEPTED, req.getStatus());
    }

    @Test
    void cancelPendingSent() {
        String a = "rm-a-" + System.nanoTime();
        String b = "rm-b-" + System.nanoTime();
        RequestManager.sendRequest(a, b, "A", 70.0);
        assertTrue(RequestManager.cancelPendingSent(a, b));
        assertFalse(RequestManager.cancelPendingSent(a, b));
    }

    @Test
    void getAllAndPendingCount() {
        assertNotNull(RequestManager.getAllRequests());
        assertTrue(RequestManager.getPendingIncomingCount("nobody-" + System.nanoTime()) >= 0);
    }
}
