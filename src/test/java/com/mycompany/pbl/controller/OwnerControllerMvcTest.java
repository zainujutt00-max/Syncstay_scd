package com.mycompany.pbl.controller;

import com.mycompany.pbl.Building;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OwnerControllerMvcTest {

    @Mock
    private AppStateService appState;

    @Mock
    private com.mycompany.pbl.service.OsmLocationService osmLocationService;

    @InjectMocks
    private OwnerController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        when(appState.getBuildings()).thenReturn(List.of(new Building("B1", "Block", "Boys", 2, 4, null)));
    }

    @Test
    void ownerPostActions() throws Exception {
        SessionUser owner = new SessionUser(UserRole.OWNER, "owner1", "Owner", "o@owner.com");
        when(appState.submitOwnerHostelRegistration(eq("owner1"), eq("New Hostel"), any(), eq("Lahore"), eq(25000.0), any()))
                .thenReturn(true);

        mockMvc.perform(post("/owner/hostels/add")
                        .sessionAttr(WebConfig.SESSION_USER, owner)
                        .param("buildingName", "New Hostel")
                        .param("location", "Lahore")
                        .param("floorRooms", "4")
                        .param("floorRooms", "3"))
                .andExpect(redirectedUrl("/owner/requests"));
    }
}
