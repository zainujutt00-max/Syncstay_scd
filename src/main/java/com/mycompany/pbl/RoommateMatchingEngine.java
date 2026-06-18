package com.mycompany.pbl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoommateMatchingEngine {

    private static final double SLEEP_SCHEDULE_WEIGHT = 0.25;
    private static final double STUDY_HOURS_WEIGHT = 0.20;
    private static final double CLEANLINESS_WEIGHT = 0.20;
    private static final double NOISE_TOLERANCE_WEIGHT = 0.15;
    private static final double GUEST_POLICY_WEIGHT = 0.10;
    private static final double OTHER_FACTORS_WEIGHT = 0.10;

    public double calculateCompatibility(Student student1, Student student2) {
        double sleepScore = calculateSleepCompatibility(student1, student2);
        double studyScore = calculateStudyCompatibility(student1, student2);
        double cleanlinessScore = calculateCleanlinessCompatibility(student1, student2);
        double noiseScore = calculateNoiseCompatibility(student1, student2);
        double guestScore = calculateGuestPolicyCompatibility(student1, student2);
        double otherScore = calculateOtherFactorsCompatibility(student1, student2);

        double totalScore = (sleepScore * SLEEP_SCHEDULE_WEIGHT)
                + (studyScore * STUDY_HOURS_WEIGHT)
                + (cleanlinessScore * CLEANLINESS_WEIGHT)
                + (noiseScore * NOISE_TOLERANCE_WEIGHT)
                + (guestScore * GUEST_POLICY_WEIGHT)
                + (otherScore * OTHER_FACTORS_WEIGHT);

        return Math.round(totalScore * 100.0) / 100.0;
    }

    private double calculateSleepCompatibility(Student s1, Student s2) {
        if (s1.getSleepSchedule() == null || s2.getSleepSchedule() == null) {
            return 50.0;
        }

        if (s1.getSleepSchedule().equals(s2.getSleepSchedule())) {
            return 100.0;
        } else if (s1.getSleepSchedule().equals("flexible") || s2.getSleepSchedule().equals("flexible")) {
            return 75.0;
        } else {
            return 30.0;
        }
    }

    private double calculateStudyCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getStudyHoursPerDay() - s2.getStudyHoursPerDay());

        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 80.0;
        } else if (diff <= 4) {
            return 60.0;
        } else {
            return 40.0;
        }
    }

    private double calculateCleanlinessCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getCleanlinessLevel() - s2.getCleanlinessLevel());

        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 85.0;
        } else if (diff <= 4) {
            return 60.0;
        } else {
            return 30.0;
        }
    }

    private double calculateNoiseCompatibility(Student s1, Student s2) {
        int diff = Math.abs(s1.getNoiseTolerance() - s2.getNoiseTolerance());

        if (diff == 0) {
            return 100.0;
        } else if (diff <= 2) {
            return 80.0;
        } else if (diff <= 4) {
            return 55.0;
        } else {
            return 35.0;
        }
    }

    private double calculateGuestPolicyCompatibility(Student s1, Student s2) {
        Map<String, Integer> guestLevels = new HashMap<>();
        guestLevels.put("never", 0);
        guestLevels.put("rarely", 1);
        guestLevels.put("sometimes", 2);
        guestLevels.put("often", 3);

        int level1 = guestLevels.getOrDefault(s1.getGuestPolicy(), 2);
        int level2 = guestLevels.getOrDefault(s2.getGuestPolicy(), 2);
        int diff = Math.abs(level1 - level2);

        if (diff == 0) {
            return 100.0;
        } else if (diff == 1) {
            return 70.0;
        } else {
            return 40.0;
        }
    }

    private double calculateOtherFactorsCompatibility(Student s1, Student s2) {
        double score = 100.0;

        if (s1.isSmoker() != s2.isSmoker()) {
            score -= 50.0;
        }

        if (s1.isDrinker() != s2.isDrinker()) {
            score -= 25.0;
        }

        if (s1.getCulturalPreference() != null && s2.getCulturalPreference() != null) {
            if ("same".equals(s1.getCulturalPreference()) && !s1.getDepartment().equals(s2.getDepartment())) {
                score -= 15.0;
            }
        }

        return Math.max(score, 0.0);
    }

    public List<StudentMatch> findBestMatches(Student targetStudent, List<Student> candidates, int topN) {
        List<StudentMatch> matches = new ArrayList<>();
        String targetGender = targetStudent.getGender();

        for (Student candidate : candidates) {
            if (candidate.getStudentId().equals(targetStudent.getStudentId())
                    || candidate.getAssignedRoomId() != null
                    || targetGender == null
                    || candidate.getGender() == null
                    || !candidate.getGender().equals(targetGender)) {
                continue;
            }

            double compatibility = calculateCompatibility(targetStudent, candidate);
            matches.add(new StudentMatch(candidate, compatibility));
        }

        matches.sort((m1, m2) -> Double.compare(m2.getCompatibilityScore(), m1.getCompatibilityScore()));

        return matches.subList(0, Math.min(topN, matches.size()));
    }

    public static class StudentMatch {
        private Student student;
        private double compatibilityScore;

        public StudentMatch(Student student, double compatibilityScore) {
            this.student = student;
            this.compatibilityScore = compatibilityScore;
        }

        public Student getStudent() {
            return student;
        }

        public double getCompatibilityScore() {
            return compatibilityScore;
        }

        @Override
        public String toString() {
            return String.format("%s - %.2f%% compatible",
                    student.getName(), compatibilityScore);
        }
    }
}
