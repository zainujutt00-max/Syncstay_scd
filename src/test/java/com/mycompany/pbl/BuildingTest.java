package com.mycompany.pbl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class BuildingTest {

    @Test
    public void testExpectedRoomCountAndAssignedAdmin() {
        Building b = new Building("B1", "North Block", "Girls", 3, 10, "admin1");
        assertEquals(30, b.getExpectedRoomCount());
        assertEquals("admin1", b.getAssignedAdminId());

        b.setAssignedAdminId("admin2");
        assertEquals("admin2", b.getAssignedAdminId());
    }
}
