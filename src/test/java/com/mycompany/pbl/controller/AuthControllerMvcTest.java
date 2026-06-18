package com.mycompany.pbl.controller;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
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

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthControllerMvcTest {

    @Mock
    private AppStateService appState;

    @InjectMocks
    private AuthController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void loginSignupLogout() throws Exception {
        when(appState.login(anyString(), anyString())).thenReturn(Optional.empty());
        mockMvc.perform(post("/login").param("email", "x@student.com").param("password", "bad"))
                .andExpect(redirectedUrl("/login"));

        when(appState.login("ali@student.com", "password"))
                .thenReturn(Optional.of(new SessionUser(UserRole.STUDENT, "ali", "Ali", "ali@student.com")));
        Student incomplete = new Student("ali", "password");
        incomplete.setProfileCompleted(false);
        when(appState.isBlocked("ali")).thenReturn(false);
        when(appState.getStudent("ali")).thenReturn(incomplete);
        mockMvc.perform(post("/login").param("email", "ali@student.com").param("password", "password"))
                .andExpect(redirectedUrl("/student/profile"));

        Student complete = new Student("ali", "password");
        complete.setProfileCompleted(true);
        when(appState.getStudent("ali")).thenReturn(complete);
        mockMvc.perform(post("/login").param("email", "ali@student.com").param("password", "password"))
                .andExpect(redirectedUrl("/student/home"));

        when(appState.login("owner@owner.com", "123456"))
                .thenReturn(Optional.of(new SessionUser(UserRole.OWNER, "owner@owner.com", "Owner", "owner@owner.com")));
        mockMvc.perform(post("/login").param("email", "owner@owner.com").param("password", "123456"))
                .andExpect(redirectedUrl("/owner/dashboard"));

        when(appState.signupStudent(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        mockMvc.perform(post("/signup")
                        .param("email", "new@student.com")
                        .param("password", "p")
                        .param("name", "N")
                        .param("gender", "Male"))
                .andExpect(redirectedUrl("/login"));

        when(appState.signupStudent(anyString(), anyString(), anyString(), anyString())).thenReturn(false);
        mockMvc.perform(post("/signup")
                        .param("email", "bad@student.com")
                        .param("password", "p")
                        .param("name", "N")
                        .param("gender", "Female"))
                .andExpect(redirectedUrl("/signup"));

        when(appState.signupOwner(anyString(), anyString(), anyString())).thenReturn(true);
        mockMvc.perform(post("/signup")
                        .param("email", "new@owner.com")
                        .param("password", "p")
                        .param("name", "Owner"))
                .andExpect(redirectedUrl("/login"));

        when(appState.signupAdmin(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        mockMvc.perform(post("/signup")
                        .param("email", "new@warden.com")
                        .param("password", "p")
                        .param("name", "Warden")
                        .param("gender", "Male"))
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/signup")
                        .param("email", "nogender@warden.com")
                        .param("password", "p")
                        .param("name", "No Gender Warden"))
                .andExpect(redirectedUrl("/signup"));

        mockMvc.perform(post("/signup")
                        .param("email", "invalid@test.com")
                        .param("password", "p")
                        .param("name", "X"))
                .andExpect(redirectedUrl("/signup"));

        mockMvc.perform(post("/signup")
                        .param("email", "x@student.com")
                        .param("password", "p")
                        .param("name", "X"))
                .andExpect(redirectedUrl("/signup"));

        when(appState.login("warden@warden.com", "p"))
                .thenReturn(Optional.of(new SessionUser(UserRole.WARDEN, "warden@warden.com", "W", "warden@warden.com")));
        mockMvc.perform(post("/login").param("email", "warden@warden.com").param("password", "p"))
                .andExpect(redirectedUrl("/admin/dashboard"));
    }
}
