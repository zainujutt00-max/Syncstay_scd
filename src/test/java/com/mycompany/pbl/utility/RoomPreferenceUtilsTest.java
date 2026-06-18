package com.mycompany.pbl.utility;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomPreferenceUtilsTest {

    @Test
    void matchesAmenitiesRequiresAllCheckedFeatures() {
        Student student = new Student("s1", "pass");
        student.setRequiresAC(true);
        student.setRequiresWifi(true);
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        room.setHasWifi(false);
        assertFalse(RoomPreferenceUtils.matchesAmenities(student, room));
        room.setHasWifi(true);
        assertTrue(RoomPreferenceUtils.matchesAmenities(student, room));
    }

    @Test
    void matchesBudgetUsesAmenityBasedPrice() {
        Student student = new Student("s1", "pass");
        student.setBudget(8500);
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        RoomPricingUtils.applyPriceFromAmenities(room);
        Building building = new Building("H1", "Hostel", "Boys", 3, 10, "admin");
        assertTrue(RoomPreferenceUtils.matchesBudget(student, room, building, 10));
        student.setBudget(8000);
        assertFalse(RoomPreferenceUtils.matchesBudget(student, room, building, 10));
    }

    @Test
    void matchesStudentPreferencesCombinesSideAmenitiesAndBudget() {
        Student student = new Student("s1", "pass");
        student.setGender("Male");
        student.setBudget(15000);
        student.setRequiresAC(true);
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHostelSide("Boys");
        room.setHasAC(true);
        RoomPricingUtils.applyPriceFromAmenities(room);
        Building building = new Building("H1", "Hostel", "Boys", 3, 10, "admin");
        assertTrue(RoomPreferenceUtils.matchesStudentPreferences(student, room, building, 2));
        room.setHasAC(false);
        RoomPricingUtils.applyPriceFromAmenities(room);
        assertFalse(RoomPreferenceUtils.matchesStudentPreferences(student, room, building, 2));
    }

    @Test
    void matchesAllAmenityRequirements() {
        Student student = new Student("s1", "pass");
        student.setRequiresAttachedBath(true);
        student.setRequiresFurnished(true);
        student.setRequiresKitchen(true);
        student.setRequiresLaundry(true);
        Room room = new Room("R1", "B1", 1, "101", 2);
        assertFalse(RoomPreferenceUtils.matchesAmenities(student, room));
        room.setHasAttachedBathroom(true);
        room.setHasFurnished(true);
        room.setHasKitchen(true);
        room.setHasLaundry(true);
        assertTrue(RoomPreferenceUtils.matchesAmenities(student, room));
        assertFalse(RoomPreferenceUtils.matchesAmenities(null, room));
        assertFalse(RoomPreferenceUtils.matchesStudentPreferences(null, room, null, 1));
    }

    @Test
    void estimateCostUsesMonthlyPriceWhenSet() {
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setMonthlyPricePerBed(7500);
        Building building = new Building("H1", "Hostel", "Boys", 3, 10, "admin");
        assertEquals(7500, RoomPreferenceUtils.estimateMonthlyCostPerStudent(room, building, 10));
        assertFalse(RoomPreferenceUtils.matchesBudget(null, room, building, 10));
    }

    @Test
    void pairMustMatchBothStudents() {
        Student s1 = new Student("s1", "pass");
        s1.setGender("Male");
        s1.setBudget(9000);
        Student s2 = new Student("s2", "pass");
        s2.setGender("Male");
        s2.setBudget(5000);
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHostelSide("Boys");
        RoomPricingUtils.applyPriceFromAmenities(room);
        Building building = new Building("H1", "Hostel", "Boys", 3, 10, "admin");
        // base 6000 — s2 over budget
        assertFalse(RoomPreferenceUtils.matchesPairPreferences(s1, s2, room, building, 2));
        s2.setBudget(7000);
        assertTrue(RoomPreferenceUtils.matchesPairPreferences(s1, s2, room, building, 2));
    }
}
