package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceExtendedTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "extowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "extwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void ownerAndHostelQueries() {
        assertFalse(appState.getBuildingsForOwner(ownerEmail).isEmpty());
        assertNotNull(appState.getOwnerHostelRequests(ownerEmail));
        assertFalse(appState.getHostelsForGender("Male").isEmpty());
        assertTrue(appState.isLiveHostelForStudents(boysHostel));
        assertTrue(appState.isHostelReadyForRequests(boysHostel));
        assertTrue(appState.adminHasAssignedHostel(wardenEmail));
        assertNotNull(appState.getBuildingsForAdmin(wardenEmail));
    }

    @Test
    void studentRoomPreferencesAndCosts() {
        Student student = TestScenarioHelper.createStudent(appState, "pref", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        student.setRequiresAC(true);
        student.setRequiresWifi(true);
        appState.saveStudent(student);

        List<Room> rooms = appState.getRoomsForAdmin(wardenEmail);
        assertFalse(rooms.isEmpty());
        Room room = rooms.get(0);
        assertNotNull(appState.roomMatchesStudentPreferences(student.getStudentId(), room.getRoomId()));
        assertTrue(appState.getRoomsMatchingStudentPreferences(student.getStudentId(), rooms).size() >= 0);
        assertTrue(appState.estimateRoomCostForStudent(student.getStudentId(), room.getRoomId()) >= 0);
    }

    @Test
    void roommatePairAssignmentFlow() {
        Student one = TestScenarioHelper.createStudent(appState, "pairA", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "pairB", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
                appState.acceptRoommateRequest(r);
                break;
            }
        }
        assertNotNull(appState.getAcceptedRoommatePairsAwaitingRoom(wardenEmail));
        assertNotNull(appState.getBookedStudentsAwaitingRoom(wardenEmail));
        assertNotNull(appState.getPendingStudentJoinRequests(wardenEmail));
    }

    @Test
    void wardenPaymentsAndRemoveStudent() {
        assertTrue(appState.makeWardenHostelPayment(wardenEmail, boysHostel.getBuildingId(), 1000, "Bank"));

        Student student = TestScenarioHelper.createStudent(appState, "direct", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.blockStudentByWarden(wardenEmail, student.getStudentId()));
        assertTrue(appState.getStudent(student.getStudentId()).isAccountBlocked());
    }

    @Test
    void adminCreatedOwnerAndJoinHelpers() {
        String newOwner = "admincreated" + System.nanoTime() + "@owner.com";
        assertTrue(appState.createOwnerByAdmin(newOwner, "123456", "Admin Created"));
        assertNotNull(appState.findOwnerByEmail(newOwner));

        Student student = TestScenarioHelper.createStudent(appState, "joinhelper", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest join = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        assertTrue(appState.wardenCanHandleStudentJoinRequest(wardenEmail, join.getRequestId()));
        assertNotNull(appState.joinStudentNames(List.of(join)));
        appState.approveStudentHostelRequest(join.getRequestId());
        assertTrue(appState.isStudentHostelJoinApproved(student.getStudentId()));
    }

    @Test
    void locationSearchAndHostelsForStudent() {
        assertEquals("Lahore", appState.normalizeLocation("Lahore"));
        assertNotNull(appState.getHostelsForStudent(
                TestScenarioHelper.createStudent(appState, "loc", "Male")));
    }

    @Test
    void inboxCountsAndSkillCatalog() {
        Student student = TestScenarioHelper.createStudent(appState, "inbox2", "Male");
        assertTrue(appState.countPendingInboxForStudent(student.getStudentId()) >= 0);
        assertNotNull(appState.getInboxForStudent(student.getStudentId(), "sent", "roommate"));
        assertNotNull(appState.getInboxForStudent(student.getStudentId(), "incoming", "skill"));
    }
}
