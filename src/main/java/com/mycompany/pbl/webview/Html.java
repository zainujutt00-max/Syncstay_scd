package com.mycompany.pbl.webview;

import java.util.Map;
import java.util.Objects;

public final class Html {
    private Html() {
    }

    public static String esc(Object value) {
        if (value == null) {
            return "";
        }
        String s = String.valueOf(value);
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    public static String str(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String s = String.valueOf(value);
        return s.isBlank() ? fallback : s;
    }

    public static String ifPresent(Object value, String prefix, String suffix) {
        if (value == null || String.valueOf(value).isBlank()) {
            return "";
        }
        return prefix + esc(value) + suffix;
    }

    public static boolean isEmpty(Object listObj) {
        if (listObj instanceof java.util.Collection<?> c) {
            return c.isEmpty();
        }
        return listObj == null;
    }

    @SuppressWarnings("unchecked")
    public static <T> T model(Map<String, ?> model, String key) {
        return (T) model.get(key);
    }

    public static String themeName(Map<String, ?> model) {
        Object t = model.get("themeName");
        return t != null ? String.valueOf(t) : "dark";
    }

    public static boolean darkMode(Map<String, ?> model) {
        Object d = model.get("darkMode");
        if (d instanceof Boolean b) {
            return b;
        }
        return !"light".equalsIgnoreCase(themeName(model));
    }

    public static int mapCount(Map<String, ?> map, String ownerId) {
        if (map == null || ownerId == null) {
            return 0;
        }
        Object v = map.get(ownerId);
        if (v instanceof Number n) {
            return n.intValue();
        }
        return 0;
    }
}
