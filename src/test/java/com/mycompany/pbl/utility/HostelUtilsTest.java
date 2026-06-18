package com.mycompany.pbl.utility;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HostelUtilsTest {

    @Test
    void hostelSideForGender() {
        assertEquals("Boys", HostelUtils.hostelSideForGender("Male"));
        assertEquals("Girls", HostelUtils.hostelSideForGender("female"));
        assertEquals("General", HostelUtils.hostelSideForGender(null));
        assertEquals("General", HostelUtils.hostelSideForGender("Other"));
    }

    @Test
    void isHostelTypeAssigned() {
        assertFalse(HostelUtils.isHostelTypeAssigned(HostelUtils.UNASSIGNED_TYPE));
        assertFalse(HostelUtils.isHostelTypeAssigned("General"));
        assertTrue(HostelUtils.isHostelTypeAssigned("Boys"));
    }

    @Test
    void isMatchingHostelSide() {
        Student male = new Student("m", "p");
        male.setGender("Male");
        Room boysRoom = new Room("R1", "B1", 1, "101", 2);
        boysRoom.setHostelSide("Boys");
        Room girlsRoom = new Room("R2", "G1", 1, "102", 2);
        girlsRoom.setHostelSide("Girls");
        assertTrue(HostelUtils.isMatchingHostelSide(male, boysRoom));
        assertFalse(HostelUtils.isMatchingHostelSide(male, girlsRoom));
        assertFalse(HostelUtils.isMatchingHostelSide(null, boysRoom));
        assertFalse(HostelUtils.isMatchingHostelSide(male, null));
    }

    @Test
    void defaultHostelFee() {
        assertEquals(42000.0, HostelUtils.defaultHostelFee("Boys"));
        assertEquals(45000.0, HostelUtils.defaultHostelFee("Girls"));
        assertEquals(0.0, HostelUtils.defaultHostelFee(null));
        assertEquals(40000.0, HostelUtils.defaultHostelFee("Mixed"));
    }
}
