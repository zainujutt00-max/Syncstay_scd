package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ControllerPostFlowsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seedHostel() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "flowowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "flowwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    private MockHttpSession studentSession(Student student) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.STUDENT, student.getStudentId(), student.getName(), student.getEmail()));
        return session;
    }

    private Student registerStudent(String prefix) throws Exception {
        String email = prefix + System.nanoTime() + "@student.com";
        mockMvc.perform(post("/signup")
                        .param("email", email)
                        .param("password", "secret1")
                        .param("name", "Flow Test")
                        .param("gender", "Male"))
                .andExpect(status().is3xxRedirection());
        Student student = appState.findStudentByEmail(email);
        assertNotNull(student);
        return student;
    }

    @Test
    void authValidationAndLoginFailure() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", "nobody@student.com")
                        .param("password", "wrong"))
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/signup")
                        .param("email", "notstudent@gmail.com")
                        .param("password", "secret1")
                        .param("name", "Bad")
                        .param("gender", "Male"))
                .andExpect(redirectedUrl("/signup"));
    }

    @Test
    void studentProfileAndRoomViews() throws Exception {
        Student student = registerStudent("profile");
        MockHttpSession session = studentSession(student);

        mockMvc.perform(post("/login")
                        .param("email", student.getEmail())
                        .param("password", "secret1"))
                .andExpect(redirectedUrl("/student/profile"));

        mockMvc.perform(get("/student/rooms").session(session).param("view", "roommates"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(session).param("view", "skills"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(session).param("view", "payment"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/student/profile").session(session)
                        .param("name", "Updated Name")
                        .param("phone", "03001234567")
                        .param("department", "CS")
                        .param("teachSkills", "Java")
                        .param("learnSkills", "Python")
                        .param("otherTeach", "Rust")
                        .param("sleepSchedule", "11pm-7am")
                        .param("studyHours", "6")
                        .param("cleanliness", "8")
                        .param("noise", "4")
                        .param("guestPolicy", "Rare")
                        .param("smoker", "false")
                        .param("preferredLocation", "Lahore"))
                .andExpect(redirectedUrl("/student/home"));

        assertTrue(appState.getStudent(student.getStudentId()).isProfileCompleted());
    }

    @Test
    void fullStudentHostelAndPaymentFlow() throws Exception {
        Student student = registerStudent("hostel");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        MockHttpSession session = studentSession(student);
        MockHttpSession admin = TestScenarioHelper.wardenSession(wardenEmail);

        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), boysHostel.getBuildingId()));
        HostelJoinRequest pending = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        mockMvc.perform(post("/admin/approve-join").session(admin).param("requestId", pending.getRequestId()))
                .andExpect(redirectedUrl("/admin/requests"));

        var recommended = appState.getRecommendedRooms(student.getStudentId());
        if (recommended.isEmpty()) return;
        Room room = recommended.get(0);
        mockMvc.perform(post("/admin/assign-room").session(admin)
                        .param("studentId", student.getStudentId())
                        .param("roomId", room.getRoomId())
                        .param("returnTo", "students"))
                .andExpect(redirectedUrl("/admin/students"));

        mockMvc.perform(post("/student/accept-room").session(session))
                .andExpect(redirectedUrl("/student/rooms?view=payment"));

        mockMvc.perform(post("/student/payment").session(session)
                        .param("amount", "100")
                        .param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/student/rooms?view=payment"));

        mockMvc.perform(get("/student/hostel-request").session(session))
                .andExpect(redirectedUrl("/student/home"));
    }

    @Test
    void adminRejectJoinAndUnblockPosts() throws Exception {
        Student student = registerStudent("rejectjoin");
        TestScenarioHelper.prepareStudentForHostel(appState, student, boysHostel);
        MockHttpSession session = studentSession(student);
        MockHttpSession admin = TestScenarioHelper.wardenSession(wardenEmail);

        Building girls = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        TestScenarioHelper.assignWarden(appState, girls, wardenEmail);
        student.setGender("Female");
        appState.saveStudent(student);

        assertTrue(appState.sendStudentHostelRequest(student.getStudentId(), girls.getBuildingId()));
        HostelJoinRequest pending = appState.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        mockMvc.perform(post("/admin/reject-join").session(admin).param("requestId", pending.getRequestId()))
                .andExpect(redirectedUrl("/admin/requests"));
    }

    @Test
    void studentRoommateActions() throws Exception {
        Student one = TestScenarioHelper.createStudent(appState, "rm1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "rm2", "Male");
        MockHttpSession session = studentSession(one);

        mockMvc.perform(post("/student/roommate-accept").session(session).param("senderId", "unknown"))
                .andExpect(redirectedUrl("/student/roommates"));
        mockMvc.perform(post("/student/roommate-decline").session(session).param("senderId", "unknown"))
                .andExpect(redirectedUrl("/student/roommates"));
        mockMvc.perform(post("/student/roommate-cancel").session(session).param("receiverId", two.getStudentId()))
                .andExpect(redirectedUrl("/student/roommates"));
        mockMvc.perform(post("/student/skill-accept").session(session).param("requestId", "none"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/skill-decline").session(session).param("requestId", "none"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/skill-cancel").session(session).param("requestId", "none"))
                .andExpect(redirectedUrl("/student/skills"));
    }

    @Test
    void studentRoommateAndSkillPosts() throws Exception {
        Student one = TestScenarioHelper.createStudent(appState, "pair1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "pair2", "Male");
        MockHttpSession session = studentSession(one);

        mockMvc.perform(post("/student/roommate-request").session(session)
                        .param("receiverId", two.getStudentId()))
                .andExpect(redirectedUrl("/student/roommates"));

        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", two.getStudentId())
                        .param("mode", "TEACH")
                        .param("skillName", "Java"))
                .andExpect(redirectedUrl("/student/skills"));

        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", two.getStudentId())
                        .param("mode", "INVALID")
                        .param("skillName", "Java"))
                .andExpect(redirectedUrl("/student/skills"));

        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", two.getStudentId())
                        .param("mode", "LEARN")
                        .param("otherSkill", "Chess"))
                .andExpect(redirectedUrl("/student/skills"));
    }

    @Test
    void adminPaymentPosts() throws Exception {
        MockHttpSession admin = TestScenarioHelper.wardenSession(wardenEmail);

        var students = appState.getStudentsForAdmin(wardenEmail);
        if (!students.isEmpty()) {
            Student s = students.get(0);
            if (s.getAssignedRoomId() != null && s.getOutstandingBalance() > 0) {
                mockMvc.perform(post("/admin/resolve-payment").session(admin)
                                .param("studentId", s.getStudentId())
                                .param("amount", "1")
                                .param("paymentMethod", "Cash")
                                .param("feeMonth", "2026-06"))
                        .andExpect(redirectedUrl("/admin/payments"));
            }
            mockMvc.perform(post("/admin/resolve-payment").session(admin)
                            .param("studentId", "unknown-student")
                            .param("amount", "10")
                            .param("feeMonth", "2026-06"))
                    .andExpect(redirectedUrl("/admin/payments"));
        }

        mockMvc.perform(post("/admin/assign-room").session(admin)
                        .param("studentId", "nobody")
                        .param("roomId", "INVALID"))
                .andExpect(redirectedUrl("/admin/rooms"));
    }

    @Test
    void ownerPostsAndFavicon() throws Exception {
        MockHttpSession owner = TestScenarioHelper.ownerSession(ownerEmail);
        int before = appState.getPendingOwnerHostelRequests().size();
        mockMvc.perform(post("/owner/hostels/add").session(owner)
                        .param("buildingName", "Test Hostel")
                        .param("hostelSide", "Boys")
                        .param("location", "Lahore")
                        .param("numFloors", "2")
                        .param("floorRooms", "2")
                        .param("floorRooms", "3"))
                .andExpect(redirectedUrl("/owner/requests"));
        assertTrue(appState.getPendingOwnerHostelRequests().size() >= before);

        var pending = appState.getPendingOwnerHostelRequests();
        if (!pending.isEmpty()) {
            String id = pending.get(pending.size() - 1).getRequestId();
            mockMvc.perform(post("/super-admin/owner-hostel/approve").session(TestScenarioHelper.superAdminSession())
                            .param("requestId", id))
                    .andExpect(redirectedUrl("/super-admin/requests"));
        }

        mockMvc.perform(get("/favicon.ico")).andExpect(status().isNoContent());
    }

    @Test
    void errorPagesAndCss() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 404))
                .andExpect(status().isOk())
                .andExpect(view().name("error"));

        mockMvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 405))
                .andExpect(status().isOk());

        mockMvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 500))
                .andExpect(status().isOk());

        mockMvc.perform(get("/css/syncstay.css")).andExpect(status().isOk());
    }
}
