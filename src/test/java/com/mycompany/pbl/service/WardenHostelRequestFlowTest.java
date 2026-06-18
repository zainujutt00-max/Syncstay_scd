package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WardenHostelRequestFlowTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building hostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "whowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "whwarden");
        hostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
    }

    @Test
    void wardenCanRequestUnassignedHostelAndOwnerApproves() {
        assertNull(hostel.getAssignedAdminId());
        assertFalse(appState.getHostelsAvailableForWardenRequest(wardenEmail).isEmpty());

        assertTrue(appState.sendWardenHostelRequest(wardenEmail, hostel.getBuildingId()));
        List<HostelJoinRequest> ownerPending = appState.getPendingWardenHostelRequestsForOwner(ownerEmail);
        assertEquals(1, ownerPending.size());

        HostelJoinRequest req = ownerPending.get(0);
        assertTrue(appState.ownerCanHandleWardenHostelRequest(ownerEmail, req.getRequestId()));
        assertTrue(appState.approveWardenHostelRequest(req.getRequestId()));

        Building updated = appState.getBuilding(hostel.getBuildingId());
        assertNotNull(updated.getAssignedAdminId());
        assertFalse(appState.getBuildingsForAdmin(wardenEmail).isEmpty());
    }

    @Test
    void ownerCanRejectWardenRequest() {
        assertTrue(appState.sendWardenHostelRequest(wardenEmail, hostel.getBuildingId()));
        HostelJoinRequest req = appState.getPendingWardenHostelRequestsForOwner(ownerEmail).get(0);

        assertTrue(appState.rejectWardenHostelRequest(req.getRequestId()));
        assertTrue(appState.getPendingWardenHostelRequestsForOwner(ownerEmail).isEmpty());
        assertNull(appState.getBuilding(hostel.getBuildingId()).getAssignedAdminId());
    }
}
