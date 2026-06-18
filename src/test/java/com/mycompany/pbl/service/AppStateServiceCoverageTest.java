package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.model.OwnerAccount;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceCoverageTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "covowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "covwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void removeStudentFromHostel() {
        Student student = TestScenarioHelper.createStudent(appState, "removedstu", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.removeStudentFromHostel(wardenEmail, student.getStudentId()));
        assertFalse(appState.isStudentBooked(student.getStudentId()));
    }

    @Test
    void blockStudentByWardenBlocksAccount() {
        Student student = TestScenarioHelper.createStudent(appState, "blockedbywarden", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.blockStudentByWarden(wardenEmail, student.getStudentId()));
        assertTrue(appState.getStudent(student.getStudentId()).isAccountBlocked());
    }

    @Test
    void assignAdminToBuildingForWarden() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);
        String warden = TestScenarioHelper.createWarden(appState, ownerEmail, "newward", "Female");
        assertTrue(appState.assignAdminToBuilding(extra.getBuildingId(), warden, "Girls"));
        assertEquals(warden, appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void wardenSelfSignupCanLoginImmediately() {
        String email = "self" + System.nanoTime() + "@warden.com";
        assertTrue(appState.signupAdmin(email, "123456", "Self Warden", "Male"));
        assertTrue(appState.findAdminByEmail(email).isApproved());
        Optional<SessionUser> login = appState.login(email, "123456");
        assertTrue(login.isPresent());
        assertNotEquals("__PENDING__", login.get().getUserId());
    }

    @Test
    void hostelReviewWhileAssignedAndAfterLeave() {
        Student student = TestScenarioHelper.createStudent(appState, "reviewer", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        String hostelId = boysHostel.getBuildingId();

        assertTrue(appState.canStudentReviewHostel(student.getStudentId(), hostelId));
        assertTrue(appState.submitHostelReview(student.getStudentId(), hostelId, 5, "Great hostel"));
        assertFalse(appState.canStudentReviewHostel(student.getStudentId(), hostelId));
        assertTrue(appState.hasStudentReviewedHostel(student.getStudentId(), hostelId));

        List<HostelReview> reviews = appState.getHostelReviews(hostelId);
        assertFalse(reviews.isEmpty());
        Map<String, Double> avgs = appState.getHostelAverageRatings(List.of(hostelId));
        assertTrue(avgs.getOrDefault(hostelId, 0.0) >= 5.0);

        Student other = TestScenarioHelper.createStudent(appState, "reviewer2", "Male");
        TestScenarioHelper.bookStudent(appState, other, boysHostel);
        appState.leaveRoom(other.getStudentId());
        String pendingHostel = appState.getPendingReviewHostelId(other.getStudentId());
        if (pendingHostel != null) {
            assertTrue(appState.canStudentReviewHostel(other.getStudentId(), pendingHostel));
            assertTrue(appState.submitHostelReview(other.getStudentId(), pendingHostel, 3, "OK"));
        }
    }

    @Test
    void superAdminOwnerAndWardenManagement() {
        String pendingAdmin = "pending" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(pendingAdmin, "123456", "Pending Admin", "Male"));
        AdminAccount admin = appState.findAdminByEmail(pendingAdmin);
        assertNotNull(admin);
        assertTrue(admin.isApproved());

        assertTrue(appState.approveAdminRegistration(String.valueOf(admin.getAdminId())));
        assertTrue(appState.findAdminByEmail(pendingAdmin).isApproved());

        String rejectAdmin = "reject" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(rejectAdmin, "123456", "Reject Admin", "Female"));
        AdminAccount toReject = appState.findAdminByEmail(rejectAdmin);
        assertFalse(appState.rejectAdminRegistration(String.valueOf(toReject.getAdminId())));
        assertNotNull(appState.findAdminByEmail(rejectAdmin));
    }

    @Test
    void ownerHostelRegistrationFlow() {
        assertTrue(appState.submitOwnerHostelRegistration(ownerEmail, "New Block", "Girls", "Lahore", 30000.0, new int[]{1, 3}));
        var pending = appState.getPendingOwnerHostelRequests();
        assertFalse(pending.isEmpty());
        String reqId = pending.get(pending.size() - 1).getRequestId();
        assertTrue(appState.approveOwnerHostelRequest(reqId));
        assertTrue(appState.rejectOwnerHostelRequest("nonexistent") == false);
    }

    @Test
    void lookupHelpersAndNotifications() {
        OwnerAccount owner = appState.getOwnerAccount(ownerEmail);
        assertNotNull(owner);
        AdminAccount warden = appState.getWardenAccount(wardenEmail);
        assertNotNull(warden);
        assertNotNull(appState.getNotificationsFor(ownerEmail, UserRole.OWNER));
        assertNotNull(appState.getNotificationsFor(wardenEmail, UserRole.WARDEN));
        assertNotNull(appState.getAdminsForOwner(ownerEmail));
        assertNotNull(appState.getWardensForOwner(ownerEmail));
        assertNotNull(appState.normalizeLocation("Lahore"));
        assertEquals("Lahore", appState.normalizeLocation("  Lahore  "));
    }

    @Test
    void ownerCreateWardenByOwner() {
        assertNotNull(appState.getBuildingsForOwner(ownerEmail));
        assertNotNull(appState.getPendingUnblockRequests());

        String owned = "covowned" + System.nanoTime() + "@warden.com";
        assertTrue(appState.createWardenByOwner(ownerEmail, owned, "123456", "Cov Owned"));
        assertFalse(appState.createWardenByOwner(ownerEmail, owned, "123456", "Dup"));
    }

    @Test
    void inboxAndMetaQueries() {
        Student student = TestScenarioHelper.createStudent(appState, "inbox", "Male");
        assertNotNull(appState.getInboxForStudent(student.getStudentId(), "incoming", "all"));
        assertNotNull(appState.getAllOwners());
        assertNotNull(appState.getHostelReviews(boysHostel.getBuildingId()));
    }
}
