package com.mycompany.pbl.controller;

import java.net.URI;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;

import com.mycompany.pbl.config.ThemeAdvice;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ThemeController {

    @GetMapping("/theme/toggle")
    public String toggleTheme(@CookieValue(value = ThemeAdvice.THEME_COOKIE, defaultValue = "dark") String current,
                              HttpServletRequest request,
                              HttpServletResponse response) {
        String next = "dark".equalsIgnoreCase(current) ? "light" : "dark";
        Cookie cookie = new Cookie(ThemeAdvice.THEME_COOKIE, next);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 365);
        response.addCookie(cookie);

        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                URI uri = URI.create(referer);
                if (uri.getPath() != null && !uri.getPath().startsWith("/theme/")) {
                    return "redirect:" + uri.getPath()
                            + (uri.getQuery() != null ? "?" + uri.getQuery() : "");
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return "redirect:/login";
    }
}
