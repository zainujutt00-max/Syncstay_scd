package com.mycompany.pbl;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoommateMatchingEngineTest {

    private final RoommateMatchingEngine engine = new RoommateMatchingEngine();

    private Student profiledStudent(String id, String gender) {
        Student s = new Student(id, "pass");
        s.setGender(gender);
        s.setName(id);
        s.setSleepSchedule("early_bird");
        s.setStudyHoursPerDay(6);
        s.setCleanlinessLevel(7);
        s.setNoiseTolerance(5);
        s.setGuestPolicy("rarely");
        s.setSmoker(false);
        s.setDrinker(false);
        s.setCulturalPreference("no_preference");
        s.setProfileCompleted(true);
        return s;
    }

    @Test
    void calculateCompatibilityPerfectMatch() {
        Student a = profiledStudent("a", "male");
        Student b = profiledStudent("b", "male");
        double score = engine.calculateCompatibility(a, b);
        assertTrue(score >= 95.0);
    }

    @Test
    void calculateCompatibilityWithMismatches() {
        Student a = profiledStudent("a", "male");
        Student b = profiledStudent("b", "male");
        b.setSleepSchedule("night_owl");
        b.setSmoker(true);
        b.setStudyHoursPerDay(0);
        double score = engine.calculateCompatibility(a, b);
        assertTrue(score > 0 && score < 95.0);
    }

    @Test
    void departmentChangeDoesNotAffectCompatibility() {
        Student a = profiledStudent("a", "male");
        Student b = profiledStudent("b", "male");
        a.setDepartment("Computer Science");
        b.setDepartment("Electrical Engineering");
        double before = engine.calculateCompatibility(a, b);
        b.setDepartment("Business Administration");
        double after = engine.calculateCompatibility(a, b);
        assertEquals(before, after, 0.001);
    }

    @Test
    void findBestMatchesIgnoresDepartmentDifference() {
        Student target = profiledStudent("target", "female");
        Student sameGender = profiledStudent("g1", "female");
        Student otherGender = profiledStudent("g2", "male");
        Student assigned = profiledStudent("g3", "female");
        assigned.setAssignedRoomId("R1");

        List<RoommateMatchingEngine.StudentMatch> matches =
                engine.findBestMatches(target, List.of(sameGender, otherGender, assigned, target), 5);

        assertEquals(1, matches.size());
        assertEquals("g1", matches.get(0).getStudent().getStudentId());
    }

    @Test
    void studentMatchToStringContainsName() {
        Student s = profiledStudent("x", "male");
        RoommateMatchingEngine.StudentMatch match = new RoommateMatchingEngine.StudentMatch(s, 88.5);
        assertTrue(match.toString().contains("x"));
        assertEquals(88.5, match.getCompatibilityScore());
        assertSame(s, match.getStudent());
    }

    @Test
    void compatibilityBranches() {
        Student a = profiledStudent("a", "male");
        Student b = profiledStudent("b", "male");
        a.setSleepSchedule(null);
        assertTrue(engine.calculateCompatibility(a, b) > 0);

        a = profiledStudent("a2", "male");
        b = profiledStudent("b2", "male");
        b.setSleepSchedule("flexible");
        assertTrue(engine.calculateCompatibility(a, b) >= 70);

        a = profiledStudent("a3", "male");
        b = profiledStudent("b3", "male");
        b.setStudyHoursPerDay(10);
        b.setCleanlinessLevel(2);
        b.setNoiseTolerance(1);
        b.setGuestPolicy("often");
        b.setDrinker(true);
        b.setCulturalPreference("same");
        a.setCulturalPreference("different");
        assertTrue(engine.calculateCompatibility(a, b) < 80);
    }

    @Test
    void findBestMatchesHandlesNullGenderAndTopN() {
        Student target = profiledStudent("t", null);
        Student c1 = profiledStudent("c1", "male");
        List<RoommateMatchingEngine.StudentMatch> empty =
                engine.findBestMatches(target, List.of(c1), 5);
        assertTrue(empty.isEmpty());

        target.setGender("male");
        List<RoommateMatchingEngine.StudentMatch> many =
                engine.findBestMatches(target, List.of(c1, profiledStudent("c2", "male")), 10);
        assertEquals(2, many.size());
    }
}
