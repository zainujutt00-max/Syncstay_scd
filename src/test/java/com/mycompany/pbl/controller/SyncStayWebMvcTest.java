package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class SyncStayWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private String studentEmail;

    @BeforeEach
    void seedUsers() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "webowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "webwarden");
        var student = TestScenarioHelper.createStudent(appState, "webstu", "Male");
        studentEmail = student.getEmail();
    }

    private MockHttpSession studentSession(String userId, String email) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.STUDENT, userId, "Test", email));
        return session;
    }

    @Test
    void splashAndLoginPagesArePublic() throws Exception {
        mockMvc.perform(get("/splash")).andExpect(status().isOk()).andExpect(view().name("splash"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/signup")).andExpect(status().isOk()).andExpect(view().name("signup"));
        mockMvc.perform(get("/")).andExpect(status().is3xxRedirection());
    }

    @Test
    void protectedRouteRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/student/home")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void studentLoginRedirectsToHome() throws Exception {
        var student = appState.findStudentByEmail(studentEmail);
        student.setProfileCompleted(true);
        student.setPreferredLocation("Lahore");
        appState.saveStudent(student);

        mockMvc.perform(post("/login")
                        .param("email", studentEmail)
                        .param("password", "secret1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/home"));
    }

    @Test
    void ownerLoginRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", ownerEmail)
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/owner/dashboard"));
    }

    @Test
    void wardenLoginRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/login")
                        .param("email", wardenEmail)
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    void studentPagesWithSession() throws Exception {
        var student = appState.findStudentByEmail(studentEmail);
        MockHttpSession session = studentSession(student.getStudentId(), studentEmail);
        mockMvc.perform(get("/student/home").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/roommates").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/skills").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/notifications").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/profile").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/payment").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/rooms?view=payment"));
    }

    @Test
    void wardenPagesWithSession() throws Exception {
        MockHttpSession session = TestScenarioHelper.wardenSession(wardenEmail);
        mockMvc.perform(get("/admin/dashboard").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/requests").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/payments").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/rooms").session(session)).andExpect(status().isOk());
    }

    @Test
    void ownerPagesWithSession() throws Exception {
        MockHttpSession session = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(get("/owner/dashboard").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/owner/hostels/add").session(session)).andExpect(status().isOk());
    }

    @Test
    void signupAndLogout() throws Exception {
        String email = "web" + System.nanoTime() + "@student.com";
        mockMvc.perform(post("/signup")
                        .param("email", email)
                        .param("password", "secret1")
                        .param("name", "Web User")
                        .param("gender", "Male"))
                .andExpect(status().is3xxRedirection());

        var registered = appState.findStudentByEmail(email);
        MockHttpSession session = studentSession(registered.getStudentId(), email);
        mockMvc.perform(get("/logout").session(session)).andExpect(status().is3xxRedirection());
    }

    @Test
    void blockedPageForBlockedStudent() throws Exception {
        var student = TestScenarioHelper.createStudent(appState, "blocked", "Male");
        student = appState.getStudent(student.getStudentId());
        student.setAccountBlocked(true);
        student.setBlockReason("Test");
        appState.saveStudent(student);
        MockHttpSession session = studentSession(student.getStudentId(), student.getEmail());
        mockMvc.perform(get("/blocked").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/home").session(session)).andExpect(redirectedUrl("/blocked"));
    }

    @Test
    void blockedPageRedirectsWhenNotBlocked() throws Exception {
        var student = TestScenarioHelper.createStudent(appState, "notblocked", "Male");
        MockHttpSession session = studentSession(student.getStudentId(), student.getEmail());
        mockMvc.perform(get("/blocked").session(session)).andExpect(redirectedUrl("/student/home"));
    }

    @Test
    void wrongRoleRedirectsFromStudentArea() throws Exception {
        mockMvc.perform(get("/student/home").session(TestScenarioHelper.ownerSession(ownerEmail)))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/admin/dashboard").session(studentSession(studentEmail, studentEmail)))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void wardenSelfSignupRemoved() throws Exception {
        mockMvc.perform(get("/admin/signup").session(studentSession(studentEmail, studentEmail)))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/admin/signup")
                        .param("email", "x@admin.com")
                        .param("password", "secret1")
                        .param("name", "X"))
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void superAdminDashboardAccessible() throws Exception {
        mockMvc.perform(get("/super-admin/requests").session(TestScenarioHelper.superAdminSession()))
                .andExpect(status().isOk());
    }
}
