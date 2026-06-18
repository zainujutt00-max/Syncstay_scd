package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.utility.HostelUtils;
import com.mycompany.pbl.utility.LocationUtils;
import org.springframework.stereotype.Service;

@Service
public class HostelJoinService {

    public boolean canGenderRequestHostel(String gender, Building building) {
        if (building == null || !HostelUtils.isHostelTypeAssigned(building.getHostelSide())) {
            return false;
        }
        return HostelUtils.hostelSideForGender(gender).equalsIgnoreCase(building.getHostelSide());
    }

    public boolean canStudentRequestHostel(Student student, Building building, boolean alreadyBookedOrPending) {
        if (alreadyBookedOrPending || student == null || building == null) {
            return false;
        }
        if (building.getAssignedAdminId() == null || building.getAssignedAdminId().isBlank()) {
            return false;
        }
        if (!HostelUtils.isHostelTypeAssigned(building.getHostelSide())) {
            return false;
        }
        if (!LocationUtils.hasRequiredLocation(student.getPreferredLocation())) {
            return false;
        }
        String studentSide = HostelUtils.hostelSideForGender(student.getGender());
        if (!studentSide.equalsIgnoreCase(building.getHostelSide())) {
            return false;
        }
        return LocationUtils.locationsMatch(student.getPreferredLocation(), building.getLocation());
    }

    public boolean isStudentBooked(String studentId, Iterable<HostelJoinRequest> joins, boolean inMemoryBooked) {
        if (inMemoryBooked) {
            return true;
        }
        for (HostelJoinRequest j : joins) {
            if (studentId.equals(j.getStudentId()) && j.getStatus() == HostelJoinRequest.Status.BOOKED) {
                return true;
            }
        }
        return false;
    }
}
