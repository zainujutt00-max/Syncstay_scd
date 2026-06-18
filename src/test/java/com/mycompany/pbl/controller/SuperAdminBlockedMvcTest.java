package com.mycompany.pbl.controller;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SuperAdminBlockedMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "samowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "samwarden");
    }

    @Test
    void superAdminPagesRender() throws Exception {
        var session = TestScenarioHelper.superAdminSession();
        mockMvc.perform(get("/super-admin/dashboard").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/requests").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/wardens").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/students").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/owners").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/super-admin/hostels").session(session)).andExpect(status().isOk());
    }

    @Test
    void bookedStudentHomeAfterSignup() throws Exception {
        Student student = TestScenarioHelper.createStudent(appState, "blk", "Male");
        var building = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, building, wardenEmail);
        TestScenarioHelper.bookStudent(appState, student, building);

        var session = TestScenarioHelper.studentSession(student);
        mockMvc.perform(get("/student/home").session(session)).andExpect(status().isOk());
        assertTrue(appState.getStudentsForAdmin(wardenEmail).stream()
                .anyMatch(s -> student.getStudentId().equals(s.getStudentId())));
        mockMvc.perform(get("/blocked").session(session)).andExpect(redirectedUrl("/student/home"));
    }

    @Test
    void inboxAndStudentReviewPost() throws Exception {
        Student student = TestScenarioHelper.createStudent(appState, "inboxmvc", "Male");
        var building = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, building, wardenEmail);
        TestScenarioHelper.bookStudent(appState, student, building);

        mockMvc.perform(get("/student/inbox").session(TestScenarioHelper.studentSession(student)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/student/review-submit").session(TestScenarioHelper.studentSession(student))
                        .param("hostelId", building.getBuildingId())
                        .param("rating", "5")
                        .param("comment", "Excellent"))
                .andExpect(redirectedUrl("/student/home"));
    }
}
