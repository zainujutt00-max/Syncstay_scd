package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AdminControllerMvcTest {

    @Mock
    private AppStateService appState;

    @InjectMocks
    private AdminController controller;

    private MockMvc mockMvc;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.ADMIN, "boysadmin", "Boys Admin", "boysadmin@admin.com"));

        Building b = new Building("B1", "Block", "Boys", 2, 4, "boysadmin");
        Student s = new Student("stu1", "pass");
        s.setName("Ali");
        s.setAssignedRoomId("R1");
        s.setHostelFeeDue(100);

        when(appState.getBuildingsForAdmin("boysadmin")).thenReturn(List.of(b));
        when(appState.getHostelsAvailableForWardenRequest("boysadmin")).thenReturn(List.of());
        when(appState.getPendingWardenHostelRequestsForWarden("boysadmin")).thenReturn(List.of());
        when(appState.getPendingStudentJoinRequests("boysadmin")).thenReturn(
                List.of(new HostelJoinRequest("B1", "stu1", "boysadmin", "Boys", false)));
        when(appState.getStudentsForAdmin("boysadmin")).thenReturn(List.of(s));
        when(appState.getStudent("stu1")).thenReturn(s);
        when(appState.getRoommateRequestsForAdmin("boysadmin")).thenReturn(List.of());
        when(appState.getBookedStudentsAwaitingRoom("boysadmin")).thenReturn(List.of(s));
        when(appState.getRoomsForAdmin("boysadmin")).thenReturn(List.of(new Room("R1", "A", 1, "101", 2)));
        when(appState.getPendingUnblockRequests()).thenReturn(List.of(new UnblockRequest("stu1", "Please")));
        when(appState.getWardenHostelPaymentHistory(anyString())).thenReturn(List.of());
        when(appState.getStudentRoomPaymentHistory(anyString())).thenReturn(List.of());
        when(appState.hasStudentRoomPaymentForMonth(anyString(), anyString())).thenReturn(false);
        when(appState.hasWardenHostelPaymentForMonth(anyString(), anyString(), anyString())).thenReturn(false);
        when(appState.recordPayment(anyString(), anyDouble(), anyString(), anyString())).thenReturn(true);
        when(appState.makeWardenHostelPayment(anyString(), anyString(), anyDouble(), anyString(), anyString())).thenReturn(true);
    }

    @Test
    void allGetMappings() throws Exception {
        mockMvc.perform(get("/admin/dashboard").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/requests").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/payments").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/rooms").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/hostel-requests").session(session)).andExpect(status().isOk());
    }

    @Test
    void allPostMappings() throws Exception {
        when(appState.adminOwnsRoom("boysadmin", "R1")).thenReturn(true, false);
        when(appState.assignRoom(anyString(), anyString())).thenReturn(true, false);
        when(appState.removeStudentFromHostel("boysadmin", "stu1")).thenReturn(true, false);
        when(appState.blockStudentByWarden("boysadmin", "stu1")).thenReturn(true, false);
        when(appState.wardenUnblockStudent("boysadmin", "stu1")).thenReturn(true);

        when(appState.sendWardenHostelRequest("boysadmin", "B1")).thenReturn(true, false);
        mockMvc.perform(post("/admin/hostel-request").session(session).param("buildingId", "B1"))
                .andExpect(redirectedUrl("/admin/hostel-requests"));

        mockMvc.perform(post("/admin/approve-join").session(session).param("requestId", "J1"))
                .andExpect(redirectedUrl("/admin/requests"));
        mockMvc.perform(post("/admin/assign-room").session(session)
                        .param("studentId", "stu1").param("roomId", "R1"))
                .andExpect(redirectedUrl("/admin/rooms"));
        mockMvc.perform(post("/admin/assign-room").session(session)
                        .param("studentId", "stu1").param("roomId", "R1").param("returnTo", "students"))
                .andExpect(redirectedUrl("/admin/students"));
        mockMvc.perform(post("/admin/remove-student").session(session).param("studentId", "stu1"))
                .andExpect(redirectedUrl("/admin/students"));
        mockMvc.perform(post("/admin/block-student").session(session).param("studentId", "stu1"))
                .andExpect(redirectedUrl("/admin/students"));
        mockMvc.perform(post("/admin/unblock-student").session(session).param("studentId", "stu1"))
                .andExpect(redirectedUrl("/admin/students"));
        mockMvc.perform(post("/admin/resolve-payment").session(session)
                        .param("studentId", "stu1").param("amount", "50").param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));
        mockMvc.perform(post("/admin/resolve-payment").session(session)
                        .param("studentId", "unknown").param("amount", "10").param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));

        Student broke = new Student("stu1", "pass");
        when(appState.getStudentsForAdmin("boysadmin")).thenReturn(List.of(broke));
        when(appState.getStudent("stu1")).thenReturn(broke);
        mockMvc.perform(post("/admin/resolve-payment").session(session)
                        .param("studentId", "stu1").param("amount", "0").param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));

        Student rich = new Student("stu1", "pass");
        rich.setHostelFeeDue(10);
        when(appState.getStudentsForAdmin("boysadmin")).thenReturn(List.of(rich));
        when(appState.getStudent("stu1")).thenReturn(rich);
        mockMvc.perform(post("/admin/resolve-payment").session(session)
                        .param("studentId", "stu1").param("amount", "100").param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/admin/payments"));
    }
}
