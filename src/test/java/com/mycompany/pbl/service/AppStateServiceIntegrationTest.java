package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateMatchingEngine;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.AppNotification;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UnblockRequest;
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
class AppStateServiceIntegrationTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seedScenario() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "intowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "intwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void loginOwnerAdminAndStudent() {
        Optional<SessionUser> owner = appState.login(ownerEmail, "123456");
        assertTrue(owner.isPresent());
        assertEquals(UserRole.OWNER, owner.get().getRole());

        Optional<SessionUser> warden = appState.login(wardenEmail, "123456");
        assertTrue(warden.isPresent());
        assertEquals(UserRole.WARDEN, warden.get().getRole());

        String studentEmail = "login" + System.nanoTime() + "@student.com";
        assertTrue(appState.signupStudent(studentEmail, "password", "Ali", "Male"));
        Optional<SessionUser> student = appState.login(studentEmail, "password");
        assertTrue(student.isPresent());
        assertEquals(UserRole.STUDENT, student.get().getRole());
    }

    @Test
    void loginFailsForWrongPassword() {
        Student s = TestScenarioHelper.createStudent(appState, "wrongpw", "Male");
        assertTrue(appState.login(s.getEmail(), "wrong").isEmpty());
    }

    @Test
    void signupStudentAndAdmin() {
        String email = "unit" + System.nanoTime() + "@student.com";
        assertTrue(appState.signupStudent(email, "secret1", "Unit Test", "Male"));
        assertFalse(appState.signupStudent(email, "secret1", "Dup", "Male"));
        assertNotNull(appState.findStudentByEmail(email));

        String adminEmail = "unit" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(adminEmail, "secret1", "Unit Admin"));
        assertFalse(appState.signupAdmin(adminEmail, "secret1", "Dup"));
        assertNotNull(appState.findAdminByEmail(adminEmail));
    }

    @Test
    void adminIdHelpers() {
        assertEquals("example", AppStateService.adminIdFromEmail("example@admin.com"));
        assertEquals("newadmin", appState.adminIdFromEmailInstance("new.admin@admin.com"));
    }

    @Test
    void buildingAndRoomQueries() {
        assertFalse(appState.getBuildings().isEmpty());
        assertFalse(appState.getRooms().isEmpty());
        Building first = appState.getBuildings().get(0);
        assertNotNull(appState.getBuilding(first.getBuildingId()));
        Room room = appState.getRooms().get(0);
        assertNotNull(appState.getRoom(room.getRoomId()));
    }

    @Test
    void studentHostelJoinApproveAssignAndPay() {
        Student student = TestScenarioHelper.createStudent(appState, "join", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.isStudentBooked(student.getStudentId()));
        assertNotEquals(BookingStatus.NONE, appState.getBookingStatus(student.getStudentId()));
    }

    @Test
    void roommateRequestFlow() {
        Student one = TestScenarioHelper.createStudent(appState, "rmA", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "rmB", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        List<RoommateMatchingEngine.StudentMatch> suggestions = appState.getSuggestedRoommates(one.getStudentId());
        assertNotNull(suggestions);

        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            List<RoommateRequest> incoming = appState.getIncomingRoommateRequests(two.getStudentId());
            assertFalse(incoming.isEmpty());
            RoommateRequest req = incoming.get(0);
            appState.acceptRoommateRequest(req);
            appState.cancelRoommateRequest(one.getStudentId(), two.getStudentId());
        }
    }

    @Test
    void skillRequestAndNotifications() {
        Student one = TestScenarioHelper.createStudent(appState, "skA", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "skB", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, one, boysHostel);
        TestScenarioHelper.prepareStudentForHostel(appState, two, boysHostel);

        if (appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Java", SkillRequest.Mode.TEACH)) {
            List<SkillRequest> incoming = appState.getIncomingSkillRequests(two.getStudentId());
            if (!incoming.isEmpty()) {
                SkillRequest req = incoming.get(0);
                appState.acceptSkillRequest(req.getRequestId(), two.getStudentId());
            }
        }

        List<AppNotification> notes = appState.getNotificationsFor(one.getStudentId(), UserRole.STUDENT);
        assertNotNull(notes);
        assertNotNull(appState.getSkillPeers(one.getStudentId()));
    }

    @Test
    void leaveRoomDoesNotBlockAccount() {
        Student student = TestScenarioHelper.createStudent(appState, "leave", "Female");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        appState.leaveRoom(student.getStudentId());
        assertFalse(appState.isBlocked(student.getStudentId()));
        assertFalse(appState.isStudentBooked(student.getStudentId()));
        assertTrue(appState.getStudentsForAdmin(wardenEmail).stream()
                .anyMatch(s -> student.getStudentId().equals(s.getStudentId())));
        Student updated = appState.getStudent(student.getStudentId());
        assertEquals("left", updated.getAssignmentStatus());
    }

    @Test
    void wardenAdminQueriesAfterAssignment() {
        assertNotNull(appState.getAllAdmins());
        AdminAccount admin = appState.findAdminByEmail(wardenEmail);
        assertNotNull(admin);
        assertNotNull(appState.getStudentsForAdmin(wardenEmail));
        assertNotNull(appState.getRoommateRequestsForAdmin(wardenEmail));
        assertTrue(appState.adminHasAssignedHostel(wardenEmail));
    }

    @Test
    void rejectStudentHostelRequest() {
        Student student = TestScenarioHelper.createStudent(appState, "reject", "Female");
        Building girls = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        TestScenarioHelper.assignWarden(appState, girls, wardenEmail);
        TestScenarioHelper.prepareStudentForHostel(appState, student, girls);
        student.setGender("Female");
        appState.saveStudent(student);

        if (appState.sendStudentHostelRequest(student.getStudentId(), girls.getBuildingId())) {
            HostelJoinRequest pending = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
            appState.rejectStudentHostelRequest(pending.getRequestId());
            assertEquals(HostelJoinRequest.Status.REJECTED, pending.getStatus());
        }
    }

    @Test
    void removeStudentFromHostelByWarden() {
        Student student = TestScenarioHelper.createStudent(appState, "remove", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertFalse(appState.removeStudentFromHostel("wrong-admin", student.getStudentId()));
        assertTrue(appState.removeStudentFromHostel(wardenEmail, student.getStudentId()));
        assertFalse(appState.isStudentBooked(student.getStudentId()));
    }

    @Test
    void buildingOwnerAdminAssignment() {
        assertFalse(appState.adminHasAssignedHostel("nonexistent"));
        String femaleWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "intgirlsw", "Female");
        Building girls = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        girls.setAssignedAdminId(null);
        assertTrue(appState.assignAdminToBuilding(girls.getBuildingId(), femaleWarden, "Girls"));
        assertEquals(femaleWarden, appState.getBuilding(girls.getBuildingId()).getAssignedAdminId());
        Building unassigned = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        unassigned.setAssignedAdminId(null);
        appState.assignAdminToBuilding(unassigned.getBuildingId(), wardenEmail, "Boys");
        assertEquals(wardenEmail, appState.getBuilding(unassigned.getBuildingId()).getAssignedAdminId());
        assertNotNull(appState.getBuildingsForAdmin(wardenEmail));
        assertFalse(appState.adminOwnsRoom(wardenEmail, "INVALID-ROOM"));
    }

    @Test
    void declineRoommateAndSkillRequests() {
        Student one = TestScenarioHelper.createStudent(appState, "decA", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "decB", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
                if (one.getStudentId().equals(r.getSenderId())) {
                    appState.declineRoommateRequest(r);
                    break;
                }
            }
        }
        if (appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Python", SkillRequest.Mode.LEARN)) {
            for (SkillRequest r : appState.getIncomingSkillRequests(two.getStudentId())) {
                appState.declineSkillRequest(r.getRequestId(), two.getStudentId());
                appState.cancelSkillRequest(r.getRequestId(), one.getStudentId());
                break;
            }
        }
        assertNotNull(appState.getSkillRequestsFor(one.getStudentId()));
        assertNotNull(appState.getHostelsForStudent(one));
        assertNotNull(appState.getActiveStudentHostelJoin(one.getStudentId()));
    }

    @Test
    void addBuildingCreatesRooms() {
        int before = appState.getRooms().size();
        Building b = new Building("T" + System.nanoTime(), "Test Tower", "Boys", 1, 2, null);
        appState.addBuilding(b, 1, 2);
        assertTrue(appState.getRooms().size() >= before + 2);
        appState.persistAll();
    }

    @Test
    void assignAdminToBuildingAssignsRooms() {
        String femaleWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "intapprw", "Female");
        Building target = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        target.setAssignedAdminId(null);
        assertTrue(appState.assignAdminToBuilding(target.getBuildingId(), femaleWarden, "Girls"));
        Building updated = appState.getBuilding(target.getBuildingId());
        assertEquals(femaleWarden, updated.getAssignedAdminId());
        assertEquals("Girls", updated.getHostelSide());
        assertFalse(appState.getRoomsForAdmin(femaleWarden).isEmpty());
    }

    @Test
    void notificationsForRolesAndActiveJoin() {
        assertNotNull(appState.getNotificationsFor(wardenEmail, UserRole.WARDEN));
        assertNotNull(appState.getNotificationsFor(ownerEmail, UserRole.OWNER));
        Student student = TestScenarioHelper.createStudent(appState, "note", "Male");
        appState.getActiveStudentHostelJoin(student.getStudentId());
        appState.getHostelsForStudent(student);
    }

    @Test
    void roomRentPaymentConfirmsBookingAfterDefaultProfileFee() {
        Student student = TestScenarioHelper.createStudent(appState, "rentpay", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        student.setHostelFeeDue(42000);
        appState.saveStudent(student);
        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest pending = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        appState.approveStudentHostelRequest(pending.getRequestId());
        Room room = appState.getRecommendedRooms(student.getStudentId()).get(0);
        assertTrue(appState.assignRoom(student.getStudentId(), room.getRoomId()));
        appState.acceptRoom(student.getStudentId());

        Student refreshed = appState.getStudent(student.getStudentId());
        double roomRent = appState.estimateRoomCostForStudent(student.getStudentId(), room.getRoomId());
        assertTrue(roomRent > 0);
        assertEquals(roomRent, refreshed.getOutstandingBalance(), 0.01);

        assertTrue(appState.recordPayment(student.getStudentId(), roomRent, "Cash", "2026-06"));
        assertEquals(BookingStatus.CONFIRMED, appState.getBookingStatus(student.getStudentId()));
        assertTrue(refreshed.isPaymentVerified());
    }

    @Test
    void recordPaymentPartialThenFull() {
        Student student = TestScenarioHelper.createStudent(appState, "payfull", "Male");
        student.setHostelFeeDue(200);
        student.setHostelFeePaid(0);
        appState.saveStudent(student);
        appState.recordPayment(student.getStudentId(), 50, "Cash", "2026-01");
        assertTrue(student.getOutstandingBalance() > 0);
        appState.recordPayment(student.getStudentId(), student.getOutstandingBalance(), "Cash", "2026-02");
        assertEquals(BookingStatus.CONFIRMED, appState.getBookingStatus(student.getStudentId()));
    }
}
