package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roommate_requests")
public class RoommateRequest {
    public enum Status { PENDING, ACCEPTED, DECLINED }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String senderId;
    private String receiverId;
    private String senderName;
    private double compatibilityScore;
    @Enumerated(EnumType.STRING)
    private Status status;

    protected RoommateRequest() {
        this.status = Status.PENDING;
    }

    public RoommateRequest(String senderId, String receiverId, String senderName, double compatibilityScore) {
        this.requestId = senderId + "_to_" + receiverId + "_" + System.currentTimeMillis();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderName = senderName;
        this.compatibilityScore = compatibilityScore;
        this.status = Status.PENDING;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getSenderId() { return senderId; }
    public String getReceiverId() { return receiverId; }
    public String getSenderName() { return senderName; }
    public double getCompatibilityScore() { return compatibilityScore; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
