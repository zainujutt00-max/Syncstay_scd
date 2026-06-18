package com.mycompany.pbl.webview.common;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewPartsTest {

    @Test
    void helpersAndFormatting() {
        assertEquals(" checked", ViewParts.checked(true));
        assertEquals("", ViewParts.checked(false));
        assertEquals(" selected", ViewParts.selected(true));
        assertTrue(ViewParts.activeClass("rooms", "rooms").contains("active"));
        assertEquals("88", ViewParts.formatDecimal(88.4, 0, 0));
        assertEquals("3.14", ViewParts.formatDecimal(3.14159, 1, 2));
        assertTrue(ViewParts.contains(List.of("Java"), "Java"));
        assertFalse(ViewParts.contains(List.of("Java"), "Python"));
        assertEquals(List.of("a"), ViewParts.stringList(List.of("a")));
        assertTrue(ViewParts.stringList("bad").isEmpty());
        assertFalse(ViewParts.skillCategory("teachSkills", List.of("Java"), "Coding", List.of("Java")).isBlank());
        assertFalse(ViewParts.adminTabs("rooms").isBlank());
        assertEquals("Java, Python", ViewParts.joinComma(List.of("Java", "Python")));
        assertEquals("", ViewParts.joinComma(List.of()));
    }
}
