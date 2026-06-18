package com.mycompany.pbl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hostel_registration_requests")
public class HostelRegistrationRequest {
    @Id
    @Column(name = "request_id", length = 128)
    private String requestId;
    private String ownerId;
    private String ownerName;
    private String ownerEmail;
    private String buildingName;
    private String hostelSide;
    private int floors;
    private int roomsPerFloor;
    private String location;
    @Column(nullable = true, columnDefinition = "DOUBLE DEFAULT 25000")
    private double rentPerMonth = 25000.0;
    private String floorRoomLayout;
    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    public HostelRegistrationRequest() {
        this.status = RequestStatus.PENDING;
    }

    public HostelRegistrationRequest(String ownerId, String ownerName, String ownerEmail,
                                     String buildingName, String hostelSide, int floors, int roomsPerFloor,
                                     String location) {
        this.requestId = "OR-" + System.currentTimeMillis();
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.ownerEmail = ownerEmail;
        this.buildingName = buildingName;
        this.hostelSide = hostelSide;
        this.floors = floors;
        this.roomsPerFloor = roomsPerFloor;
        this.location = location;
        this.status = RequestStatus.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public String getHostelSide() {
        return hostelSide;
    }

    public int getFloors() {
        return floors;
    }

    public int getRoomsPerFloor() {
        return roomsPerFloor;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getRentPerMonth() {
        return rentPerMonth;
    }

    public void setRentPerMonth(double rentPerMonth) {
        this.rentPerMonth = rentPerMonth;
    }

    public String getFloorRoomLayout() {
        return floorRoomLayout;
    }

    public void setFloorRoomLayout(String floorRoomLayout) {
        this.floorRoomLayout = floorRoomLayout;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }
}
