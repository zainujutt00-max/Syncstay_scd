package com.mycompany.pbl.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/super-admin")
public class SuperAdminController {
    private final AppStateService appState;

    public SuperAdminController(AppStateService appState) {
        this.appState = appState;
    }

    private SessionUser requireSuperAdmin(HttpSession session) {
        return (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
    }

    private void addOverviewStats(Model model) {
        model.addAttribute("totalHostels", appState.getBuildings().size());
        model.addAttribute("totalStudents", appState.getAllStudents().size());
        model.addAttribute("totalOwners", appState.getAllOwners().size());
        model.addAttribute("totalWardens", appState.getAllAdmins().stream().filter(AdminAccount::isApproved).count());
        model.addAttribute("pendingRequestCount",
                appState.getPendingAdminRegistrations().size()
                        + appState.getPendingOwnerHostelRequests().size());
    }

    private void addPendingRequests(Model model) {
        model.addAttribute("pendingAdmins", appState.getPendingAdminRegistrations());
        model.addAttribute("pendingOwnerHostelRequests", appState.getPendingOwnerHostelRequests());
    }

    private Map<String, String> wardenHostelMap() {
        Map<String, String> map = new HashMap<>();
        for (Building b : appState.getBuildings()) {
            if (b.getAssignedAdminId() != null && !b.getAssignedAdminId().isBlank()) {
                map.put(b.getAssignedAdminId(), b.getBuildingName());
            }
        }
        return map;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        addOverviewStats(model);
        return "super-admin/dashboard";
    }

    @GetMapping("/requests")
    public String requests(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        addPendingRequests(model);
        return "super-admin/requests";
    }

    @GetMapping("/wardens")
    public String wardens(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("allAdmins", appState.getAllAdmins());
        model.addAttribute("wardenHostels", wardenHostelMap());
        return "super-admin/wardens";
    }

    @GetMapping("/students")
    public String students(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("students", appState.getAllStudents());
        return "super-admin/students";
    }

    @GetMapping("/owners")
    public String owners(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("owners", appState.getAllOwners());
        Map<String, Long> counts = appState.getBuildings().stream()
                .filter(b -> b.getOwnerId() != null)
                .collect(Collectors.groupingBy(Building::getOwnerId, Collectors.counting()));
        model.addAttribute("ownerHostelCounts", counts);
        return "super-admin/owners";
    }

    @GetMapping("/hostels")
    public String hostels(HttpSession session, Model model) {
        if (requireSuperAdmin(session) == null) {
            return "redirect:/login";
        }
        model.addAttribute("hostels", appState.getBuildings());
        List<Building> hostels = appState.getBuildings();
        List<String> ids = hostels.stream().map(Building::getBuildingId).toList();
        model.addAttribute("hostelAvgRatings", appState.getHostelAverageRatings(ids));
        model.addAttribute("hostelReviewCounts", appState.getHostelReviewCounts(ids));
        return "super-admin/hostels";
    }

    @PostMapping("/owner-hostel/approve")
    public String approveOwnerHostel(@RequestParam String requestId, RedirectAttributes redirect) {
        if (!appState.approveOwnerHostelRequest(requestId)) {
            redirect.addFlashAttribute("error", "Could not approve owner hostel request.");
            return "redirect:/super-admin/requests";
        }
        redirect.addFlashAttribute("message", "Owner hostel request approved.");
        return "redirect:/super-admin/requests";
    }

    @PostMapping("/owner-hostel/reject")
    public String rejectOwnerHostel(@RequestParam String requestId, RedirectAttributes redirect) {
        if (!appState.rejectOwnerHostelRequest(requestId)) {
            redirect.addFlashAttribute("error", "Could not reject owner hostel request.");
            return "redirect:/super-admin/requests";
        }
        redirect.addFlashAttribute("message", "Owner hostel request rejected.");
        return "redirect:/super-admin/requests";
    }

    @PostMapping("/admin/approve")
    public String approveAdmin(@RequestParam String adminId, RedirectAttributes redirect) {
        if (!appState.approveAdminRegistration(adminId)) {
            redirect.addFlashAttribute("error", "Could not approve warden registration.");
            return "redirect:/super-admin/requests";
        }
        redirect.addFlashAttribute("message", "Warden account approved.");
        return "redirect:/super-admin/requests";
    }

    @PostMapping("/admin/reject")
    public String rejectAdmin(@RequestParam String adminId, RedirectAttributes redirect) {
        if (!appState.rejectAdminRegistration(adminId)) {
            redirect.addFlashAttribute("error", "Could not reject warden registration.");
            return "redirect:/super-admin/requests";
        }
        redirect.addFlashAttribute("message", "Warden registration rejected.");
        return "redirect:/super-admin/requests";
    }
}
