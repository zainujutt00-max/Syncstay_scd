package com.mycompany.pbl.utility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocationUtilsTest {

    @Test
    void hasRequiredLocation() {
        assertFalse(LocationUtils.hasRequiredLocation(null));
        assertFalse(LocationUtils.hasRequiredLocation(""));
        assertFalse(LocationUtils.hasRequiredLocation("Main Campus"));
        assertTrue(LocationUtils.hasRequiredLocation("Lahore"));
    }

    @Test
    void shouldFilterByLocation() {
        assertFalse(LocationUtils.shouldFilterByLocation(null));
        assertFalse(LocationUtils.shouldFilterByLocation("Main Campus"));
        assertTrue(LocationUtils.shouldFilterByLocation("Lahore"));
    }

    @Test
    void locationsMatchLahore() {
        assertTrue(LocationUtils.locationsMatch("Lahore", "Hostel A, Lahore, Pakistan"));
        assertTrue(LocationUtils.locationsMatch("Lahore, Punjab", "FAST NU, Lahore"));
        assertTrue(LocationUtils.locationsMatch("lahore", "University Road Lahore Punjab"));
        assertFalse(LocationUtils.locationsMatch("Karachi", "Hostel A, Lahore, Pakistan"));
    }

    @Test
    void defaultLocationDoesNotMatchHostels() {
        assertFalse(LocationUtils.locationsMatch("Main Campus", "Lahore"));
        assertFalse(LocationUtils.locationsMatch(null, "Lahore"));
        assertFalse(LocationUtils.locationsMatch("", "Lahore"));
    }

    @Test
    void blankBuildingDoesNotMatchWhenFiltering() {
        assertFalse(LocationUtils.locationsMatch("Lahore", null));
        assertFalse(LocationUtils.locationsMatch("Lahore", "  "));
    }

    @Test
    void coordinatesPattern() {
        assertTrue(LocationUtils.looksLikeCoordinates("31.52040, 74.35870"));
        assertFalse(LocationUtils.looksLikeCoordinates("Lahore, Pakistan"));
        double[] coords = LocationUtils.parseCoordinates("31.52040, 74.35870");
        assertNotNull(coords);
        assertEquals(31.52040, coords[0], 0.0001);
        assertEquals(74.35870, coords[1], 0.0001);
    }
}
