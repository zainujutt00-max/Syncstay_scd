package com.mycompany.pbl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hostel_join_requests")
public class HostelJoinRequest {
    public enum Status { PENDING, BOOKED, LEFT, REJECTED, CANCELLED }

    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String buildingId;
    private String studentId;
    private String adminId;
    private String hostelType;
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "admin_to_owner")
    private boolean adminToOwner;

    protected HostelJoinRequest() {
        this.status = Status.PENDING;
    }

    public HostelJoinRequest(String buildingId, String studentId, String adminId, String hostelType, boolean adminToOwner) {
        this.requestId = "HJ-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000);
        this.buildingId = buildingId;
        this.studentId = studentId;
        this.adminId = adminId;
        this.hostelType = hostelType;
        this.adminToOwner = adminToOwner;
        this.status = Status.PENDING;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public String getBuildingId() { return buildingId; }
    public String getStudentId() { return studentId; }
    public String getAdminId() { return adminId; }
    public String getHostelType() { return hostelType; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public boolean isAdminToOwner() { return adminToOwner; }
}
