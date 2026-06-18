package com.mycompany.pbl.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class HostelLayoutUtils {
    private HostelLayoutUtils() {
    }

    public static List<Integer> parseFloorRooms(int[] floorRooms) {
        List<Integer> list = new ArrayList<>();
        if (floorRooms == null) {
            return list;
        }
        for (int count : floorRooms) {
            if (count > 0) {
                list.add(count);
            }
        }
        return list;
    }

    public static List<Integer> parseLayout(String layout) {
        List<Integer> list = new ArrayList<>();
        if (layout == null || layout.isBlank()) {
            return list;
        }
        for (String part : layout.split(",")) {
            try {
                int n = Integer.parseInt(part.trim());
                if (n > 0) {
                    list.add(n);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return list;
    }

    public static String toLayout(int[] floorRooms) {
        return parseFloorRooms(floorRooms).stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }

    public static String toLayout(List<Integer> counts) {
        if (counts == null || counts.isEmpty()) {
            return "";
        }
        return counts.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public static int maxRoomsPerFloor(List<Integer> counts) {
        return counts.stream().mapToInt(Integer::intValue).max().orElse(1);
    }

    public static String describeLayout(String layout) {
        List<Integer> counts = parseLayout(layout);
        if (counts.isEmpty()) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < counts.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("F").append(i + 1).append(": ").append(counts.get(i)).append(" rooms");
        }
        return sb.toString();
    }
}
