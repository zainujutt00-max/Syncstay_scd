package com.mycompany.pbl.utility;

import com.mycompany.pbl.Student;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkillProfileHelperTest {

    @Test
    void parseAndJoinList() {
        assertEquals(List.of("Java", "Python"), SkillProfileHelper.parseList("Java, Python"));
        assertTrue(SkillProfileHelper.parseList("").isEmpty());
        assertEquals("Java,Python", SkillProfileHelper.joinList(List.of("Java", " Python ")));
    }

    @Test
    void mergeSelectionDedupes() {
        List<String> merged = SkillProfileHelper.mergeSelection(List.of("Java"), "Java, Chess");
        assertEquals(List.of("Java", "Chess"), merged);
    }

    @Test
    void applyToStudentSetsCombinedSkills() {
        Student student = new Student("s1", "p");
        SkillProfileHelper.applyToStudent(student, List.of("Java"), List.of("Python"));
        assertEquals("Java", student.getSkillsToTeach());
        assertEquals("Python", student.getSkillsToLearn());
        assertTrue(student.getSkills().contains("Java"));
        assertTrue(student.getSkills().contains("Python"));
    }

    @Test
    void migrateLegacySkillsCopiesOldField() {
        Student student = new Student("s1", "p");
        student.setSkills("C++, Sports");
        SkillProfileHelper.migrateLegacySkills(student);
        assertEquals("C++, Sports", student.getSkillsToTeach());
    }

    @Test
    void catalogHelpers() {
        List<String> catalog = SkillCatalog.allPredefined();
        assertTrue(catalog.size() > 20);
        assertTrue(SkillProfileHelper.isChecked(List.of("Java"), "java"));
        assertEquals("Custom", SkillProfileHelper.otherNotInCatalog(List.of("Custom", "Java"), catalog));
        assertEquals(List.of("Java"), SkillProfileHelper.onlyInCatalog(List.of("Custom", "Java"), catalog));
    }
}
