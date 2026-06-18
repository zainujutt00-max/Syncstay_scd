package com.mycompany.pbl.webview.owner;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OwnerViewPartsTest {

    @Test
    void allOwnerViewPartHelpers() {
        Building unassigned = new Building("B1", "Hostel A", "Boys", 2, 2, null);
        unassigned.setLocation("Lahore");
        unassigned.setRentPerMonth(25000);

        assertFalse(OwnerViewParts.buildingCard(unassigned).isBlank());

        HostelRegistrationRequest reg = new HostelRegistrationRequest("o1", "Owner", "o@test.com",
                "Tower", "Girls", 2, 3, "Karachi");
        assertFalse(OwnerViewParts.hostelRegistrationCard(reg).isBlank());

        Building assigned = new Building("B2", "Hostel B", "Girls", 1, 4, "w@test.com");
        assigned.setLocation("Karachi");
        assertFalse(OwnerViewParts.buildingCard(assigned).isBlank());
    }
}
