package com.mycompany.pbl.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class ThemeAdvice {

    public static final String THEME_COOKIE = "syncstayTheme";

    @ModelAttribute("darkMode")
    public boolean darkMode(@CookieValue(value = THEME_COOKIE, defaultValue = "dark") String theme) {
        return "dark".equalsIgnoreCase(theme);
    }

    @ModelAttribute("themeName")
    public String themeName(@CookieValue(value = THEME_COOKIE, defaultValue = "dark") String theme) {
        return "dark".equalsIgnoreCase(theme) ? "dark" : "light";
    }
}
