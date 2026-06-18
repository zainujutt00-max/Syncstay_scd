package com.mycompany.pbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomExtendedTest {

    @Test
    void occupancyAndAvailability() {
        Room room = new Room("B-301", "BoysBlock", 1, "301", 2);
        room.setHostelSide("Boys");
        assertTrue(room.isAvailable());
        assertTrue(room.addOccupant("s1"));
        assertTrue(room.isAvailable());
        Student male = new Student("s1", "p");
        male.setGender("male");
        assertTrue(room.isAvailableFor(male));
        assertTrue(room.addOccupant("s2"));
        assertFalse(room.isAvailable());
        assertTrue(room.removeOccupant("s1"));
        assertEquals(1, room.getCurrentOccupancy());
    }

    @Test
    void maintenanceBlocksAvailability() {
        Room room = new Room("B-102", "A", 1, "102", 2);
        room.setStatus("maintenance");
        assertFalse(room.isAvailable());
    }
}
