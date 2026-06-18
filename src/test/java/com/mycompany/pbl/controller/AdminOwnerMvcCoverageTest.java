package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminOwnerMvcCoverageTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;
    private Student student;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "mvcowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "mvcwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
        student = TestScenarioHelper.createStudent(appState, "mvcstu", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
    }

    @Test
    void adminAllPagesAndPosts() throws Exception {
        var warden = TestScenarioHelper.wardenSession(wardenEmail);
        mockMvc.perform(get("/admin/dashboard").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/requests").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/payments").session(warden)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/rooms").session(warden)).andExpect(status().isOk());

        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest join = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();

        mockMvc.perform(post("/admin/approve-join").session(warden).param("requestId", join.getRequestId()))
                .andExpect(redirectedUrl("/admin/requests"));
        mockMvc.perform(post("/admin/remove-student").session(warden).param("studentId", student.getStudentId()))
                .andExpect(redirectedUrl("/admin/students"));

        Room room = appState.getRecommendedRooms(student.getStudentId()).stream().findFirst().orElse(null);
        if (room != null) {
            mockMvc.perform(post("/admin/assign-room").session(warden)
                            .param("studentId", student.getStudentId())
                            .param("roomId", room.getRoomId()))
                    .andExpect(redirectedUrl("/admin/rooms"));
            mockMvc.perform(post("/admin/room-amenities").session(warden)
                            .param("roomId", room.getRoomId())
                            .param("hasAc", "true")
                            .param("hasWifi", "true"))
                    .andExpect(redirectedUrl("/admin/rooms"));
        }

        mockMvc.perform(post("/admin/warden-payment").session(warden)
                        .param("hostelId", boysHostel.getBuildingId())
                        .param("amount", "500")
                        .param("paymentMethod", "Cash")
                        .param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));
    }

    @Test
    void ownerAllPagesAndPosts() throws Exception {
        var owner = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(get("/owner/dashboard").session(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/hostels").session(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/requests").session(owner)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/hostels/add").session(owner).param("locationSearch", "Lah"))
                .andExpect(status().isOk());
    }

    @Test
    void inboxControllerPosts() throws Exception {
        Student one = TestScenarioHelper.createStudent(appState, "inA", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "inB", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);
        appState.sendRoommateRequest(one.getStudentId(), two.getStudentId());
        appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Java",
                com.mycompany.pbl.SkillRequest.Mode.LEARN);

        var session = TestScenarioHelper.studentSession(two);
        mockMvc.perform(get("/student/inbox").session(session).param("tab", "incoming").param("filter", "roommate"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/student/inbox/roommate/accept").session(session)
                        .param("senderId", one.getStudentId()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void adminRejectJoinAndPayments() throws Exception {
        Student pending = TestScenarioHelper.createStudent(appState, "pendjoin", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, pending, boysHostel);
        appState.sendStudentHostelRequest(pending.getStudentId(), boysHostel.getBuildingId());
        var join = appState.getPendingStudentHostelJoin(pending.getStudentId()).orElseThrow();
        var warden = TestScenarioHelper.wardenSession(wardenEmail);

        mockMvc.perform(post("/admin/reject-join").session(warden).param("requestId", join.getRequestId()))
                .andExpect(redirectedUrl("/admin/requests"));

        Student booked = TestScenarioHelper.createStudent(appState, "paystu", "Male");
        TestScenarioHelper.bookStudent(appState, booked, boysHostel);
        mockMvc.perform(post("/admin/resolve-payment").session(warden)
                        .param("studentId", booked.getStudentId())
                        .param("amount", "100")
                        .param("paymentMethod", "Cash")
                        .param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));
    }

    @Test
    void ownerHostelAddAndUnifiedSignup() throws Exception {
        var owner = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(post("/owner/hostels/add").session(owner)
                        .param("buildingName", "New Tower")
                        .param("hostelSide", "Girls")
                        .param("location", "Karachi")
                        .param("rentPerMonth", "28000")
                        .param("numFloors", "2")
                        .param("floorRooms", "4")
                        .param("floorRooms", "3"))
                .andExpect(redirectedUrl("/owner/requests"));

        mockMvc.perform(get("/signup")).andExpect(status().isOk());
        mockMvc.perform(get("/owner/register")).andExpect(redirectedUrl("/signup"));
    }

    @Test
    void superAdminAssignsWardenToBuilding() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);
        String newWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "reqwarden", "Female");
        assertTrue(appState.assignAdminToBuilding(extra.getBuildingId(), newWarden, "Girls"));
        assertEquals(newWarden, appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());
    }
}
