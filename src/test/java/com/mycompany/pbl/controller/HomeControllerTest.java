package com.mycompany.pbl.controller;

import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    @Test
    void splashRedirectsWhenLoggedIn() throws Exception {
        String ownerEmail = TestScenarioHelper.createOwner(appState, "homeowner");
        mockMvc.perform(get("/splash").session(TestScenarioHelper.ownerSession(ownerEmail)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/owner/dashboard"));
        mockMvc.perform(get("/").session(TestScenarioHelper.ownerSession(ownerEmail)))
                .andExpect(redirectedUrl("/splash"));
    }

    @Test
    void splashRedirectsEachRoleDashboard() throws Exception {
        mockMvc.perform(get("/splash").session(TestScenarioHelper.superAdminSession()))
                .andExpect(redirectedUrl("/super-admin/dashboard"));

        var student = TestScenarioHelper.createStudent(appState, "splash", "Male");
        mockMvc.perform(get("/splash").session(TestScenarioHelper.studentSession(student)))
                .andExpect(redirectedUrl("/student/home"));

        String wardenEmail = TestScenarioHelper.createWarden(appState,
                TestScenarioHelper.createOwner(appState, "splashown"), "splashw", "Male");
        mockMvc.perform(get("/splash").session(TestScenarioHelper.wardenSession(wardenEmail)))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }
}
