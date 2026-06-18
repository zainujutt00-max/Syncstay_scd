package com.mycompany.pbl.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
public class BlockedController {
    private final AppStateService appState;

    public BlockedController(AppStateService appState) {
        this.appState = appState;
    }

    @GetMapping("/blocked")
    public String blocked(HttpSession session, Model model) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        Student student = appState.getStudent(user.getUserId());
        if (student == null) {
            return "redirect:/login";
        }
        boolean blocked = student.isAccountBlocked();
        if (!blocked) {
            return "redirect:/student/home";
        }

        String wardenId = appState.resolveWardenForStudent(student.getStudentId());
        String approverLabel = "your warden";
        if (wardenId != null && !wardenId.isBlank()) {
            AdminAccount warden = appState.getWardenAccount(wardenId);
            if (warden != null && warden.getDisplayName() != null && !warden.getDisplayName().isBlank()) {
                approverLabel = warden.getDisplayName() + " (Warden)";
            } else {
                approverLabel = "your warden";
            }
        }

        String reviewHostelId = appState.getPendingReviewHostelId(student.getStudentId());
        String reviewHostelName = null;
        if (reviewHostelId != null) {
            Building building = appState.getBuilding(reviewHostelId);
            reviewHostelName = building != null ? building.getBuildingName() : reviewHostelId;
        }

        model.addAttribute("user", user);
        model.addAttribute("blocked", true);
        model.addAttribute("blockReason", student.getBlockReason());
        model.addAttribute("hasPendingRequest", appState.hasPendingUnblockRequest(student.getStudentId()));
        model.addAttribute("approverLabel", approverLabel);
        model.addAttribute("showReviewDialog", reviewHostelId != null);
        model.addAttribute("reviewHostelId", reviewHostelId);
        model.addAttribute("reviewHostelName", reviewHostelName);
        return "blocked";
    }

    @PostMapping("/blocked/review-submit")
    public String submitHostelReview(@RequestParam String hostelId,
                                     @RequestParam int rating,
                                     @RequestParam(required = false) String comment,
                                     HttpSession session,
                                     RedirectAttributes redirect) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        Student student = appState.getStudent(user.getUserId());
        if (student == null || !student.isAccountBlocked()) {
            return "redirect:/login";
        }
        if (!appState.canStudentReviewHostel(user.getUserId(), hostelId)) {
            redirect.addFlashAttribute("error", "You cannot review this hostel right now.");
            return "redirect:/blocked";
        }
        if (!appState.submitHostelReview(user.getUserId(), hostelId, rating, comment)) {
            redirect.addFlashAttribute("error", "Could not submit review.");
            return "redirect:/blocked";
        }
        redirect.addFlashAttribute("message", "Thank you! Your hostel review was submitted.");
        return "redirect:/blocked";
    }

    @PostMapping("/blocked/request")
    public String requestUnblock(@RequestParam String reason,
                                 HttpSession session,
                                 RedirectAttributes redirect) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        Student student = appState.getStudent(user.getUserId());
        if (student == null || !student.isAccountBlocked()) {
            return "redirect:/login";
        }
        if (reason == null || reason.isBlank()) {
            redirect.addFlashAttribute("error", "Please enter a message for your warden.");
            return "redirect:/blocked";
        }
        if (appState.hasPendingUnblockRequest(student.getStudentId())) {
            redirect.addFlashAttribute("message", "You already have a pending unblock request.");
            return "redirect:/blocked";
        }
        appState.submitUnblockRequest(student.getStudentId(), reason.trim());
        redirect.addFlashAttribute("message", "Unblock request sent to your warden.");
        return "redirect:/blocked";
    }
}
