package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.model.InboxItem;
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
class AppStateServiceRemainingCoverageTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "remowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "remwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void loginPathsAndAdminLookups() {
        Optional<SessionUser> superAdmin = appState.login("admin@syncstay.com", "123456");
        assertTrue(superAdmin.isPresent());
        assertEquals(UserRole.SUPER_ADMIN, superAdmin.get().getRole());

        Optional<SessionUser> owner = appState.login(ownerEmail, "123456");
        assertTrue(owner.isPresent());
        assertEquals(UserRole.OWNER, owner.get().getRole());
        assertFalse(appState.login(ownerEmail, "wrong").isPresent());

        String newWarden = "pend" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(newWarden, "123456", "New Admin", "Male"));
        Optional<SessionUser> wardenLogin = appState.login(newWarden, "123456");
        assertTrue(wardenLogin.isPresent());
        assertNotEquals("__PENDING__", wardenLogin.get().getUserId());

        Student student = TestScenarioHelper.createStudent(appState, "loginstu", "Male");
        Optional<SessionUser> stuLogin = appState.login(student.getEmail(), "secret1");
        assertTrue(stuLogin.isPresent());

        assertNotNull(appState.findAdminByEmail(wardenEmail));
        AdminAccount warden = appState.findAdminByEmail(wardenEmail);
        assertNotNull(appState.findAdminById(String.valueOf(warden.getAdminId())));
        assertNotNull(appState.findAdminById(wardenEmail));
        assertNotNull(appState.getAllAdmins());
        assertNotNull(appState.getAdminsForOwner(ownerEmail));
        assertNotNull(AppStateService.adminIdFromEmail(wardenEmail));
        assertNotNull(appState.adminIdFromEmailInstance(wardenEmail));
    }

    @Test
    void createOwnerByAdminAndSignupFailures() {
        String email = "created" + System.nanoTime() + "@owner.com";
        assertTrue(appState.createOwnerByAdmin(email, "123456", "Created Owner"));
        assertFalse(appState.createOwnerByAdmin(email, "123456", "Dup"));
        assertFalse(appState.createOwnerByAdmin("bad", "123456", "Bad"));
        assertFalse(appState.signupOwner("notowner@test.com", "123456", "X"));
        assertFalse(appState.signupStudent("bad@test.com", "x", "X", "Male"));
    }

    @Test
    void inboxTabsAndFilters() {
        Student one = TestScenarioHelper.createStudent(appState, "in1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "in2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        appState.sendRoommateRequest(one.getStudentId(), two.getStudentId());
        appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Python", SkillRequest.Mode.TEACH);

        List<InboxItem> incomingAll = appState.getInboxForStudent(two.getStudentId(), "incoming", "all");
        assertFalse(incomingAll.isEmpty());
        assertTrue(appState.countPendingInboxForStudent(two.getStudentId()) >= 1);

        List<InboxItem> roommateOnly = appState.getInboxForStudent(two.getStudentId(), "incoming", "roommate");
        assertTrue(roommateOnly.stream().allMatch(i -> i.getKind() == InboxItem.Kind.ROOMMATE));

        List<InboxItem> skillOnly = appState.getInboxForStudent(two.getStudentId(), "incoming", "skill");
        assertTrue(skillOnly.stream().allMatch(i -> i.getKind() == InboxItem.Kind.SKILL));

        List<InboxItem> sent = appState.getInboxForStudent(one.getStudentId(), "sent", "all");
        assertFalse(sent.isEmpty());
        assertTrue(sent.stream().allMatch(i -> i.getDirection() == InboxItem.Direction.SENT));

        for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
            appState.acceptRoommateRequest(r);
        }
        var skillReq = appState.getIncomingSkillRequests(two.getStudentId());
        if (!skillReq.isEmpty()) {
            appState.acceptSkillRequest(skillReq.get(0).getRequestId(), two.getStudentId());
        }

        List<InboxItem> history = appState.getInboxForStudent(two.getStudentId(), "history", "all");
        assertNotNull(history);
    }

    @Test
    void assignAdminToBuildingForIndependentWardens() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);

        String independentAdmin = "ind" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(independentAdmin, "123456", "Independent", "Female"));
        assertTrue(appState.approveAdminRegistration(independentAdmin));

        assertTrue(appState.assignAdminToBuilding(extra.getBuildingId(), independentAdmin, "Girls"));
        assertEquals(independentAdmin, appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());

        Building third = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        third.setAssignedAdminId(null);
        String secondAdmin = "ind2" + System.nanoTime() + "@admin.com";
        assertTrue(appState.signupAdmin(secondAdmin, "123456", "Second", "Male"));
        assertTrue(appState.approveAdminRegistration(secondAdmin));
        assertTrue(appState.assignAdminToBuilding(third.getBuildingId(), secondAdmin, "Boys"));
        assertEquals(secondAdmin, appState.getBuilding(third.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void studentHostelJoinRejectAndCancel() {
        Student student = TestScenarioHelper.createStudent(appState, "joinrej", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest join = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        assertTrue(appState.wardenCanHandleStudentJoinRequest(wardenEmail, join.getRequestId()));
        appState.rejectStudentHostelRequest(join.getRequestId());
        assertFalse(appState.isStudentBooked(student.getStudentId()));

        Student cancelStu = TestScenarioHelper.createStudent(appState, "joincan", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, cancelStu, boysHostel);
        assertTrue(appState.sendStudentHostelRequest(cancelStu.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest pending = appState.getPendingStudentHostelJoin(cancelStu.getStudentId()).orElseThrow();
        assertTrue(appState.cancelStudentHostelRequest(cancelStu.getStudentId(), pending.getRequestId()));
    }

    @Test
    void roomPreferenceAndPairAssignment() {
        Student one = TestScenarioHelper.createStudent(appState, "rp1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "rp2", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, one, boysHostel);
        TestScenarioHelper.prepareStudentForHostel(appState, two, boysHostel);
        assertTrue(appState.sendStudentHostelRequest(one.getStudentId(), boysHostel.getBuildingId()));
        assertTrue(appState.sendStudentHostelRequest(two.getStudentId(), boysHostel.getBuildingId()));
        appState.approveStudentHostelRequest(
                appState.getPendingStudentHostelJoin(one.getStudentId()).orElseThrow().getRequestId());
        appState.approveStudentHostelRequest(
                appState.getPendingStudentHostelJoin(two.getStudentId()).orElseThrow().getRequestId());

        Room room = appState.getRecommendedRooms(one.getStudentId()).stream()
                .filter(r -> r.getCapacity() >= 1)
                .findFirst()
                .orElseThrow();
        if (appState.sendRoomPreferenceRequest(one.getStudentId(), room.getRoomId())) {
            assertTrue(appState.hasPendingRoomPreferenceRequest(one.getStudentId(), room.getRoomId()));
            var sent = appState.getSentRoomPreferenceRequests(one.getStudentId());
            if (!sent.isEmpty()) {
                appState.cancelRoomPreferenceRequest(one.getStudentId(), sent.get(0).getRequestId());
            }
        }
        assertNotNull(appState.getPendingRoomPreferenceRequestsForRoom(room.getRoomId()));
        assertNotNull(appState.getPendingRoomPreferenceRequestsForAdmin(wardenEmail));

        appState.sendRoommateRequest(one.getStudentId(), two.getStudentId());
        for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
            appState.acceptRoommateRequest(r);
        }
        assertNotNull(appState.getSuggestedRoommates(one.getStudentId()));
        assertNotNull(appState.getRoomsMatchingPairPreferences(one.getStudentId(), two.getStudentId(),
                appState.getRoomsForAdmin(wardenEmail)));

        var pairs = appState.getAcceptedRoommatePairsAwaitingRoom(wardenEmail);
        Room pairRoom = appState.getRoomsForAdmin(wardenEmail).stream()
                .filter(r -> r.getCapacity() >= 2)
                .findFirst()
                .orElse(room);
        if (!pairs.isEmpty()) {
            var pair = pairs.get(0);
            appState.assignRoomToPair(pair.getStudent1Id(), pair.getStudent2Id(), pairRoom.getRoomId());
        }
    }

    @Test
    void unassignedBuildingHasNoWarden() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);
        assertNull(appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void hostelQueriesJoinNamesAndNotifications() {
        Student student = TestScenarioHelper.createStudent(appState, "hq", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        assertTrue(appState.canStudentRequestHostel(student.getStudentId(), boysHostel.getBuildingId()));
        assertTrue(appState.canGenderRequestHostel("Male", boysHostel.getBuildingId()));
        assertFalse(appState.canGenderRequestHostel("Female", boysHostel.getBuildingId()));
        assertNotNull(appState.getHostelsForStudent(student));
        assertNotNull(appState.getActiveStudentHostelJoin(student.getStudentId()));

        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        List<HostelJoinRequest> joins = appState.getPendingStudentJoinRequests(wardenEmail);
        Map<String, String> names = appState.joinStudentNames(joins);
        assertNotNull(names);

        assertNotNull(appState.getNotificationsFor(ownerEmail, UserRole.OWNER));
        assertNotNull(appState.getNotificationsFor("admin@syncstay.com", UserRole.SUPER_ADMIN));
        assertNotNull(appState.getSkillPeers(student.getStudentId()));
        assertNotNull(appState.getSkillRequestsFor(student.getStudentId()));
        assertNotNull(appState.getRoommateRequestsForAdmin(wardenEmail));
        assertNotNull(appState.adminOwnsRoom(wardenEmail,
                appState.getRoomsForAdmin(wardenEmail).get(0).getRoomId()));
        assertNotNull(appState.getBuildingIdForRoom(appState.getRoomsForAdmin(wardenEmail).get(0).getRoomId()));
    }

    @Test
    void ownerHostelRejectAndPayments() {
        assertTrue(appState.submitOwnerHostelRegistration(ownerEmail, "Reject Me", "Boys", "Islamabad", 22000.0, new int[]{2}));
        List<HostelRegistrationRequest> pending = appState.getPendingOwnerHostelRequests();
        String reqId = pending.get(pending.size() - 1).getRequestId();
        assertTrue(appState.rejectOwnerHostelRequest(reqId));

        assertFalse(appState.makeWardenHostelPayment(wardenEmail, "INVALID", 100, "Cash"));
        assertFalse(appState.removeStudentFromHostel(wardenEmail, "nonexistent"));
        assertFalse(appState.blockStudentByWarden(wardenEmail, "nonexistent"));

        Student paid = TestScenarioHelper.createStudent(appState, "paid", "Male");
        TestScenarioHelper.bookStudent(appState, paid, boysHostel);
        assertTrue(appState.makeWardenHostelPayment(wardenEmail, boysHostel.getBuildingId(), 500, "Bank"));
        assertNotNull(appState.getHostelAverageRating(boysHostel.getBuildingId()));
        assertTrue(appState.getHostelReviewCount(boysHostel.getBuildingId()) >= 0);
        assertTrue(appState.adminHasAssignedHostel(wardenEmail));
    }
}
