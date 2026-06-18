package com.mycompany.pbl.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {
    private final AppStateService appState;

    public AuthController(AppStateService appState) {
        this.appState = appState;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("appName", "SyncStay");
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, RedirectAttributes redirect) {
        Optional<SessionUser> user = appState.login(email, password);
        if (user.isEmpty()) {
            redirect.addFlashAttribute("error", "Invalid email or password.");
            return "redirect:/login";
        }
        SessionUser su = user.get();
        if (su.getRole() == UserRole.WARDEN && "__PENDING__".equals(su.getUserId())) {
            return "redirect:/admin/pending-approval";
        }
        session.setAttribute(WebConfig.SESSION_USER, su);
        if (su.getRole() == UserRole.STUDENT) {
            Student student = appState.getStudent(su.getUserId());
            if (student != null && student.isAccountBlocked()) {
                return "redirect:/blocked";
            }
        }
        return "redirect:" + homeFor(su);
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @GetMapping("/owner/register")
    public String ownerSignupRedirect() {
        return "redirect:/signup";
    }

    @GetMapping("/admin/pending-approval")
    public String adminPendingApproval() {
        return "admin/pending-approval";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String name,
                         @RequestParam(required = false) String gender,
                         RedirectAttributes redirect) {
        String normalized = email != null ? email.trim().toLowerCase() : "";
        if (normalized.endsWith("@student.com")) {
            if (gender == null || gender.isBlank()) {
                redirect.addFlashAttribute("error", "Gender is required for student accounts.");
                return "redirect:/signup";
            }
            if (!appState.signupStudent(email, password, name, gender)) {
                redirect.addFlashAttribute("error", "Account already exists or signup failed.");
                return "redirect:/signup";
            }
            redirect.addFlashAttribute("message", "Student account created. Please log in.");
            return "redirect:/login";
        }
        if (normalized.endsWith("@owner.com")) {
            if (!appState.signupOwner(email, password, name)) {
                redirect.addFlashAttribute("error", "Owner already exists or invalid email.");
                return "redirect:/signup";
            }
            redirect.addFlashAttribute("message", "Owner account created. Please log in.");
            return "redirect:/login";
        }
        if (normalized.endsWith("@warden.com") || normalized.endsWith("@admin.com")) {
            if (gender == null || gender.isBlank()) {
                redirect.addFlashAttribute("error", "Gender is required for warden accounts.");
                return "redirect:/signup";
            }
            if (!appState.signupAdmin(email, password, name, gender)) {
                redirect.addFlashAttribute("error", "Warden already exists or invalid email/gender.");
                return "redirect:/signup";
            }
            redirect.addFlashAttribute("message",
                    "Warden account created. You can log in now.");
            return "redirect:/login";
        }
        redirect.addFlashAttribute("error",
                "Use @student.com, @owner.com, or @warden.com email to sign up.");
        return "redirect:/signup";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String homeFor(SessionUser user) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> "/super-admin/dashboard";
            case OWNER -> "/owner/dashboard";
            case ADMIN, WARDEN -> "/admin/dashboard";
            case STUDENT -> studentHome(user);
        };
    }

    private String studentHome(SessionUser user) {
        Student s = appState.getStudent(user.getUserId());
        if (s != null && s.isAccountBlocked()) {
            return "/blocked";
        }
        if (s == null || !s.isProfileCompleted()) {
            return "/student/profile";
        }
        return "/student/home";
    }
}
