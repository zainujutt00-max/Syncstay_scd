package com.mycompany.pbl.utility;

import java.util.Arrays;
import java.util.List;

public final class DepartmentCatalog {

    private static final String[] DEPARTMENTS = {
            "Computer Science",
            "Software Engineering",
            "Information Technology",
            "Electrical Engineering",
            "Mechanical Engineering",
            "Civil Engineering",
            "Business Administration",
            "Accounting & Finance",
            "Mathematics",
            "Physics",
            "Chemistry",
            "Biology",
            "Psychology",
            "Law",
            "Media & Communication",
            "Architecture",
            "Other"
    };

    private DepartmentCatalog() {}

    public static List<String> all() {
        return Arrays.asList(DEPARTMENTS);
    }
}
