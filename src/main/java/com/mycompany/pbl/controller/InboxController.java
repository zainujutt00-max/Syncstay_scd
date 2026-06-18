package com.mycompany.pbl.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student/inbox")
public class InboxController {

    private final AppStateService appState;

    public InboxController(AppStateService appState) {
        this.appState = appState;
    }

    @GetMapping
    public String inbox(HttpSession session, Model model,
                        @RequestParam(defaultValue = "incoming") String tab,
                        @RequestParam(defaultValue = "all") String filter) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        Student student = appState.getStudent(user.getUserId());
        if (student == null) {
            return "redirect:/login";
        }
        model.addAttribute("student", student);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "inbox");
        model.addAttribute("inboxTab", tab);
        model.addAttribute("inboxFilter", filter);
        model.addAttribute("items", appState.getInboxForStudent(user.getUserId(), tab, filter));
        model.addAttribute("pendingCount", appState.countPendingInboxForStudent(user.getUserId()));
        return "student/inbox";
    }

    @PostMapping("/roommate/accept")
    public String acceptRoommate(@RequestParam String senderId, HttpSession session,
                                 @RequestParam(defaultValue = "incoming") String tab,
                                 @RequestParam(defaultValue = "all") String filter) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        for (RoommateRequest r : appState.getIncomingRoommateRequests(user.getUserId())) {
            if (senderId.equals(r.getSenderId()) && r.getStatus() == RoommateRequest.Status.PENDING) {
                appState.acceptRoommateRequest(r);
                break;
            }
        }
        return "redirect:/student/inbox?tab=" + tab + "&filter=" + filter;
    }

    @PostMapping("/roommate/reject")
    public String rejectRoommate(@RequestParam String senderId, HttpSession session,
                                 @RequestParam(defaultValue = "incoming") String tab,
                                 @RequestParam(defaultValue = "all") String filter) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        for (RoommateRequest r : appState.getIncomingRoommateRequests(user.getUserId())) {
            if (senderId.equals(r.getSenderId()) && r.getStatus() == RoommateRequest.Status.PENDING) {
                appState.declineRoommateRequest(r);
                break;
            }
        }
        return "redirect:/student/inbox?tab=" + tab + "&filter=" + filter;
    }

    @PostMapping("/skill/accept")
    public String acceptSkill(@RequestParam String requestId, HttpSession session,
                              @RequestParam(defaultValue = "incoming") String tab,
                              @RequestParam(defaultValue = "all") String filter) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        appState.acceptSkillRequest(requestId, user.getUserId());
        return "redirect:/student/inbox?tab=" + tab + "&filter=" + filter;
    }

    @PostMapping("/skill/reject")
    public String rejectSkill(@RequestParam String requestId, HttpSession session,
                              @RequestParam(defaultValue = "incoming") String tab,
                              @RequestParam(defaultValue = "all") String filter) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        appState.declineSkillRequest(requestId, user.getUserId());
        return "redirect:/student/inbox?tab=" + tab + "&filter=" + filter;
    }
}
