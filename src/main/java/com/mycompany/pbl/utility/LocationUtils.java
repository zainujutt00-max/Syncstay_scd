package com.mycompany.pbl.utility;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

public final class LocationUtils {
    public static final String DEFAULT_PREFERRED = "Main Campus";
    private static final Pattern COORDINATES = Pattern.compile(
            "^\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*$");

    private LocationUtils() {}

    public static boolean hasRequiredLocation(String preferredLocation) {
        if (preferredLocation == null || preferredLocation.isBlank()) {
            return false;
        }
        return !DEFAULT_PREFERRED.equalsIgnoreCase(preferredLocation.trim());
    }

    public static boolean shouldFilterByLocation(String preferredLocation) {
        return hasRequiredLocation(preferredLocation);
    }

    public static boolean looksLikeCoordinates(String value) {
        return value != null && COORDINATES.matcher(value.trim()).matches();
    }

    public static double[] parseCoordinates(String value) {
        if (!looksLikeCoordinates(value)) {
            return null;
        }
        var matcher = COORDINATES.matcher(value.trim());
        if (!matcher.matches()) {
            return null;
        }
        return new double[] {Double.parseDouble(matcher.group(1)), Double.parseDouble(matcher.group(2))};
    }

    public static boolean locationsMatch(String studentPreferred, String buildingLocation) {
        if (!hasRequiredLocation(studentPreferred)) {
            return false;
        }
        if (buildingLocation == null || buildingLocation.isBlank()) {
            return false;
        }
        String student = normalize(studentPreferred);
        String building = normalize(buildingLocation);
        if (building.contains(student) || student.contains(building)) {
            return true;
        }
        Set<String> studentTokens = significantTokens(student);
        Set<String> buildingTokens = significantTokens(building);
        for (String left : studentTokens) {
            for (String right : buildingTokens) {
                if (left.equals(right) || left.contains(right) || right.contains(left)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String normalize(String value) {
        return value.toLowerCase().trim();
    }

    private static Set<String> significantTokens(String value) {
        Set<String> tokens = new LinkedHashSet<>();
        if (value == null || value.isBlank()) {
            return tokens;
        }
        for (String part : value.split("[,;|/]+")) {
            for (String word : part.trim().split("\\s+")) {
                String token = word.trim().toLowerCase();
                if (token.length() >= 3 && !token.matches("[\\d.+-]+")) {
                    tokens.add(token);
                }
            }
        }
        return tokens;
    }
}
