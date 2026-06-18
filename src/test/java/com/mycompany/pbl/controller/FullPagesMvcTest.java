package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FullPagesMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;
    private Student studentA;
    private Student studentB;

    @BeforeEach
    void seedFullScenario() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "fullowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "fullwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
        studentA = TestScenarioHelper.createStudent(appState, "fullA", "Male");
        studentB = TestScenarioHelper.createStudent(appState, "fullB", "Male");
        TestScenarioHelper.bookStudent(appState, studentA, boysHostel);
        TestScenarioHelper.bookStudent(appState, studentB, boysHostel);
        if (appState.sendRoommateRequest(studentA.getStudentId(), studentB.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(studentB.getStudentId())) {
                appState.acceptRoommateRequest(r);
                break;
            }
        }
    }

    @Test
    void allRoleDashboardPagesRender() throws Exception {
        mockMvc.perform(get("/student/home").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/roommates").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/skills").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/notifications").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/inbox").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/profile").session(TestScenarioHelper.studentSession(studentA)))
                .andExpect(status().isOk());

        var warden = TestScenarioHelper.wardenSession(wardenEmail);
        mockMvc.perform(get("/admin/dashboard").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/rooms").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/payments").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/requests").session(warden)).andExpect(status().isOk());

        var owner = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(get("/owner/dashboard").session(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/hostels").session(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/requests").session(owner)).andExpect(status().isOk());

        var superAdmin = TestScenarioHelper.superAdminSession();
        mockMvc.perform(get("/super-admin/dashboard").session(superAdmin)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/hostels").session(superAdmin)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/owners").session(superAdmin)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/wardens").session(superAdmin)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/students").session(superAdmin)).andExpect(status().isOk());
    }

    @Test
    void studentRoomAndReviewPosts() throws Exception {
        var session = TestScenarioHelper.studentSession(studentA);
        var room = appState.getRoomsForAdmin(wardenEmail).get(0);
        mockMvc.perform(post("/student/room-request").session(session).param("roomId", room.getRoomId()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/student/review-submit").session(session)
                        .param("hostelId", boysHostel.getBuildingId())
                        .param("rating", "4")
                        .param("comment", "Nice place"))
                .andExpect(redirectedUrl("/student/home"));
    }

    @Test
    void studentRoomViewsAndThemeToggle() throws Exception {
        var session = TestScenarioHelper.studentSession(studentA);
        mockMvc.perform(get("/student/rooms").session(session).param("view", "payment"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(session).param("view", "assigned"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/theme/toggle").session(session).header("Referer", "http://localhost/student/home"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void authPagesRender() throws Exception {
        mockMvc.perform(get("/splash")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/signup")).andExpect(status().isOk());
        mockMvc.perform(get("/owner/register")).andExpect(redirectedUrl("/signup"));
        mockMvc.perform(get("/admin/pending-approval")).andExpect(status().is3xxRedirection());
    }
}
