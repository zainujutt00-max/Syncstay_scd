package com.mycompany.pbl;

import java.util.Arrays;
import java.util.stream.Collectors;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @Column(name = "room_id", length = 64)
    private String roomId;
    private String buildingId;
    private String blockName;
    private int floorNumber;
    private String roomNumber;
    private int capacity;
    private String roomType;
    private boolean hasAttachedBathroom;
    private boolean hasAC;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean hasWifi;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean hasFurnished;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean hasKitchen;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean hasLaundry;
    private String hostelSide;
    private double monthlyPricePerBed;
    
    private int currentOccupancy;

    @Column(name = "occupants_csv", length = 512)
    private String occupantsCsv = "";

    @Transient
    private String[] occupantIds;
    
    private String status;
    
    public Room() {
        this.currentOccupancy = 0;
        this.status = "available";
        this.hostelSide = "General";
        this.occupantIds = new String[2];
    }

    @PostLoad
    private void loadOccupantsFromCsv() {
        syncArrayFromCsv();
    }

    @PrePersist
    @PreUpdate
    private void saveOccupantsToCsv() {
        syncCsvFromArray();
    }

    private void syncCsvFromArray() {
        if (occupantIds == null) {
            occupantsCsv = "";
            return;
        }
        occupantsCsv = Arrays.stream(occupantIds)
                .map(id -> id == null ? "" : id)
                .collect(Collectors.joining(","));
    }

    private void syncArrayFromCsv() {
        if (capacity <= 0) {
            capacity = 2;
        }
        occupantIds = new String[capacity];
        currentOccupancy = 0;
        if (occupantsCsv == null || occupantsCsv.isBlank()) {
            return;
        }
        String[] parts = occupantsCsv.split(",", -1);
        for (int i = 0; i < Math.min(capacity, parts.length); i++) {
            String v = parts[i];
            if (v != null && !v.isBlank()) {
                occupantIds[i] = v.trim();
                currentOccupancy++;
            }
        }
        updateStatus();
    }
    
    public Room(String roomId, String blockName, int floorNumber, String roomNumber, int capacity) {
        this.roomId = roomId;
        this.buildingId = blockName;
        this.blockName = blockName;
        this.floorNumber = floorNumber;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.occupantIds = new String[capacity];
        this.currentOccupancy = 0;
        this.status = "available";
        this.hostelSide = inferHostelSide(roomId, blockName);
    }
    
    public boolean isAvailable() {
        return currentOccupancy < capacity && !"maintenance".equals(status);
    }

    public boolean isAvailableFor(Student student) {
        if (student == null) {
            return isAvailable();
        }
        if (!isAvailable()) {
            return false;
        }
        String studentSide = student.getHostelSide();
        return "General".equalsIgnoreCase(hostelSide) || hostelSide == null || hostelSide.equalsIgnoreCase(studentSide);
    }
    
    public boolean canAccommodate(int numStudents) {
        return (currentOccupancy + numStudents) <= capacity && !"maintenance".equals(status);
    }
    
    public boolean addOccupant(String studentId) {
        if (!isAvailable()) {
            return false;
        }
        
        for (int i = 0; i < capacity; i++) {
            if (occupantIds[i] == null) {
                occupantIds[i] = studentId;
                currentOccupancy++;
                updateStatus();
                return true;
            }
        }
        return false;
    }
    
    public boolean removeOccupant(String studentId) {
        for (int i = 0; i < capacity; i++) {
            if (occupantIds[i] != null && occupantIds[i].equals(studentId)) {
                occupantIds[i] = null;
                currentOccupancy--;
                updateStatus();
                return true;
            }
        }
        return false;
    }
    
    private void updateStatus() {
        if (currentOccupancy == 0) {
            status = "available";
        } else if (currentOccupancy < capacity) {
            status = "partially_filled";
        } else {
            status = "full";
        }
    }

    public String getRoomId() {
        return roomId;
    }
    
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getBuildingId() {
        return buildingId == null || buildingId.isBlank() ? blockName : buildingId;
    }

    public void setBuildingId(String buildingId) {
        this.buildingId = buildingId == null || buildingId.isBlank() ? null : buildingId;
    }
    
    public String getBlockName() {
        return blockName;
    }
    
    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }
    
    public int getFloorNumber() {
        return floorNumber;
    }
    
    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }
    
    public String getRoomNumber() {
        return roomNumber;
    }
    
    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public void setCapacity(int capacity) {
        this.capacity = capacity;
        this.occupantIds = new String[capacity];
        this.currentOccupancy = 0;
        this.status = "available";
    }
    
    public String getRoomType() {
        return roomType;
    }
    
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }
    
    public boolean isHasAttachedBathroom() {
        return hasAttachedBathroom;
    }
    
    public void setHasAttachedBathroom(boolean hasAttachedBathroom) {
        this.hasAttachedBathroom = hasAttachedBathroom;
    }
    
    public boolean isHasAC() {
        return hasAC;
    }
    
    public void setHasAC(boolean hasAC) {
        this.hasAC = hasAC;
    }

    public boolean isHasWifi() {
        return hasWifi;
    }

    public void setHasWifi(boolean hasWifi) {
        this.hasWifi = hasWifi;
    }

    public boolean isHasFurnished() {
        return hasFurnished;
    }

    public void setHasFurnished(boolean hasFurnished) {
        this.hasFurnished = hasFurnished;
    }

    public boolean isHasKitchen() {
        return hasKitchen;
    }

    public void setHasKitchen(boolean hasKitchen) {
        this.hasKitchen = hasKitchen;
    }

    public boolean isHasLaundry() {
        return hasLaundry;
    }

    public void setHasLaundry(boolean hasLaundry) {
        this.hasLaundry = hasLaundry;
    }

    public String getHostelSide() {
        return hostelSide;
    }

    public void setHostelSide(String hostelSide) {
        this.hostelSide = hostelSide == null || hostelSide.isBlank() ? "General" : hostelSide;
    }

    public double getMonthlyPricePerBed() {
        return monthlyPricePerBed;
    }

    public void setMonthlyPricePerBed(double monthlyPricePerBed) {
        this.monthlyPricePerBed = Math.max(0.0, monthlyPricePerBed);
    }

    public double resolvedMonthlyPricePerBed() {
        return monthlyPricePerBed > 0 ? monthlyPricePerBed : 0.0;
    }
    
    public int getCurrentOccupancy() {
        return currentOccupancy;
    }
    
    public String[] getOccupantIds() {
        return occupantIds;
    }

    public java.util.List<String> getOccupants() {
        java.util.List<String> occupants = new java.util.ArrayList<>();
        if (occupantIds != null) {
            for (String occupantId : occupantIds) {
                if (occupantId != null) {
                    occupants.add(occupantId);
                }
            }
        }
        return occupants;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }

    private static String inferHostelSide(String roomId, String blockName) {
        String source = (blockName == null ? "" : blockName) + " " + (roomId == null ? "" : roomId);
        String normalized = source.toLowerCase();
        if (normalized.contains("girl") || normalized.contains("female")) {
            return "Girls";
        }
        if (normalized.contains("boy") || normalized.contains("male")) {
            return "Boys";
        }
        if (roomId != null && roomId.matches(".*(?:1|2)\\d{2}$")) {
            return "Girls";
        }
        if (roomId != null && roomId.matches(".*(?:3|4)\\d{2}$")) {
            return "Boys";
        }
        return "General";
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "roomId='" + roomId + '\'' +
                ", buildingId='" + getBuildingId() + '\'' +
                ", blockName='" + blockName + '\'' +
                ", floor=" + floorNumber +
                ", roomNumber='" + roomNumber + '\'' +
                ", capacity=" + capacity +
                ", currentOccupancy=" + currentOccupancy +
                ", status='" + status + '\'' +
                '}';
    }
}