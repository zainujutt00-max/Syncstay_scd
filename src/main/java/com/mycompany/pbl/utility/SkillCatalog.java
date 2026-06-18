package com.mycompany.pbl.utility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SkillCatalog {
    public static final String[] SPORTS = {
            "Cricket", "Football", "Basketball", "Badminton", "Table Tennis", "Swimming", "Gym/Fitness", "Volleyball"
    };
    public static final String[] GAMING = {
            "PC Gaming", "Mobile Gaming", "Console Gaming", "Chess", "PUBG", "FIFA", "Valorant", "Minecraft"
    };
    public static final String[] CODING = {
            "Java", "Python", "C++", "C#", "Web Development", "Android", "Data Science", "Machine Learning"
    };
    public static final String[] DESIGN = {
            "UI/UX Design", "Graphic Design", "Video Editing", "3D Modeling", "Photography", "Illustration", "Animation", "Canva"
    };

    private SkillCatalog() {}

    public static List<String> allPredefined() {
        Set<String> all = new LinkedHashSet<>();
        all.addAll(Arrays.asList(SPORTS));
        all.addAll(Arrays.asList(GAMING));
        all.addAll(Arrays.asList(CODING));
        all.addAll(Arrays.asList(DESIGN));
        return new ArrayList<>(all);
    }
}
