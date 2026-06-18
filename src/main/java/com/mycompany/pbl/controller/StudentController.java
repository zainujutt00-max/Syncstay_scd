package com.mycompany.pbl.controller;

import java.util.Arrays;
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

import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;
import com.mycompany.pbl.service.OsmLocationService;
import com.mycompany.pbl.utility.DepartmentCatalog;
import com.mycompany.pbl.utility.SkillCatalog;
import com.mycompany.pbl.utility.SkillProfileHelper;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
public class StudentController {
    private final AppStateService appState;
    private final OsmLocationService osmLocationService;

    public StudentController(AppStateService appState, OsmLocationService osmLocationService) {
        this.appState = appState;
        this.osmLocationService = osmLocationService;
    }

    private SessionUser requireStudent(HttpSession session) {
        return (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
    }

    private Student currentStudent(SessionUser user) {
        return appState.getStudent(user.getUserId());
    }

    private String guardStudent(HttpSession session, SessionUser user) {
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        return null;
    }

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) return guard;
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "home");
        model.addAttribute("bookingStatus", appState.getBookingStatus(user.getUserId()));
        model.addAttribute("booked", appState.isStudentBooked(user.getUserId()));
        model.addAttribute("hostels", appState.getHostelsForStudent(s));
        addHostelReviewAttributes(model, appState.getHostelsForStudent(s));
        model.addAttribute("pendingJoin", appState.getPendingStudentHostelJoin(user.getUserId()).orElse(null));
        model.addAttribute("canRequestHostel", appState.getPendingStudentHostelJoin(user.getUserId()).isEmpty()
                && !appState.isStudentBooked(user.getUserId())
                && s.isProfileCompleted()
                && com.mycompany.pbl.utility.LocationUtils.hasRequiredLocation(s.getPreferredLocation()));
        if (s.getAssignedRoomId() != null) {
            model.addAttribute("assignedRoom", appState.getRoom(s.getAssignedRoomId()));
            String reviewHostelId = appState.getAssignedHostelIdForStudent(user.getUserId());
            if (reviewHostelId != null) {
                com.mycompany.pbl.Building reviewHostel = appState.getBuilding(reviewHostelId);
                model.addAttribute("reviewHostelId", reviewHostelId);
                model.addAttribute("reviewHostelName",
                        reviewHostel != null ? reviewHostel.getBuildingName() : reviewHostelId);
                model.addAttribute("canReviewHostel",
                        appState.canStudentReviewHostel(user.getUserId(), reviewHostelId));
                model.addAttribute("alreadyReviewedHostel",
                        appState.hasStudentReviewedHostel(user.getUserId(), reviewHostelId));
            }
            model.addAttribute("paymentHistory", appState.getStudentRoomPaymentHistory(user.getUserId()));
            model.addAttribute("roomMonthlyRent", roomMonthlyRentFor(s));
        }
        return "student/home";
    }

    @PostMapping("/review-submit")
    public String submitReview(@RequestParam String hostelId,
                               @RequestParam int rating,
                               @RequestParam(required = false) String comment,
                               HttpSession session,
                               RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) {
            return guard;
        }
        if (!appState.canStudentReviewHostel(user.getUserId(), hostelId)) {
            redirect.addFlashAttribute("error",
                    "You can only review the hostel where you have an assigned room, and only once.");
            return "redirect:/student/home";
        }
        if (!appState.submitHostelReview(user.getUserId(), hostelId, rating, comment)) {
            redirect.addFlashAttribute("error", "Could not submit review.");
            return "redirect:/student/home";
        }
        redirect.addFlashAttribute("message", "Thank you! Your hostel review was submitted.");
        return "redirect:/student/home";
    }

    @GetMapping("/rooms")
    public String rooms(HttpSession session, Model model,
                        @RequestParam(defaultValue = "suggested") String view) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) return guard;
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";

        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "rooms");
        model.addAttribute("view", view);
        model.addAttribute("booked", appState.isStudentBooked(user.getUserId()));
        List<com.mycompany.pbl.Room> recommended = appState.getRecommendedRooms(user.getUserId());
        model.addAttribute("recommended", recommended);
        Map<String, Double> roomCosts = new HashMap<>();
        for (com.mycompany.pbl.Room room : recommended) {
            roomCosts.put(room.getRoomId(), appState.estimateRoomCostForStudent(user.getUserId(), room.getRoomId()));
        }
        model.addAttribute("roomCosts", roomCosts);
        model.addAttribute("sentRoomRequests", appState.getSentRoomPreferenceRequests(user.getUserId()));
        model.addAttribute("bookingStatus", appState.getBookingStatus(user.getUserId()));
        if (s.getAssignedRoomId() != null) {
            model.addAttribute("assignedRoom", appState.getRoom(s.getAssignedRoomId()));
            model.addAttribute("roomMonthlyRent", roomMonthlyRentFor(s));
        }
        model.addAttribute("paymentHistory", appState.getStudentRoomPaymentHistory(user.getUserId()));
        return "student/rooms";
    }

    private void addMatchingModelAttributes(Model model, SessionUser user, Student s) {
        model.addAttribute("suggestedRoommates", appState.getSuggestedRoommates(user.getUserId()));
        model.addAttribute("incomingRoommates", appState.getIncomingRoommateRequests(user.getUserId()));
        model.addAttribute("sentRoommates", appState.getSentRoommateRequests(user.getUserId()));
        model.addAttribute("peers", appState.getSkillPeers(user.getUserId()));
        model.addAttribute("incomingSkills", appState.getIncomingSkillRequests(user.getUserId()));
        model.addAttribute("sentSkills", appState.getSentSkillRequests(user.getUserId()));
        SkillProfileHelper.migrateLegacySkills(s);
        addSkillModelAttributes(model, s);
    }

    @GetMapping("/roommates")
    public String roommates(HttpSession session, Model model) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) return guard;
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "roommates");
        model.addAttribute("booked", appState.isStudentBooked(user.getUserId()));
        addMatchingModelAttributes(model, user, s);
        if (s.getRoommateId() != null) {
            model.addAttribute("roommatePartner", appState.getStudent(s.getRoommateId()));
        }
        return "student/roommates";
    }

    @GetMapping("/skills")
    public String skills(HttpSession session, Model model) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) return guard;
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "skills");
        model.addAttribute("booked", appState.isStudentBooked(user.getUserId()));
        addMatchingModelAttributes(model, user, s);
        return "student/skills";
    }

    @PostMapping("/room-request")
    public String roomRequest(@RequestParam String roomId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        if (!appState.sendRoomPreferenceRequest(user.getUserId(), roomId)) {
            redirect.addFlashAttribute("error",
                    "Could not send room request. Room may not match your budget/amenities, be full, or you already have one pending.");
        } else {
            redirect.addFlashAttribute("message", "Room request sent to warden.");
        }
        return "redirect:/student/rooms";
    }

    @PostMapping("/room-request/cancel")
    public String cancelRoomRequest(@RequestParam String requestId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        if (!appState.cancelRoomPreferenceRequest(user.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "Could not cancel room request.");
        } else {
            redirect.addFlashAttribute("message", "Room request cancelled.");
        }
        return "redirect:/student/rooms";
    }

    private void addSkillModelAttributes(Model model, Student s) {
        SkillProfileHelper.migrateLegacySkills(s);
        List<String> catalog = SkillCatalog.allPredefined();
        List<String> teach = SkillProfileHelper.parseList(s.getSkillsToTeach());
        List<String> learn = SkillProfileHelper.parseList(s.getSkillsToLearn());
        model.addAttribute("teachSkills", teach);
        model.addAttribute("learnSkills", learn);
        model.addAttribute("catalogSkills", catalog);
    }

    @GetMapping("/notifications")
    public String notifications(HttpSession session, Model model) {
        SessionUser user = requireStudent(session);
        String guard = guardStudent(session, user);
        if (guard != null) return guard;
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "notifications");
        model.addAttribute("notifications", appState.getNotificationsFor(user.getUserId(), UserRole.STUDENT));
        return "student/notifications";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model,
                          @RequestParam(required = false) String locationSearch,
                          @RequestParam(required = false) String pickedLocation,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) String age,
                          @RequestParam(required = false) String department,
                          @RequestParam(required = false) List<String> teachSkills,
                          @RequestParam(required = false) List<String> learnSkills,
                          @RequestParam(required = false) String otherTeach,
                          @RequestParam(required = false) String otherLearn,
                          @RequestParam(required = false) String sleepSchedule,
                          @RequestParam(required = false) String studyHours,
                          @RequestParam(required = false) String cleanliness,
                          @RequestParam(required = false) String noise,
                          @RequestParam(required = false) String guestPolicy,
                          @RequestParam(defaultValue = "false") boolean smoker,
                          @RequestParam(required = false) String budget,
                          @RequestParam(required = false) String preferredLocation,
                          @RequestParam(defaultValue = "false") boolean requiresAC,
                          @RequestParam(defaultValue = "false") boolean requiresAttachedBath,
                          @RequestParam(defaultValue = "false") boolean requiresWifi,
                          @RequestParam(defaultValue = "false") boolean requiresFurnished,
                          @RequestParam(defaultValue = "false") boolean requiresKitchen,
                          @RequestParam(defaultValue = "false") boolean requiresLaundry) {
        SessionUser user = requireStudent(session);
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return "redirect:/login";
        }
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        SkillProfileHelper.migrateLegacySkills(s);
        model.addAttribute("student", s);
        model.addAttribute("user", user);
        model.addAttribute("activeTab", "profile");
        addProfileSkillAttributes(model, s);
        model.addAttribute("departments", DepartmentCatalog.all());

        boolean preserveForm = locationSearch != null || pickedLocation != null;
        if (preserveForm) {
            model.addAttribute("draftMode", true);
            model.addAttribute("draftName", name);
            model.addAttribute("draftPhone", phone);
            model.addAttribute("draftAge", age);
            model.addAttribute("draftDepartment", department);
            model.addAttribute("draftTeachSkills", teachSkills);
            model.addAttribute("draftLearnSkills", learnSkills);
            model.addAttribute("draftOtherTeach", otherTeach);
            model.addAttribute("draftOtherLearn", otherLearn);
            model.addAttribute("draftSleepSchedule", sleepSchedule);
            model.addAttribute("draftStudyHours", studyHours);
            model.addAttribute("draftCleanliness", cleanliness);
            model.addAttribute("draftNoise", noise);
            model.addAttribute("draftGuestPolicy", guestPolicy);
            model.addAttribute("draftSmoker", smoker);
            model.addAttribute("draftBudget", budget);
            String location = preferredLocation != null ? preferredLocation.trim() : "";
            if (pickedLocation != null && !pickedLocation.isBlank()) {
                location = pickedLocation.trim();
            }
            model.addAttribute("draftPreferredLocation", location);
            model.addAttribute("draftRequiresAC", requiresAC);
            model.addAttribute("draftRequiresAttachedBath", requiresAttachedBath);
            model.addAttribute("draftRequiresWifi", requiresWifi);
            model.addAttribute("draftRequiresFurnished", requiresFurnished);
            model.addAttribute("draftRequiresKitchen", requiresKitchen);
            model.addAttribute("draftRequiresLaundry", requiresLaundry);
        }

        model.addAttribute("locationSearchQuery", locationSearch);
        if (locationSearch != null && locationSearch.trim().length() >= 3) {
            List<OsmPlace> results = osmLocationService.search(locationSearch.trim());
            model.addAttribute("locationSearchResults", results);
            model.addAttribute("locationSearchStatus",
                    results.isEmpty() ? "No places found. Try a different spelling."
                            : results.size() + " result(s) — click to select.");
        } else if (locationSearch != null && !locationSearch.isBlank()) {
            model.addAttribute("locationSearchStatus", "Enter at least 3 characters to search.");
        }
        return "student/profile";
    }

    private void addProfileSkillAttributes(Model model, Student s) {
        SkillProfileHelper.migrateLegacySkills(s);
        List<String> catalog = SkillCatalog.allPredefined();
        List<String> teachAll = SkillProfileHelper.parseList(s.getSkillsToTeach());
        List<String> learnAll = SkillProfileHelper.parseList(s.getSkillsToLearn());
        model.addAttribute("teachSelected", SkillProfileHelper.onlyInCatalog(teachAll, catalog));
        model.addAttribute("learnSelected", SkillProfileHelper.onlyInCatalog(learnAll, catalog));
        model.addAttribute("otherTeach", SkillProfileHelper.otherNotInCatalog(teachAll, catalog));
        model.addAttribute("otherLearn", SkillProfileHelper.otherNotInCatalog(learnAll, catalog));
        model.addAttribute("sports", Arrays.asList(SkillCatalog.SPORTS));
        model.addAttribute("gaming", Arrays.asList(SkillCatalog.GAMING));
        model.addAttribute("coding", Arrays.asList(SkillCatalog.CODING));
        model.addAttribute("design", Arrays.asList(SkillCatalog.DESIGN));
    }

    @PostMapping("/profile")
    public String saveProfile(HttpSession session,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String age,
                              @RequestParam(required = false) String department,
                              @RequestParam(required = false) List<String> teachSkills,
                              @RequestParam(required = false) List<String> learnSkills,
                              @RequestParam(required = false) String otherTeach,
                              @RequestParam(required = false) String otherLearn,
                              @RequestParam(required = false) String sleepSchedule,
                              @RequestParam(required = false) String studyHours,
                              @RequestParam(required = false) String cleanliness,
                              @RequestParam(required = false) String noise,
                              @RequestParam(required = false) String guestPolicy,
                              @RequestParam(defaultValue = "false") boolean smoker,
                              @RequestParam(required = false) String budget,
                              @RequestParam(required = false) String preferredLocation,
                              @RequestParam(defaultValue = "false") boolean requiresAC,
                              @RequestParam(defaultValue = "false") boolean requiresAttachedBath,
                              @RequestParam(defaultValue = "false") boolean requiresWifi,
                              @RequestParam(defaultValue = "false") boolean requiresFurnished,
                              @RequestParam(defaultValue = "false") boolean requiresKitchen,
                              @RequestParam(defaultValue = "false") boolean requiresLaundry,
                              RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        Student s = currentStudent(user);
        if (s == null) return "redirect:/login";
        String location = preferredLocation != null ? preferredLocation.trim() : "";
        if (!com.mycompany.pbl.utility.LocationUtils.hasRequiredLocation(location)) {
            redirect.addFlashAttribute("error",
                    "Preferred location is required (e.g. Lahore). Hostels are suggested by gender and city.");
            return "redirect:/student/profile";
        }
        if (name != null) s.setName(name);
        if (phone != null) s.setPhoneNumber(phone);
        if (department != null) s.setDepartment(department);
        s.setAge(parseIntOrDefault(age, s.getAge()));
        List<String> teach = SkillProfileHelper.mergeSelection(teachSkills, otherTeach);
        List<String> learn = SkillProfileHelper.mergeSelection(learnSkills, otherLearn);
        SkillProfileHelper.applyToStudent(s, teach, learn);
        if (sleepSchedule != null) s.setSleepSchedule(sleepSchedule);
        s.setStudyHoursPerDay(parseIntOrDefault(studyHours, s.getStudyHoursPerDay()));
        s.setCleanlinessLevel(parseIntOrDefault(cleanliness, s.getCleanlinessLevel() > 0 ? s.getCleanlinessLevel() : 5));
        s.setNoiseTolerance(parseIntOrDefault(noise, s.getNoiseTolerance() > 0 ? s.getNoiseTolerance() : 5));
        if (guestPolicy != null) s.setGuestPolicy(guestPolicy);
        s.setSmoker(smoker);
        s.setBudget(parseDoubleOrDefault(budget, s.getBudget() > 0 ? s.getBudget() : 10000));
        s.setPreferredLocation(location);
        s.setRequiresAC(requiresAC);
        s.setRequiresAttachedBath(requiresAttachedBath);
        s.setRequiresWifi(requiresWifi);
        s.setRequiresFurnished(requiresFurnished);
        s.setRequiresKitchen(requiresKitchen);
        s.setRequiresLaundry(requiresLaundry);
        s.setProfileCompleted(true);
        appState.saveStudent(s);
        return "redirect:/student/home";
    }

    @GetMapping("/hostel-request")
    public String hostelRequestGet() {
        return "redirect:/student/home";
    }

    @PostMapping("/hostel-request")
    public String hostelRequest(@RequestParam String buildingId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user != null && !appState.sendStudentHostelRequest(user.getUserId(), buildingId)) {
            redirect.addFlashAttribute("error", "You already have a request, or gender/location/hostel does not match.");
        } else if (user != null) {
            redirect.addFlashAttribute("message", "Hostel request sent to admin.");
        }
        return "redirect:/student/home";
    }

    @PostMapping("/hostel-cancel")
    public String cancelHostel(@RequestParam String requestId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.cancelStudentHostelRequest(user.getUserId(), requestId);
        }
        return "redirect:/student/home";
    }

    @PostMapping("/roommate-request")
    public String roommateRequest(@RequestParam String receiverId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user != null && !appState.sendRoommateRequest(user.getUserId(), receiverId)) {
            redirect.addFlashAttribute("error", "Request failed — need ≥75% match, hostel approved, and no existing pair.");
        }
        return "redirect:/student/roommates";
    }

    @PostMapping("/roommate-cancel")
    public String cancelRoommate(@RequestParam String receiverId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.cancelRoommateRequest(user.getUserId(), receiverId);
        }
        return "redirect:/student/roommates";
    }

    @PostMapping("/roommate-accept")
    public String acceptRoommate(@RequestParam String senderId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        for (RoommateRequest r : appState.getIncomingRoommateRequests(user.getUserId())) {
            if (r.getSenderId().equals(senderId)) {
                appState.acceptRoommateRequest(r);
                break;
            }
        }
        return "redirect:/student/roommates";
    }

    @PostMapping("/roommate-decline")
    public String declineRoommate(@RequestParam String senderId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        for (RoommateRequest r : appState.getIncomingRoommateRequests(user.getUserId())) {
            if (r.getSenderId().equals(senderId)) {
                appState.declineRoommateRequest(r);
                break;
            }
        }
        return "redirect:/student/roommates";
    }

    @PostMapping("/skill-request")
    public String skillRequest(@RequestParam String receiverId,
                               @RequestParam String mode,
                               @RequestParam(required = false) String skillName,
                               @RequestParam(required = false) String otherSkill,
                               HttpSession session,
                               RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        SkillRequest.Mode skillMode;
        try {
            skillMode = SkillRequest.Mode.valueOf(mode.toUpperCase());
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", "Invalid request type.");
            return "redirect:/student/skills";
        }
        String resolved = resolveSkillName(skillName, otherSkill);
        if (resolved == null) {
            redirect.addFlashAttribute("error", "Please select a skill or enter other skill name.");
            return "redirect:/student/skills";
        }
        if (!appState.sendSkillRequest(user.getUserId(), receiverId, resolved, skillMode)) {
            redirect.addFlashAttribute("error", "Skill request already pending or not allowed.");
            return "redirect:/student/skills";
        }
        redirect.addFlashAttribute("message", "Skill request sent for \"" + resolved + "\".");
        return "redirect:/student/skills";
    }

    private static int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static double parseDoubleOrDefault(String value, double defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String resolveSkillName(String skillName, String otherSkill) {
        if (otherSkill != null && !otherSkill.isBlank()) {
            return otherSkill.trim();
        }
        if (skillName != null && !skillName.isBlank() && !"__other__".equals(skillName)) {
            return skillName.trim();
        }
        return null;
    }

    @PostMapping("/skill-accept")
    public String acceptSkill(@RequestParam String requestId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.acceptSkillRequest(requestId, user.getUserId());
        }
        return "redirect:/student/skills";
    }

    @PostMapping("/skill-decline")
    public String declineSkill(@RequestParam String requestId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.declineSkillRequest(requestId, user.getUserId());
        }
        return "redirect:/student/skills";
    }

    @PostMapping("/skill-cancel")
    public String cancelSkill(@RequestParam String requestId, HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.cancelSkillRequest(requestId, user.getUserId());
        }
        return "redirect:/student/skills";
    }

    @PostMapping("/accept-room")
    public String acceptRoom(HttpSession session) {
        SessionUser user = requireStudent(session);
        if (user != null) {
            appState.acceptRoom(user.getUserId());
        }
        return "redirect:/student/rooms?view=payment";
    }

    @GetMapping("/payment")
    public String payment(HttpSession session, Model model) {
        return "redirect:/student/rooms?view=payment";
    }

    @PostMapping("/payment")
    public String pay(HttpSession session,
                      @RequestParam(defaultValue = "0") double amount,
                      @RequestParam(required = false) String feeMonth,
                      @RequestParam(required = false) String paymentMethod,
                      RedirectAttributes redirect) {
        SessionUser user = requireStudent(session);
        if (user == null) return "redirect:/login";
        Student s = currentStudent(user);
        if (s != null) {
            double payAmount = amount > 0 ? amount : defaultPaymentAmount(s);
            String method = paymentMethod != null && !paymentMethod.isBlank()
                    ? paymentMethod.trim()
                    : (s.getPaymentMethod() != null && !s.getPaymentMethod().isBlank()
                            ? s.getPaymentMethod() : "Cash");
            if (feeMonth == null || feeMonth.isBlank()) {
                redirect.addFlashAttribute("error", "Select the fee month you are paying for.");
                return "redirect:/student/rooms?view=payment";
            }
            if (appState.hasStudentRoomPaymentForMonth(user.getUserId(), feeMonth)) {
                redirect.addFlashAttribute("error", "Fee for this month is already recorded.");
                return "redirect:/student/rooms?view=payment";
            }
            if (!appState.recordPayment(user.getUserId(), payAmount, method, feeMonth)) {
                redirect.addFlashAttribute("error", "Payment could not be recorded. Check amount and try again.");
                return "redirect:/student/rooms?view=payment";
            }
            redirect.addFlashAttribute("message", "Payment recorded successfully.");
        }
        return "redirect:/student/rooms?view=payment";
    }

    private void addHostelReviewAttributes(Model model, List<com.mycompany.pbl.Building> hostels) {
        if (hostels == null || hostels.isEmpty()) {
            return;
        }
        List<String> ids = hostels.stream().map(com.mycompany.pbl.Building::getBuildingId).toList();
        model.addAttribute("hostelAvgRatings", appState.getHostelAverageRatings(ids));
        model.addAttribute("hostelReviewCounts", appState.getHostelReviewCounts(ids));
        Map<String, List<com.mycompany.pbl.model.HostelReview>> previews = new HashMap<>();
        for (String id : ids) {
            List<com.mycompany.pbl.model.HostelReview> all = appState.getHostelReviews(id);
            previews.put(id, all.size() > 3 ? all.subList(0, 3) : all);
        }
        model.addAttribute("hostelReviewPreviews", previews);
    }

    private double roomMonthlyRentFor(Student s) {
        if (s == null || s.getAssignedRoomId() == null || s.getAssignedRoomId().isBlank()) {
            return 0.0;
        }
        return appState.estimateRoomCostForStudent(s.getStudentId(), s.getAssignedRoomId());
    }

    private double defaultPaymentAmount(Student s) {
        double rent = roomMonthlyRentFor(s);
        if (rent > 0) {
            return rent;
        }
        return s.getOutstandingBalance();
    }
}
