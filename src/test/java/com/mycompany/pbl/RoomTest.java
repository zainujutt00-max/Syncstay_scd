package com.mycompany.pbl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class RoomTest {

    @Test
    public void testAddRemoveOccupantAndStatusTransitions() {
        Room r = new Room("101", "BlockA", 1, "01", 2);
        assertTrue(r.isAvailable());
        assertEquals(0, r.getCurrentOccupancy());

        assertTrue(r.addOccupant("s1"));
        assertEquals(1, r.getCurrentOccupancy());
        assertEquals("partially_filled", r.getStatus());

        assertTrue(r.addOccupant("s2"));
        assertEquals(2, r.getCurrentOccupancy());
        assertEquals("full", r.getStatus());
        assertFalse(r.isAvailable());

        // Removing occupant
        assertTrue(r.removeOccupant("s1"));
        assertEquals(1, r.getCurrentOccupancy());
        assertEquals("partially_filled", r.getStatus());

        // Remove last occupant
        assertTrue(r.removeOccupant("s2"));
        assertEquals(0, r.getCurrentOccupancy());
        assertEquals("available", r.getStatus());
    }

    @Test
    public void testIsAvailableForHostelSide() {
        Room r = new Room("F01", "GirlsBlock", 1, "01", 2);
        r.setHostelSide("Girls");

        Student sGirl = new Student();
        sGirl.setGender("female");

        Student sBoy = new Student();
        sBoy.setGender("male");

        assertTrue(r.isAvailableFor(sGirl));
        assertFalse(r.isAvailableFor(sBoy));
    }
}
