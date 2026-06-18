package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceRoomFlowTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "roomowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "roomwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void roomPreferenceRequestFlow() {
        Student student = TestScenarioHelper.createStudent(appState, "roompref", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        Room room = appState.getRoomsForAdmin(wardenEmail).get(0);

        assertFalse(appState.hasPendingRoomPreferenceRequest(student.getStudentId(), room.getRoomId()));
        if (appState.sendRoomPreferenceRequest(student.getStudentId(), room.getRoomId())) {
            assertTrue(appState.hasPendingRoomPreferenceRequest(student.getStudentId(), room.getRoomId()));
            var sent = appState.getSentRoomPreferenceRequests(student.getStudentId());
            assertFalse(sent.isEmpty());
            appState.cancelRoomPreferenceRequest(student.getStudentId(), sent.get(0).getRequestId());
        }
        assertNotNull(appState.getPendingRoomPreferenceRequestsForAdmin(wardenEmail));
        assertNotNull(appState.getPendingRoomPreferenceRequestsForRoom(room.getRoomId()));
    }

    @Test
    void assignPairAndUpdateAmenities() {
        Student one = TestScenarioHelper.createStudent(appState, "p1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "p2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
                appState.acceptRoommateRequest(r);
                break;
            }
        }
        Room room = appState.getRoomsForAdmin(wardenEmail).stream()
                .filter(r -> r.getCapacity() >= 2)
                .findFirst()
                .orElse(null);
        if (room != null && appState.areMutualRoommates(one, two)) {
            assertTrue(appState.assignRoomToPair(one.getStudentId(), two.getStudentId(), room.getRoomId())
                    || appState.isInConfirmedPairAwaitingRoom(one.getStudentId()));
        }

        assertTrue(appState.updateRoomAmenities(wardenEmail, room.getRoomId(),
                true, true, true, true, true, true));
        appState.persistAll();
    }

    @Test
    void studentRoomRequestViaControllerPath() {
        Student student = TestScenarioHelper.createStudent(appState, "roomreq", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        Room room = appState.getRoomsForAdmin(wardenEmail).get(0);
        assertNotNull(appState.getRoomsMatchingPairPreferences(
                student.getStudentId(), student.getStudentId(), List.of(room)));
        assertNotNull(appState.getSkillRequestsFor(student.getStudentId()));
        assertNotNull(appState.getSentRoommateRequests(student.getStudentId()));
        assertNotNull(appState.getSentSkillRequests(student.getStudentId()));
    }
}
