package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "skill_requests")
public class SkillRequest {
    public enum Status { PENDING, ACCEPTED, DECLINED }
    public enum Mode { TEACH, LEARN }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String senderId;
    private String receiverId;
    private String senderName;
    private String skillName;
    private Mode mode;
    @Enumerated(EnumType.STRING)
    private Status status;

    protected SkillRequest() {
        this.status = Status.PENDING;
    }

    public SkillRequest(String senderId, String receiverId, String senderName, String skillName, Mode mode) {
        this.requestId = senderId + "_skill_" + receiverId + "_" + System.currentTimeMillis();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderName = senderName;
        this.skillName = skillName;
        this.mode = mode;
        this.status = Status.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSkillName() {
        return skillName;
    }

    public Mode getMode() {
        return mode;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}