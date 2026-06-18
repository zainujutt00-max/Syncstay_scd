package com.mycompany.pbl.utility;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;

public final class HostelUtils {
    public static final String UNASSIGNED_TYPE = "Unassigned";

    private HostelUtils() {}

    public static boolean isHostelTypeAssigned(String hostelSide) {
        return hostelSide != null
                && !hostelSide.isBlank()
                && !UNASSIGNED_TYPE.equalsIgnoreCase(hostelSide)
                && !"General".equalsIgnoreCase(hostelSide);
    }

    public static String hostelSideForGender(String gender) {
        if (gender == null) {
            return "General";
        }
        if ("female".equalsIgnoreCase(gender)) {
            return "Girls";
        }
        if ("male".equalsIgnoreCase(gender)) {
            return "Boys";
        }
        return "General";
    }

    public static boolean isMatchingHostelSide(Student student, Room room) {
        if (student == null || room == null) {
            return false;
        }
        String studentSide = hostelSideForGender(student.getGender());
        String roomSide = room.getHostelSide();
        return roomSide == null || "General".equalsIgnoreCase(roomSide) || roomSide.equalsIgnoreCase(studentSide);
    }

    public static double defaultHostelFee(String hostelSide) {
        if (hostelSide == null) {
            return 0.0;
        }
        return switch (hostelSide.toLowerCase()) {
            case "girls" -> 45000.0;
            case "boys" -> 42000.0;
            default -> 40000.0;
        };
    }
}
