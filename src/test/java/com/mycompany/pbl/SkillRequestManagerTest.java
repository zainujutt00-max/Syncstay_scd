package com.mycompany.pbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillRequestManagerTest {

    @Test
    void sendAcceptDeclineAndCancel() {
        String sender = "testuser";
        String receiver = "test2";
        SkillRequestManager.sendRequest(sender, receiver, "Sender", "Java", SkillRequest.Mode.TEACH);
        assertFalse(SkillRequestManager.getIncomingRequests(receiver).isEmpty());
        SkillRequest req = SkillRequestManager.getIncomingRequests(receiver).stream()
                .filter(r -> sender.equals(r.getSenderId()))
                .findFirst()
                .orElseThrow();
        SkillRequestManager.acceptRequest(req);
        assertEquals(SkillRequest.Status.ACCEPTED, req.getStatus());

        String skill = "Skill-" + System.nanoTime();
        SkillRequestManager.sendRequest(sender, receiver, "S2", skill, SkillRequest.Mode.LEARN);
        SkillRequest pending = SkillRequestManager.getIncomingRequests(receiver).stream()
                .filter(x -> skill.equalsIgnoreCase(x.getSkillName()))
                .findFirst()
                .orElseThrow();
        SkillRequestManager.declineRequest(pending);
        assertEquals(SkillRequest.Status.DECLINED, pending.getStatus());

        String skill2 = "Cancel-" + System.nanoTime();
        SkillRequestManager.sendRequest(sender, receiver, "S3", skill2, SkillRequest.Mode.TEACH);
        SkillRequest toCancel = SkillRequestManager.getSentRequests(sender).stream()
                .filter(r -> skill2.equalsIgnoreCase(r.getSkillName()))
                .findFirst()
                .orElseThrow();
        assertTrue(SkillRequestManager.cancelPendingRequest(toCancel));
        assertTrue(SkillRequestManager.getPendingIncomingCount(receiver) >= 0);
    }
}
