package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "room_preference_requests")
public class RoomPreferenceRequest {
    public enum Status { PENDING, APPROVED, DECLINED, CANCELLED }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String studentId;
    private String studentName;
    private String roomId;
    private String buildingId;
    private String requestedAt;
    @Enumerated(EnumType.STRING)
    private Status status;

    protected RoomPreferenceRequest() {
        this.status = Status.PENDING;
    }

    public RoomPreferenceRequest(String studentId, String studentName, String roomId, String buildingId) {
        this.requestId = studentId + "_room_" + roomId + "_" + System.currentTimeMillis();
        this.studentId = studentId;
        this.studentName = studentName;
        this.roomId = roomId;
        this.buildingId = buildingId;
        this.requestedAt = java.time.LocalDateTime.now().toString();
        this.status = Status.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getBuildingId() {
        return buildingId;
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
