package com.mycompany.pbl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "buildings")
public class Building {
    @Id
    @Column(name = "building_id", length = 64)
    private String buildingId;
    private String buildingName;
    private String hostelSide;
    private int totalFloors;
    private int roomsPerFloor;
    private String assignedAdminId;
    private String ownerId;
    private String location;
    private String approvalStatus = "approved";
    private String assignedType;
    private double rentPerMonth = 25000.0;
    private String hostelImageUrl;
    private String paperImageUrl;
    private String rejectionReason;
    private String createdAt;

    public Building() {
        this.hostelSide = "General";
    }

    public Building(String buildingId, String buildingName, String hostelSide, int totalFloors, int roomsPerFloor, String assignedAdminId) {
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        setHostelSide(hostelSide);
        setTotalFloors(totalFloors);
        setRoomsPerFloor(roomsPerFloor);
        this.assignedAdminId = assignedAdminId;
    }

    public String getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(String buildingId) {
        this.buildingId = buildingId;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getHostelSide() {
        return hostelSide;
    }

    public void setHostelSide(String hostelSide) {
        this.hostelSide = hostelSide == null || hostelSide.isBlank() ? "General" : hostelSide;
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public void setTotalFloors(int totalFloors) {
        this.totalFloors = Math.max(totalFloors, 0);
    }

    public int getRoomsPerFloor() {
        return roomsPerFloor;
    }

    public void setRoomsPerFloor(int roomsPerFloor) {
        this.roomsPerFloor = Math.max(roomsPerFloor, 0);
    }

    public String getAssignedAdminId() {
        return assignedAdminId;
    }

    public void setAssignedAdminId(String assignedAdminId) {
        this.assignedAdminId = assignedAdminId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getAssignedType() { return assignedType; }
    public void setAssignedType(String assignedType) { this.assignedType = assignedType; }
    public double getRentPerMonth() { return rentPerMonth; }
    public void setRentPerMonth(double rentPerMonth) { this.rentPerMonth = rentPerMonth; }
    public String getHostelImageUrl() { return hostelImageUrl; }
    public void setHostelImageUrl(String hostelImageUrl) { this.hostelImageUrl = hostelImageUrl; }
    public String getPaperImageUrl() { return paperImageUrl; }
    public void setPaperImageUrl(String paperImageUrl) { this.paperImageUrl = paperImageUrl; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isBooked() {
        return assignedAdminId != null && !assignedAdminId.isBlank();
    }

    public boolean isAvailableForWarden() {
        return "approved".equalsIgnoreCase(approvalStatus) && !isBooked();
    }

    public int getExpectedRoomCount() {
        return totalFloors * roomsPerFloor;
    }

    @Override
    public String toString() {
        return "Building{" +
                "buildingId='" + buildingId + '\'' +
                ", buildingName='" + buildingName + '\'' +
                ", hostelSide='" + hostelSide + '\'' +
                ", totalFloors=" + totalFloors +
                ", roomsPerFloor=" + roomsPerFloor +
                ", assignedAdminId='" + assignedAdminId + '\'' +
                ", ownerId='" + ownerId + '\'' +
                '}';
    }
}