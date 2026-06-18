package com.mycompany.pbl.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class HostelLayoutUtilsTest {

    @Test
    void parseLayoutSkipsInvalidSegments() {
        assertEquals(List.of(3, 5), HostelLayoutUtils.parseLayout("3,abc,5"));
    }

    @Test
    void toLayoutFromArray() {
        assertEquals("2,4,3", HostelLayoutUtils.toLayout(new int[] {2, 4, 3}));
    }

    @Test
    void toLayoutFromEmptyListReturnsBlank() {
        assertEquals("", HostelLayoutUtils.toLayout(List.<Integer>of()));
        assertEquals("", HostelLayoutUtils.toLayout((List<Integer>) null));
    }

    @Test
    void describeLayoutEmptyReturnsDash() {
        assertEquals("—", HostelLayoutUtils.describeLayout(""));
        assertEquals("—", HostelLayoutUtils.describeLayout("bad,data"));
    }

    @Test
    void parseFloorRoomsNullReturnsEmpty() {
        assertTrue(HostelLayoutUtils.parseFloorRooms(null).isEmpty());
    }
}
