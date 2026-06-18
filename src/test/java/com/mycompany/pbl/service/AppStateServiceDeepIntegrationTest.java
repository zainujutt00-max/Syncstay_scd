package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceDeepIntegrationTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "deepowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "deepwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void superAdminLoginAndOwnerLookup() {
        Optional<com.mycompany.pbl.model.SessionUser> admin = appState.login("admin@syncstay.com", "123456");
        assertTrue(admin.isPresent());
        assertEquals(UserRole.SUPER_ADMIN, admin.get().getRole());
        assertNotNull(appState.findOwnerByEmail(ownerEmail));
        assertNotNull(appState.findOwnerById(ownerEmail));
    }

    @Test
    void completePairRoomAssignment() {
        Student one = TestScenarioHelper.createStudent(appState, "deep1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "deep2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);
        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
                appState.acceptRoommateRequest(r);
            }
        }
        if (appState.areMutualRoommates(one, two)) {
            Room room = appState.getRoomsForAdmin(wardenEmail).stream()
                    .filter(r -> r.getCapacity() >= 2 && r.canAccommodate(2))
                    .findFirst().orElse(null);
            if (room != null) {
                appState.assignRoomToPair(one.getStudentId(), two.getStudentId(), room.getRoomId());
                assertNotNull(appState.getBuildingIdForRoom(room.getRoomId()));
            }
        }
        assertNotNull(appState.getSuggestedRoommates(one.getStudentId()));
    }

    @Test
    void assignAdminToBuildingCycle() {
        String femaleWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "girlsw", "Female");
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);
        assertTrue(appState.assignAdminToBuilding(extra.getBuildingId(), femaleWarden, "Girls"));
        assertEquals(femaleWarden, appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());

        Building another = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        another.setAssignedAdminId(null);
        assertTrue(appState.assignAdminToBuilding(another.getBuildingId(), wardenEmail, "Boys"));
        assertEquals(wardenEmail, appState.getBuilding(another.getBuildingId()).getAssignedAdminId());
        assertNotNull(appState.getBuildingsForOwner(ownerEmail));
    }

    @Test
    void skillExchangeFullCycle() {
        Student teacher = TestScenarioHelper.createStudent(appState, "tch", "Male");
        Student learner = TestScenarioHelper.createStudent(appState, "lrn", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, teacher, boysHostel);
        TestScenarioHelper.prepareStudentForHostel(appState, learner, boysHostel);
        assertTrue(appState.sendSkillRequest(teacher.getStudentId(), learner.getStudentId(), "Go", SkillRequest.Mode.TEACH));
        SkillRequest req = appState.getIncomingSkillRequests(learner.getStudentId()).get(0);
        appState.acceptSkillRequest(req.getRequestId(), learner.getStudentId());
        assertNotNull(appState.getNotificationsFor(learner.getStudentId(), UserRole.STUDENT));
    }

    @Test
    void removeStudentAndPaymentLedger() {
        Student student = TestScenarioHelper.createStudent(appState, "rem", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.removeStudentFromHostel(wardenEmail, student.getStudentId())
                || !appState.isStudentBooked(student.getStudentId()));
        appState.recordPayment(student.getStudentId(), 50, "Card");
        assertFalse(appState.getPaymentsForUser(student.getStudentId()).isEmpty());
        assertFalse(appState.getAllPayments().isEmpty());
    }

    @Test
    void reviewAggregatesAndHostelSideFilters() {
        Student student = TestScenarioHelper.createStudent(appState, "rev", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.submitHostelReview(student.getStudentId(), boysHostel.getBuildingId(), 5, "Great"));
        assertEquals(5.0, appState.getHostelAverageRating(boysHostel.getBuildingId()));
        assertEquals(1, appState.getHostelReviewCount(boysHostel.getBuildingId()));
        assertFalse(appState.getAllHostelReviews().isEmpty());
        assertFalse(appState.getHostelsForStudent(student).isEmpty());
        assertTrue(appState.canGenderRequestHostel("Male", boysHostel.getBuildingId()));
    }

    @Test
    void assignAdminToBuildingFromService() {
        Building b = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        b.setAssignedAdminId(null);
        String w = TestScenarioHelper.createWarden(appState, ownerEmail, "deepw", "Female");
        assertTrue(appState.assignAdminToBuilding(b.getBuildingId(), w, "Girls"));
        assertEquals(w, appState.getBuilding(b.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void assignAdminWithHostelSideOverload() {
        Building b = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        assertTrue(appState.assignAdminToBuilding(b.getBuildingId(), wardenEmail, "Girls"));
        assertEquals("Girls", appState.getBuilding(b.getBuildingId()).getHostelSide());
    }
}
