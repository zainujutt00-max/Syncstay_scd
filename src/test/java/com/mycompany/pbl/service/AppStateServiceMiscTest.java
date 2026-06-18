package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceMiscTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "miscowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "miscwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void sideBasedQueriesAndPayments() {
        assertNotNull(appState.getStudentsByHostelSide("Boys"));
        assertNotNull(appState.getAdminsByHostelSide("Boys"));
        assertNotNull(appState.getBuildingsByHostelSide("Boys"));
        assertNotNull(appState.getAllHostelReviews());
        assertNotNull(appState.getHostelReviewCounts(List.of(boysHostel.getBuildingId())));
        assertNotNull(appState.getAllPayments());

        Student student = TestScenarioHelper.createStudent(appState, "miscpay", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertNotNull(appState.getPaymentsForUser(student.getStudentId()));
        assertNotNull(appState.resolveWardenForStudent(student.getStudentId()));
        assertEquals(boysHostel.getBuildingId(), appState.getAssignedHostelIdForStudent(student.getStudentId()));
    }

    @Test
    void assignAdminToBuildingBranches() {
        assertTrue(appState.adminHasAssignedHostel(wardenEmail));
        assertFalse(appState.assignAdminToBuilding("INVALID", wardenEmail, "Boys"));
    }

    @Test
    void skillAndRoommateCancelPaths() {
        Student one = TestScenarioHelper.createStudent(appState, "c1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "c2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);
        appState.sendRoommateRequest(one.getStudentId(), two.getStudentId());
        appState.cancelRoommateRequest(one.getStudentId(), two.getStudentId());
        appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Rust", com.mycompany.pbl.SkillRequest.Mode.LEARN);
        var sent = appState.getSentSkillRequests(one.getStudentId());
        if (!sent.isEmpty()) {
            appState.cancelSkillRequest(sent.get(0).getRequestId(), one.getStudentId());
            appState.declineSkillRequest(sent.get(0).getRequestId(), two.getStudentId());
        }
        for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
            appState.declineRoommateRequest(r);
        }
    }

    @Test
    void ownerHostelRegistrationOverloads() {
        assertTrue(appState.submitOwnerHostelRegistration(ownerEmail, "Tower B", "Boys", 2, 2, "Lahore"));
        assertTrue(appState.submitOwnerHostelRegistration(ownerEmail, "Tower C", "Girls", "Karachi", 28000.0, new int[]{1, 2}));
        assertFalse(appState.approveOwnerHostelRequest("missing-id"));
    }
}
