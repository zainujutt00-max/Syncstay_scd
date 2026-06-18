package com.mycompany.pbl.controller;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.SessionUser;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StudentControllerMvcTest {

    @Mock
    private AppStateService appState;

    @Mock
    private com.mycompany.pbl.service.OsmLocationService osmLocationService;

    @InjectMocks
    private StudentController controller;

    private MockMvc mockMvc;
    private Student student;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        student = new Student("stu1", "pass");
        student.setEmail("stu1@student.com");
        student.setName("Test Student");
        student.setProfileCompleted(true);
        session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.STUDENT, "stu1", "Test Student", "stu1@student.com"));
    }

    @Test
    void allGetMappings() throws Exception {
        when(appState.isBlocked("stu1")).thenReturn(false);
        when(appState.getStudent("stu1")).thenReturn(student);
        when(appState.getBookingStatus("stu1")).thenReturn(BookingStatus.NONE);
        when(appState.isStudentBooked("stu1")).thenReturn(false);
        when(appState.getHostelsForStudent(student)).thenReturn(List.of());
        when(appState.getPendingStudentHostelJoin("stu1")).thenReturn(Optional.empty());
        when(appState.getRecommendedRooms("stu1")).thenReturn(List.of());
        when(appState.getSuggestedRoommates("stu1")).thenReturn(List.of());
        when(appState.getIncomingRoommateRequests("stu1")).thenReturn(List.of());
        when(appState.getSentRoommateRequests("stu1")).thenReturn(List.of());
        when(appState.getSkillPeers("stu1")).thenReturn(List.of());
        when(appState.getIncomingSkillRequests("stu1")).thenReturn(List.of());
        when(appState.getSentSkillRequests("stu1")).thenReturn(List.of());
        when(appState.getNotificationsFor(eq("stu1"), eq(UserRole.STUDENT))).thenReturn(List.of());

        mockMvc.perform(get("/student/home").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/rooms").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/roommates").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/skills").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/notifications").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/student/profile").session(session)).andExpect(status().isOk());

        student.setAssignedRoomId("R1");
        when(appState.getRoom("R1")).thenReturn(new Room("R1", "A", 1, "101", 2));
        mockMvc.perform(get("/student/home").session(session)).andExpect(status().isOk());
    }

    @Test
    void guardRedirects() throws Exception {
        mockMvc.perform(get("/student/home")).andExpect(redirectedUrl("/login"));
        when(appState.getStudent("stu1")).thenReturn(student);
        when(appState.getBookingStatus("stu1")).thenReturn(BookingStatus.NONE);
        when(appState.isStudentBooked("stu1")).thenReturn(false);
        when(appState.getHostelsForStudent(student)).thenReturn(List.of());
        when(appState.getPendingStudentHostelJoin("stu1")).thenReturn(Optional.empty());
        mockMvc.perform(get("/student/home").session(session)).andExpect(status().isOk());
    }

    @Test
    void allPostMappings() throws Exception {
        when(appState.getStudent("stu1")).thenReturn(student);
        when(appState.sendStudentHostelRequest(anyString(), anyString())).thenReturn(true, false);
        when(appState.sendRoommateRequest(anyString(), anyString())).thenReturn(true, false);
        when(appState.sendSkillRequest(anyString(), anyString(), anyString(), any())).thenReturn(true, false);

        mockMvc.perform(post("/student/profile").session(session)
                        .param("name", "New")
                        .param("preferredLocation", "Lahore"))
                .andExpect(redirectedUrl("/student/home"));
        mockMvc.perform(post("/student/hostel-request").session(session).param("buildingId", "B1"))
                .andExpect(redirectedUrl("/student/home"));
        mockMvc.perform(post("/student/hostel-cancel").session(session).param("requestId", "J1"))
                .andExpect(redirectedUrl("/student/home"));
        mockMvc.perform(post("/student/roommate-request").session(session).param("receiverId", "stu2"))
                .andExpect(redirectedUrl("/student/roommates"));
        mockMvc.perform(post("/student/roommate-cancel").session(session).param("receiverId", "stu2"))
                .andExpect(redirectedUrl("/student/roommates"));

        RoommateRequest rr = new RoommateRequest("other", "stu1", "Other", 90);
        when(appState.getIncomingRoommateRequests("stu1")).thenReturn(List.of(rr));
        mockMvc.perform(post("/student/roommate-accept").session(session).param("senderId", "other"))
                .andExpect(redirectedUrl("/student/roommates"));
        mockMvc.perform(post("/student/roommate-decline").session(session).param("senderId", "other"))
                .andExpect(redirectedUrl("/student/roommates"));

        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", "stu2").param("mode", "TEACH").param("skillName", "Java"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", "stu2").param("mode", "BAD").param("skillName", "Java"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", "stu2").param("mode", "LEARN"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/skill-request").session(session)
                        .param("receiverId", "stu2").param("mode", "TEACH").param("otherSkill", "Chess"))
                .andExpect(redirectedUrl("/student/skills"));

        mockMvc.perform(post("/student/skill-accept").session(session).param("requestId", "S1"))
                .andExpect(redirectedUrl("/student/skills"));
        mockMvc.perform(post("/student/accept-room").session(session))
                .andExpect(redirectedUrl("/student/rooms?view=payment"));
        mockMvc.perform(post("/student/payment").session(session)
                        .param("amount", "50")
                        .param("feeMonth", "2026-06"))
                .andExpect(redirectedUrl("/student/rooms?view=payment"));
    }
}
