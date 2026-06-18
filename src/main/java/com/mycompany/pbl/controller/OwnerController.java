package com.mycompany.pbl.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.utility.HostelLayoutUtils;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.service.OsmLocationService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/owner")
public class OwnerController {
    private final AppStateService appState;
    private final OsmLocationService osmLocationService;

    public OwnerController(AppStateService appState, OsmLocationService osmLocationService) {
        this.appState = appState;
        this.osmLocationService = osmLocationService;
    }

    private SessionUser requireOwner(HttpSession session) {
        SessionUser user = session != null ? (SessionUser) session.getAttribute(WebConfig.SESSION_USER) : null;
        if (user == null) {
            return null;
        }
        return user;
    }

    private void addOwnerContext(SessionUser user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("buildings", appState.getBuildingsForOwner(user.getUserId()));
        model.addAttribute("myRequests", appState.getOwnerHostelRequests(user.getUserId()));
    }

    private void addHostelReviewContext(Model model, List<Building> buildings) {
        if (buildings == null || buildings.isEmpty()) {
            return;
        }
        List<String> ids = buildings.stream().map(Building::getBuildingId).toList();
        model.addAttribute("hostelAvgRatings", appState.getHostelAverageRatings(ids));
        model.addAttribute("hostelReviewCounts", appState.getHostelReviewCounts(ids));
        Map<String, List<com.mycompany.pbl.model.HostelReview>> reviews = new HashMap<>();
        for (String id : ids) {
            reviews.put(id, appState.getHostelReviews(id));
        }
        model.addAttribute("hostelReviews", reviews);
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        SessionUser user = requireOwner(session);
        if (user == null) {
            return "redirect:/login";
        }
        addOwnerContext(user, model);
        addHostelReviewContext(model, appState.getBuildingsForOwner(user.getUserId()));
        return "owner/dashboard";
    }

    @GetMapping("/hostels")
    public String hostels(HttpSession session, Model model) {
        SessionUser user = requireOwner(session);
        if (user == null) {
            return "redirect:/login";
        }
        addOwnerContext(user, model);
        List<HostelJoinRequest> wardenRequests = appState.getPendingWardenHostelRequestsForOwner(user.getUserId());
        model.addAttribute("pendingWardenRequests", wardenRequests);
        Map<String, String> wardenNames = new HashMap<>();
        for (HostelJoinRequest req : wardenRequests) {
            com.mycompany.pbl.model.AdminAccount admin = appState.findAdminByEmail(req.getStudentId());
            if (admin == null) {
                admin = appState.findAdminById(req.getStudentId());
            }
            wardenNames.put(req.getRequestId(),
                    admin != null && admin.getDisplayName() != null ? admin.getDisplayName() : req.getStudentId());
        }
        model.addAttribute("wardenNames", wardenNames);
        addHostelReviewContext(model, appState.getBuildingsForOwner(user.getUserId()));
        return "owner/hostels";
    }

    @GetMapping("/requests")
    public String requests(HttpSession session, Model model) {
        SessionUser user = requireOwner(session);
        if (user == null) {
            return "redirect:/login";
        }
        addOwnerContext(user, model);
        return "owner/requests";
    }

    private List<Integer> resolveFloorRoomCounts(int numFloors, int[] floorRooms) {
        List<Integer> counts = HostelLayoutUtils.parseFloorRooms(floorRooms);
        while (counts.size() < Math.max(numFloors, 1)) {
            counts.add(4);
        }
        if (counts.size() > numFloors) {
            return counts.subList(0, numFloors);
        }
        return counts;
    }

    @GetMapping("/hostels/add")
    public String addHostelForm(@RequestParam(required = false) String locationSearch,
                                @RequestParam(required = false) String pickedLocation,
                                @RequestParam(required = false) String buildingName,
                                @RequestParam(required = false, defaultValue = "Boys") String hostelSide,
                                @RequestParam(required = false, defaultValue = "25000") double rentPerMonth,
                                @RequestParam(required = false) String location,
                                @RequestParam(defaultValue = "2") int numFloors,
                                @RequestParam(required = false) int[] floorRooms,
                                HttpSession session,
                                Model model) {
        SessionUser user = requireOwner(session);
        if (user == null) {
            return "redirect:/login";
        }
        numFloors = Math.max(1, Math.min(numFloors, 20));
        if (pickedLocation != null && !pickedLocation.isBlank()) {
            location = pickedLocation;
        }
        List<Integer> floorRoomCounts = resolveFloorRoomCounts(numFloors, floorRooms);

        model.addAttribute("building", new Building());
        model.addAttribute("buildingName", buildingName);
        model.addAttribute("hostelSide", hostelSide);
        model.addAttribute("numFloors", numFloors);
        model.addAttribute("floorRoomCounts", floorRoomCounts);
        model.addAttribute("rentPerMonth", rentPerMonth);
        model.addAttribute("location", location);
        model.addAttribute("locationSearchQuery", locationSearch);

        if (locationSearch != null && locationSearch.trim().length() >= 3) {
            List<OsmPlace> results = osmLocationService.search(locationSearch.trim());
            model.addAttribute("locationSearchResults", results);
            model.addAttribute("locationSearchStatus",
                    results.isEmpty() ? "No places found. Try a different spelling." : results.size() + " result(s) — click to select.");
        } else if (locationSearch != null && !locationSearch.isBlank()) {
            model.addAttribute("locationSearchStatus", "Enter at least 3 characters to search.");
        }
        return "owner/add-hostel";
    }

    @PostMapping("/hostels/add")
    public String addHostel(@RequestParam String buildingName,
                            @RequestParam(required = false) String hostelSide,
                            @RequestParam String location,
                            @RequestParam(defaultValue = "25000") double rentPerMonth,
                            @RequestParam(defaultValue = "2") int numFloors,
                            @RequestParam(required = false) int[] floorRooms,
                            HttpSession session,
                            RedirectAttributes redirect) {
        SessionUser owner = requireOwner(session);
        if (owner == null) {
            return "redirect:/login";
        }
        if (location == null || location.isBlank()) {
            redirect.addFlashAttribute("error", "Location is required.");
            return "redirect:/owner/hostels/add";
        }
        numFloors = Math.max(1, Math.min(numFloors, 20));
        List<Integer> floorRoomCounts = resolveFloorRoomCounts(numFloors, floorRooms);
        int[] resolvedFloorRooms = floorRoomCounts.stream().mapToInt(Integer::intValue).toArray();
        if (!appState.submitOwnerHostelRegistration(owner.getUserId(), buildingName, hostelSide,
                location.trim(), rentPerMonth, resolvedFloorRooms)) {
            redirect.addFlashAttribute("error", "Could not submit hostel registration. Check name, location, and room counts.");
            return "redirect:/owner/hostels/add";
        }
        redirect.addFlashAttribute("message", "Hostel registration request submitted to platform admin.");
        return "redirect:/owner/requests";
    }

    @PostMapping("/approve-warden-request")
    public String approveWardenRequest(@RequestParam String requestId,
                                       HttpSession session,
                                       RedirectAttributes redirect) {
        SessionUser owner = requireOwner(session);
        if (owner == null) {
            return "redirect:/login";
        }
        if (!appState.ownerCanHandleWardenHostelRequest(owner.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You cannot approve this warden request.");
            return "redirect:/owner/hostels";
        }
        if (appState.approveWardenHostelRequest(requestId)) {
            redirect.addFlashAttribute("message", "Warden assigned to hostel.");
        } else {
            redirect.addFlashAttribute("error", "Could not approve — hostel may already have a warden.");
        }
        return "redirect:/owner/hostels";
    }

    @PostMapping("/reject-warden-request")
    public String rejectWardenRequest(@RequestParam String requestId,
                                      HttpSession session,
                                      RedirectAttributes redirect) {
        SessionUser owner = requireOwner(session);
        if (owner == null) {
            return "redirect:/login";
        }
        if (!appState.ownerCanHandleWardenHostelRequest(owner.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You cannot reject this warden request.");
            return "redirect:/owner/hostels";
        }
        if (appState.rejectWardenHostelRequest(requestId)) {
            redirect.addFlashAttribute("message", "Warden request rejected.");
        } else {
            redirect.addFlashAttribute("error", "Could not reject this request.");
        }
        return "redirect:/owner/hostels";
    }
}
