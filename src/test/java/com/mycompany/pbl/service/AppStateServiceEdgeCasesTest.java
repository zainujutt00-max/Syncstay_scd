package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceEdgeCasesTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seedScenario() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "edgeowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "edgewarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void loginWithAdminIdAndInvalidCredentials() {
        assertTrue(appState.login(wardenEmail, "wrong").isEmpty());
        Optional<SessionUser> byEmail = appState.login(wardenEmail, "123456");
        assertTrue(byEmail.isPresent());
        assertEquals(UserRole.WARDEN, byEmail.get().getRole());
        assertNull(appState.findAdminByEmail(null));
        assertNull(appState.findAdminById("missing-admin"));
    }

    @Test
    void assignRoomAndPaymentEdgeCases() {
        assertFalse(appState.assignRoom("nobody", "ROOM1"));

        Student student = TestScenarioHelper.createStudent(appState, "payedge", "Male");
        appState.recordPayment(student.getStudentId(), 0);
        appState.recordPayment(student.getStudentId(), -5);
        appState.recordPayment("missing", 100);

        Room anyRoom = appState.getRooms().stream().findFirst().orElse(null);
        if (anyRoom != null && anyRoom.getRoomId() != null
                && appState.getBookedBuildingId(student.getStudentId()) == null) {
            assertFalse(appState.assignRoom(student.getStudentId(), anyRoom.getRoomId()));
        }
    }

    @Test
    void hostelRequestValidation() {
        Student student = TestScenarioHelper.createStudent(appState, "edge", "Female");
        assertFalse(appState.sendStudentHostelRequest(student.getStudentId(), "INVALID-BUILDING"));
        assertFalse(appState.canStudentRequestHostel(student.getStudentId(), "INVALID"));

        Building girls = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        TestScenarioHelper.assignWarden(appState, girls, wardenEmail);
        TestScenarioHelper.prepareStudentForHostel(appState, student, girls);
        student.setGender("Female");
        appState.saveStudent(student);

        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), girls.getBuildingId()));
        assertFalse(appState.sendStudentHostelRequest(student.getStudentId(), girls.getBuildingId()));
        HostelJoinRequest pending = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        assertTrue(appState.cancelStudentHostelRequest(student.getStudentId(), pending.getRequestId()));
        assertFalse(appState.cancelStudentHostelRequest(student.getStudentId(), "bad-id"));
    }

    @Test
    void assignAdminToBuildingInvalidBuilding() {
        assertFalse(appState.assignAdminToBuilding("INVALID", wardenEmail, "Boys"));
        Building b = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        b.setAssignedAdminId(null);
        assertTrue(appState.assignAdminToBuilding(b.getBuildingId(), wardenEmail, "Boys"));
        assertEquals(wardenEmail, appState.getBuilding(b.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void partialPaymentUpdatesStatus() {
        Student student = TestScenarioHelper.createStudent(appState, "partial", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        student = appState.getStudent(student.getStudentId());
        if (student.getOutstandingBalance() > 0) {
            appState.recordPayment(student.getStudentId(), 100, "Bank");
            assertEquals(BookingStatus.PAID, appState.getBookingStatus(student.getStudentId()));
        }
    }

    @Test
    void roommateRequestIneligible() {
        Student one = TestScenarioHelper.createStudent(appState, "inel1", "Male");
        assertFalse(appState.sendRoommateRequest(one.getStudentId(), "nobody"));
        assertFalse(appState.cancelRoommateRequest(one.getStudentId(), "nobody"));
    }
}
