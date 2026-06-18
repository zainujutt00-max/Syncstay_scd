package com.mycompany.pbl.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final AppStateService appState;

    public HomeController(AppStateService appState) {
        this.appState = appState;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/splash";
    }

    @GetMapping("/splash")
    public String splash(HttpSession session) {
        SessionUser user = session != null
                ? (SessionUser) session.getAttribute(WebConfig.SESSION_USER)
                : null;
        if (user != null) {
            return "redirect:" + dashboardFor(user);
        }
        return "splash";
    }

    @GetMapping("/favicon.ico")
    public ResponseEntity<Void> favicon() {
        return ResponseEntity.noContent().build();
    }

    private String dashboardFor(SessionUser user) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> "/super-admin/dashboard";
            case OWNER -> "/owner/dashboard";
            case ADMIN, WARDEN -> "/admin/dashboard";
            case STUDENT -> "/student/home";
        };
    }
}
