package com.mycompany.pbl.utility;

import com.mycompany.pbl.Student;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class SkillProfileHelper {
    private SkillProfileHelper() {}

    public static List<String> parseList(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public static String joinList(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        return items.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(","));
    }

    public static List<String> mergeSelection(List<String> checked, String otherCsv) {
        Set<String> out = new LinkedHashSet<>();
        if (checked != null) {
            out.addAll(checked);
        }
        out.addAll(parseList(otherCsv));
        return new ArrayList<>(out);
    }

    public static void applyToStudent(Student student, List<String> teach, List<String> learn) {
        String teachCsv = joinList(teach);
        String learnCsv = joinList(learn);
        student.setSkillsToTeach(teachCsv);
        student.setSkillsToLearn(learnCsv);
        Set<String> combined = new LinkedHashSet<>();
        combined.addAll(teach);
        combined.addAll(learn);
        student.setSkills(joinList(new ArrayList<>(combined)));
    }

    public static void migrateLegacySkills(Student student) {
        if (student == null) {
            return;
        }
        boolean hasTeach = student.getSkillsToTeach() != null && !student.getSkillsToTeach().isBlank();
        boolean hasLearn = student.getSkillsToLearn() != null && !student.getSkillsToLearn().isBlank();
        if (hasTeach || hasLearn) {
            return;
        }
        if (student.getSkills() != null && !student.getSkills().isBlank()) {
            student.setSkillsToTeach(student.getSkills());
        }
    }

    public static boolean isChecked(List<String> selected, String skill) {
        return selected != null && selected.stream().anyMatch(s -> s.equalsIgnoreCase(skill));
    }

    public static String otherNotInCatalog(List<String> selected, List<String> catalog) {
        if (selected == null || selected.isEmpty()) {
            return "";
        }
        Set<String> known = new LinkedHashSet<>(catalog);
        List<String> custom = selected.stream()
                .filter(s -> known.stream().noneMatch(k -> k.equalsIgnoreCase(s)))
                .collect(Collectors.toList());
        return joinList(custom);
    }

    public static List<String> onlyInCatalog(List<String> selected, List<String> catalog) {
        if (selected == null) {
            return List.of();
        }
        return selected.stream()
                .filter(s -> catalog.stream().anyMatch(k -> k.equalsIgnoreCase(s)))
                .collect(Collectors.toList());
    }
}
