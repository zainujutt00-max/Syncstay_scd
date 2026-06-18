package com.mycompany.pbl.service;

import com.mycompany.pbl.model.OsmPlace;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OsmLocationServiceTest {

    @Autowired
    private OsmLocationService osmLocationService;

    @Test
    void searchRejectsShortQueries() {
        List<OsmPlace> results = osmLocationService.search("ab");
        assertTrue(results.isEmpty());
        assertTrue(osmLocationService.search(null).isEmpty());
    }

    @Test
    void searchAndReverseHandleNetworkGracefully() {
        List<OsmPlace> results = osmLocationService.search("Lahore Pakistan");
        assertNotNull(results);
        Optional<OsmPlace> reversed = osmLocationService.reverse(31.5204, 74.3587);
        assertNotNull(reversed);
    }
}
