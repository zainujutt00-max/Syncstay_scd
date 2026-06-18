package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RefactorFlowCoverageTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "reflow");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "refward");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void unifiedSignupByEmailSuffix() throws Exception {
        String studentEmail = "newstu" + System.nanoTime() + "@student.com";
        mockMvc.perform(post("/signup")
                        .param("email", studentEmail)
                        .param("password", "secret1")
                        .param("name", "New Student")
                        .param("gender", "Male"))
                .andExpect(redirectedUrl("/login"));
        assertNotNull(appState.findStudentByEmail(studentEmail));

        String owner = "newown" + System.nanoTime() + "@owner.com";
        mockMvc.perform(post("/signup")
                        .param("email", owner)
                        .param("password", "secret1")
                        .param("name", "New Owner"))
                .andExpect(redirectedUrl("/login"));
        assertNotNull(appState.getOwnerAccount(owner));

        String warden = "newward" + System.nanoTime() + "@warden.com";
        mockMvc.perform(post("/signup")
                        .param("email", warden)
                        .param("password", "secret1")
                        .param("name", "New Warden")
                        .param("gender", "Female"))
                .andExpect(redirectedUrl("/login"));
        assertEquals("Girls", appState.findAdminByEmail(warden).getHostelSide());
        assertTrue(appState.findAdminByEmail(warden).isApproved());

        String adminAlias = "admalias" + System.nanoTime() + "@admin.com";
        mockMvc.perform(post("/signup")
                        .param("email", adminAlias)
                        .param("password", "secret1")
                        .param("name", "Admin Alias")
                        .param("gender", "Male"))
                .andExpect(redirectedUrl("/login"));
        assertTrue(appState.findAdminByEmail(adminAlias).isApproved());

        mockMvc.perform(post("/signup")
                        .param("email", "bad@test.com")
                        .param("password", "x")
                        .param("name", "Bad"))
                .andExpect(redirectedUrl("/signup"));

        mockMvc.perform(post("/signup")
                        .param("email", "nogender@student.com")
                        .param("password", "x")
                        .param("name", "No Gender"))
                .andExpect(redirectedUrl("/signup"));

        assertFalse(appState.signupOwner(ownerEmail, "secret1", "Duplicate Owner"));
        assertFalse(appState.signupOwner("notowner@test.com", "secret1", "Bad Owner"));
        assertFalse(appState.signupStudent(studentEmail, "x", "Dup", "Male"));
    }

    @Test
    void ownerBuildingsListIncludesOwnedHostels() {
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        var buildings = appState.getBuildingsForOwner(ownerEmail);
        assertFalse(buildings.isEmpty());
        assertTrue(buildings.stream().anyMatch(b -> extra.getBuildingId().equals(b.getBuildingId())));
        assertTrue(appState.getBuildingsForOwner(null).isEmpty());
    }

    @Test
    void assignAdminToBuildingAssignsWarden() {
        Building girlsHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        girlsHostel.setAssignedAdminId(null);
        String femaleWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "femalew", "Female");
        assertTrue(appState.assignAdminToBuilding(girlsHostel.getBuildingId(), femaleWarden, "Girls"));
        assertEquals(femaleWarden, appState.getBuilding(girlsHostel.getBuildingId()).getAssignedAdminId());
        assertFalse(appState.assignAdminToBuilding("INVALID", wardenEmail, "Boys"));
    }

    @Test
    void legacyBlockAndUnblockServicePaths() {
        assertFalse(appState.isOwnerBlocked(ownerEmail));
        assertFalse(appState.isWardenBlocked(wardenEmail));
        assertFalse(appState.isBlocked("any"));

        assertTrue(appState.blockOwnerByAdmin(ownerEmail, "Test block"));
        assertTrue(appState.getOwnerAccount(ownerEmail).isAccountBlocked());
        assertFalse(appState.blockOwnerByAdmin(ownerEmail, "Again"));

        appState.submitOwnerUnblockRequest(ownerEmail, "Please unblock");
        assertTrue(appState.hasPendingUnblockRequest(ownerEmail));
        var ownerUnblocks = appState.getPendingOwnerUnblockRequestsForSuperAdmin();
        assertFalse(ownerUnblocks.isEmpty());
        String ownerReqId = ownerUnblocks.get(ownerUnblocks.size() - 1).getRequestId();
        appState.approveOwnerUnblockBySuperAdmin(ownerReqId);
        assertFalse(appState.getOwnerAccount(ownerEmail).isAccountBlocked());

        assertTrue(appState.blockOwnerByAdmin(ownerEmail, "Block again"));
        appState.submitOwnerUnblockRequest(ownerEmail, "Reject me");
        ownerUnblocks = appState.getPendingOwnerUnblockRequestsForSuperAdmin();
        ownerReqId = ownerUnblocks.get(ownerUnblocks.size() - 1).getRequestId();
        appState.rejectOwnerUnblockBySuperAdmin(ownerReqId);
        assertTrue(appState.getOwnerAccount(ownerEmail).isAccountBlocked());
        assertTrue(appState.unblockOwnerByAdmin(ownerEmail));

        String ownedWardenEmail = "owned" + System.nanoTime() + "@warden.com";
        assertTrue(appState.createWardenByOwner(ownerEmail, ownedWardenEmail, "123456", "Owned Warden"));
        assertTrue(appState.blockWardenByOwner(ownerEmail, ownedWardenEmail, "Misconduct"));
        assertTrue(appState.findAdminByEmail(ownedWardenEmail).isAccountBlocked());

        appState.submitWardenUnblockRequest(ownedWardenEmail, "Sorry");
        var wardenUnblocks = appState.getPendingUnblockRequestsForOwner(ownerEmail);
        assertFalse(wardenUnblocks.isEmpty());
        String wReqId = wardenUnblocks.get(wardenUnblocks.size() - 1).getRequestId();
        assertTrue(appState.ownerCanHandleUnblockRequest(ownerEmail, wReqId));
        appState.approveWardenUnblockByOwner(ownerEmail, wReqId);
        assertFalse(appState.findAdminByEmail(ownedWardenEmail).isAccountBlocked());

        assertTrue(appState.blockWardenByOwner(ownerEmail, ownedWardenEmail, "Again"));
        appState.submitWardenUnblockRequest(ownedWardenEmail, "Please");
        wardenUnblocks = appState.getPendingUnblockRequestsForOwner(ownerEmail);
        wReqId = wardenUnblocks.get(wardenUnblocks.size() - 1).getRequestId();
        appState.rejectWardenUnblockByOwner(ownerEmail, wReqId);
        assertTrue(appState.unblockWardenByOwner(ownerEmail, ownedWardenEmail));

        Student student = TestScenarioHelper.createStudent(appState, "blkstu", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        student = appState.getStudent(student.getStudentId());
        student.setAccountBlocked(true);
        student.setBlockReason("Left hostel");
        student.setAssignmentStatus("blocked");
        appState.saveStudent(student);

        assertEquals(wardenEmail, appState.resolveWardenForStudent(student.getStudentId()));
        appState.submitUnblockRequest(student.getStudentId(), "Please unblock");
        assertTrue(appState.hasPendingUnblockRequest(student.getStudentId()));
        var pending = appState.getPendingUnblockRequestsForWarden(wardenEmail);
        assertFalse(pending.isEmpty());
        UnblockRequest uReq = pending.get(pending.size() - 1);
        assertTrue(appState.wardenCanHandleUnblockRequest(wardenEmail, uReq.getRequestId()));
        appState.approveUnblock(uReq.getRequestId());
        assertFalse(appState.getStudent(student.getStudentId()).isAccountBlocked());

        Student rejStudent = TestScenarioHelper.createStudent(appState, "rejstu", "Male");
        TestScenarioHelper.bookStudent(appState, rejStudent, boysHostel);
        rejStudent = appState.getStudent(rejStudent.getStudentId());
        rejStudent.setAccountBlocked(true);
        appState.saveStudent(rejStudent);
        appState.submitUnblockRequest(rejStudent.getStudentId(), "Try again");
        pending = appState.getPendingUnblockRequestsForWarden(wardenEmail);
        String rejStudentId = rejStudent.getStudentId();
        uReq = pending.stream().filter(u -> rejStudentId.equals(u.getStudentId())).findFirst().orElseThrow();
        appState.rejectUnblock(uReq.getRequestId());
        appState.wardenUnblockStudent(wardenEmail, rejStudentId);
        assertFalse(appState.getStudent(rejStudentId).isAccountBlocked());
    }

    @Test
    void superAdminPagesAndOwnerHostelReject() throws Exception {
        mockMvc.perform(get("/super-admin/requests").session(TestScenarioHelper.superAdminSession()))
                .andExpect(status().isOk());

        var owner = TestScenarioHelper.ownerSession(ownerEmail);
        mockMvc.perform(get("/owner/requests").session(owner)).andExpect(status().isOk());

        assertTrue(appState.submitOwnerHostelRegistration(ownerEmail, "Reject Hostel", "Boys", "Multan", 20000.0, new int[]{1}));
        var reg = appState.getPendingOwnerHostelRequests();
        String regId = reg.get(reg.size() - 1).getRequestId();
        mockMvc.perform(post("/super-admin/owner-hostel/reject")
                        .session(TestScenarioHelper.superAdminSession())
                        .param("requestId", regId))
                .andExpect(redirectedUrl("/super-admin/requests"));

        String pendingWarden = "pend" + System.nanoTime() + "@warden.com";
        assertTrue(appState.signupAdmin(pendingWarden, "123456", "Pending W", "Male"));
        var pendingAdmin = appState.findAdminByEmail(pendingWarden);
        mockMvc.perform(post("/super-admin/admin/reject")
                        .session(TestScenarioHelper.superAdminSession())
                        .param("adminId", String.valueOf(pendingAdmin.getAdminId())))
                .andExpect(redirectedUrl("/super-admin/requests"));
        assertNotNull(appState.findAdminByEmail(pendingWarden));
    }

    @Test
    void blockedAndLocationEndpointsRedirectOrRespond() throws Exception {
        Student blockedStudent = TestScenarioHelper.createStudent(appState, "blkend", "Male");
        var building = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, building, wardenEmail);
        TestScenarioHelper.bookStudent(appState, blockedStudent, building);
        blockedStudent = appState.getStudent(blockedStudent.getStudentId());
        blockedStudent.setAccountBlocked(true);
        blockedStudent.setBlockReason("Test block");
        appState.saveStudent(blockedStudent);
        var blockedSession = TestScenarioHelper.studentSession(blockedStudent);

        mockMvc.perform(get("/blocked").session(blockedSession)).andExpect(status().isOk());
        mockMvc.perform(post("/blocked/review-submit").session(blockedSession)
                        .param("hostelId", boysHostel.getBuildingId())
                        .param("rating", "4")
                        .param("comment", "ok"))
                .andExpect(redirectedUrl("/blocked"));
        mockMvc.perform(post("/blocked/request").session(blockedSession).param("reason", "please"))
                .andExpect(redirectedUrl("/blocked"));

        mockMvc.perform(get("/api/location/search").param("q", "Lahore"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/location/reverse").param("lat", "31.5").param("lon", "74.3"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/logout").session(TestScenarioHelper.ownerSession(ownerEmail)))
                .andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/owner/register")).andExpect(redirectedUrl("/signup"));
    }
}
