package com.mycompany.pbl.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unblock_requests")
public class UnblockRequest {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;

    private String studentId;
    private String studentName;
    private String message;
    private String targetRole;
    private LocalDateTime requestedAt;

    @Enumerated(EnumType.STRING)
    private Status status;

    private String adminNote;
    private String wardenId;

    protected UnblockRequest() {
        this.status = Status.PENDING;
        this.requestedAt = LocalDateTime.now();
    }

    public UnblockRequest(String studentId, String reason) {
        this.requestId = "UB-" + System.currentTimeMillis();
        this.studentId = studentId;
        this.message = reason;
        this.status = Status.PENDING;
        this.requestedAt = LocalDateTime.now();
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getReason() { return message; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
    public String getWardenId() { return wardenId; }
    public void setWardenId(String wardenId) { this.wardenId = wardenId; }
}
