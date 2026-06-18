package com.mycompany.pbl.utility;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;

public final class RoomPreferenceUtils {
    private static final double BUDGET_EPSILON = 0.01;

    private RoomPreferenceUtils() {}

    public static boolean matchesAmenities(Student student, Room room) {
        if (student == null || room == null) {
            return false;
        }
        if (student.isRequiresAC() && !room.isHasAC()) {
            return false;
        }
        if (student.isRequiresAttachedBath() && !room.isHasAttachedBathroom()) {
            return false;
        }
        if (student.isRequiresWifi() && !room.isHasWifi()) {
            return false;
        }
        if (student.isRequiresFurnished() && !room.isHasFurnished()) {
            return false;
        }
        if (student.isRequiresKitchen() && !room.isHasKitchen()) {
            return false;
        }
        if (student.isRequiresLaundry() && !room.isHasLaundry()) {
            return false;
        }
        return true;
    }

    public static double estimateMonthlyCostPerStudent(Room room, Building building, int roomsInBuilding) {
        if (room == null) {
            return Double.MAX_VALUE;
        }
        if (room.getMonthlyPricePerBed() > 0) {
            return room.getMonthlyPricePerBed();
        }
        return RoomPricingUtils.calculateMonthlyPricePerBed(room);
    }

    public static boolean matchesBudget(Student student, Room room, Building building, int roomsInBuilding) {
        if (student == null || room == null) {
            return false;
        }
        double budget = student.getBudget();
        if (budget <= 0) {
            return true;
        }
        double cost = estimateMonthlyCostPerStudent(room, building, roomsInBuilding);
        return cost <= budget + BUDGET_EPSILON;
    }

    public static boolean matchesStudentPreferences(Student student, Room room, Building building, int roomsInBuilding) {
        if (student == null || room == null) {
            return false;
        }
        if (!HostelUtils.isMatchingHostelSide(student, room)) {
            return false;
        }
        return matchesAmenities(student, room) && matchesBudget(student, room, building, roomsInBuilding);
    }

    public static boolean matchesPairPreferences(Student student1, Student student2, Room room,
                                                 Building building, int roomsInBuilding) {
        return matchesStudentPreferences(student1, room, building, roomsInBuilding)
                && matchesStudentPreferences(student2, room, building, roomsInBuilding);
    }
}
