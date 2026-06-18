package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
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
class OwnerInboxMvcFullTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "ownfull");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "wardfull");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void ownerHostelAddAndViewRequests() throws Exception {
        var owner = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(post("/owner/hostels/add").session(owner)
                        .param("buildingName", "New Block")
                        .param("hostelSide", "Boys")
                        .param("location", "Islamabad")
                        .param("numFloors", "1")
                        .param("floorRooms", "3"))
                .andExpect(redirectedUrl("/owner/requests"));
        mockMvc.perform(get("/owner/requests").session(owner)).andExpect(status().isOk());
    }

    @Test
    void assignAdminToBuildingViaService() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        extra.setAssignedAdminId(null);
        String newWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "reqw", "Female");
        assertTrue(appState.assignAdminToBuilding(extra.getBuildingId(), newWarden, "Girls"));
    }

    @Test
    void inboxAllPostEndpoints() throws Exception {
        Student one = TestScenarioHelper.createStudent(appState, "in1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "in2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);

        appState.sendRoommateRequest(one.getStudentId(), two.getStudentId());
        var session = TestScenarioHelper.studentSession(two);
        mockMvc.perform(get("/student/inbox").session(session).param("tab", "sent").param("filter", "all"))
                .andExpect(status().isOk());

        for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
            mockMvc.perform(post("/student/inbox/roommate/accept").session(session)
                            .param("senderId", r.getSenderId()))
                    .andExpect(status().is3xxRedirection());
            break;
        }

        appState.sendSkillRequest(one.getStudentId(), two.getStudentId(), "Rust", SkillRequest.Mode.TEACH);
        for (SkillRequest s : appState.getIncomingSkillRequests(two.getStudentId())) {
            mockMvc.perform(post("/student/inbox/skill/accept").session(session)
                            .param("requestId", s.getRequestId()))
                    .andExpect(status().is3xxRedirection());
            break;
        }
    }

    @Test
    void unifiedSignupPost() throws Exception {
        String email = "newown" + System.nanoTime() + "@owner.com";
        mockMvc.perform(post("/signup")
                        .param("email", email)
                        .param("password", "123456")
                        .param("name", "New Owner"))
                .andExpect(redirectedUrl("/login"));
    }
}
