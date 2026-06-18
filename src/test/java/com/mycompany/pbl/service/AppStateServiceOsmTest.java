package com.mycompany.pbl.service;

import com.mycompany.pbl.model.OsmPlace;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.when;

@SpringBootTest
class AppStateServiceOsmTest {

    @Autowired
    private AppStateService appState;

    @MockBean
    private OsmLocationService osmLocationService;

    @Test
    void normalizeLocationUsesReverseGeocode() {
        when(osmLocationService.reverse(anyDouble(), anyDouble()))
                .thenReturn(Optional.of(new OsmPlace("Lahore, Pakistan", 31.5204, 74.3587)));
        assertEquals("Lahore, Pakistan", appState.normalizeLocation("31.5204, 74.3587"));
        assertEquals("Raw", appState.normalizeLocation("Raw"));
    }
}
