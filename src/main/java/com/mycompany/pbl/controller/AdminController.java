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
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.RoommatePair;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AppStateService appState;

    public AdminController(AppStateService appState) {
        this.appState = appState;
    }

    private SessionUser admin(HttpSession session) {
        return (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
    }

    private List<Building> myBuildings(String adminId) {
        return appState.getBuildingsForAdmin(adminId);
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        SessionUser user = admin(session);
        model.addAttribute("user", user);
        model.addAttribute("buildings", myBuildings(user.getUserId()));
        model.addAttribute("pendingJoins", appState.getPendingStudentJoinRequests(user.getUserId()));
        model.addAttribute("students", appState.getStudentsForAdmin(user.getUserId()));
        addHostelReviewContext(model, myBuildings(user.getUserId()));
        return "admin/dashboard";
    }

    @GetMapping("/hostel-requests")
    public String hostelRequests(HttpSession session, Model model) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        List<Building> available = appState.getHostelsAvailableForWardenRequest(user.getUserId());
        model.addAttribute("availableHostels", available);
        List<HostelJoinRequest> pending = appState.getPendingWardenHostelRequestsForWarden(user.getUserId());
        model.addAttribute("pendingWardenRequests", pending);
        Map<String, String> buildingNames = new HashMap<>();
        for (HostelJoinRequest req : pending) {
            Building b = appState.getBuilding(req.getBuildingId());
            buildingNames.put(req.getBuildingId(),
                    b != null ? b.getBuildingName() : req.getBuildingId());
        }
        for (Building b : available) {
            buildingNames.put(b.getBuildingId(), b.getBuildingName());
        }
        model.addAttribute("buildingNames", buildingNames);
        return "admin/hostel-requests";
    }

    @PostMapping("/hostel-request")
    public String sendHostelRequest(@RequestParam String buildingId,
                                    HttpSession session,
                                    RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (appState.sendWardenHostelRequest(user.getUserId(), buildingId)) {
            redirect.addFlashAttribute("message", "Hostel assignment request sent to the owner.");
        } else {
            redirect.addFlashAttribute("error", "Could not send request — hostel may already be assigned or you already requested it.");
        }
        return "redirect:/admin/hostel-requests";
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

    @GetMapping("/requests")
    public String requests(HttpSession session, Model model) {
        SessionUser user = admin(session);
        model.addAttribute("user", user);
        List<HostelJoinRequest> pending = appState.getPendingStudentJoinRequests(user.getUserId());
        model.addAttribute("pendingJoins", pending);
        model.addAttribute("joinStudentNames", pending.stream()
                .collect(Collectors.toMap(HostelJoinRequest::getStudentId,
                        j -> {
                            Student s = appState.getStudent(j.getStudentId());
                            return s != null && s.getName() != null ? s.getName() : j.getStudentId();
                        },
                        (a, b) -> a)));
        model.addAttribute("roommateRequests", appState.getRoommateRequestsForAdmin(user.getUserId()));
        return "admin/requests";
    }

    @GetMapping("/students")
    public String students(HttpSession session, Model model) {
        SessionUser user = admin(session);
        model.addAttribute("user", user);
        model.addAttribute("students", appState.getStudentsForAdmin(user.getUserId()));
        List<Student> assignableStudents = appState.getBookedStudentsAwaitingRoom(user.getUserId());
        model.addAttribute("assignableStudents", assignableStudents);
        long assignedStudentCount = appState.getStudentsForAdmin(user.getUserId()).stream()
                .filter(s -> s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank())
                .count();
        model.addAttribute("assignedStudentCount", assignedStudentCount);
        List<RoommatePair> roommatePairs = appState.getAcceptedRoommatePairsAwaitingRoom(user.getUserId());
        model.addAttribute("roommatePairs", roommatePairs);
        List<Room> availableRooms = appState.getRoomsForAdmin(user.getUserId()).stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
        model.addAttribute("rooms", availableRooms);
        model.addAttribute("roomsByStudent", assignableStudents.stream()
                .collect(Collectors.toMap(Student::getStudentId,
                        s -> appState.getRoomsMatchingStudentPreferences(s.getStudentId(), availableRooms))));
        model.addAttribute("roomsByPair", roommatePairs.stream()
                .collect(Collectors.toMap(
                        p -> p.getStudent1Id() + "|" + p.getStudent2Id(),
                        p -> appState.getRoomsMatchingPairPreferences(
                                p.getStudent1Id(), p.getStudent2Id(), availableRooms))));
        model.addAttribute("pendingUnblockRequests",
                appState.getPendingUnblockRequestsForWarden(user.getUserId()));
        return "admin/students";
    }

    @GetMapping("/payments")
    public String payments(HttpSession session, Model model) {
        SessionUser user = admin(session);
        model.addAttribute("user", user);
        model.addAttribute("buildings", myBuildings(user.getUserId()));
        model.addAttribute("students", appState.getStudentsForAdmin(user.getUserId()).stream()
                .filter(s -> s.getAssignedRoomId() != null)
                .collect(Collectors.toList()));
        model.addAttribute("wardenPaymentHistory", appState.getWardenHostelPaymentHistory(user.getUserId()));
        Map<String, List<com.mycompany.pbl.model.PaymentRecord>> studentPaymentHistories = new HashMap<>();
        for (Student s : appState.getStudentsForAdmin(user.getUserId())) {
            if (s.getAssignedRoomId() != null) {
                studentPaymentHistories.put(s.getStudentId(),
                        appState.getStudentRoomPaymentHistory(s.getStudentId()));
            }
        }
        model.addAttribute("studentPaymentHistories", studentPaymentHistories);
        return "admin/payments";
    }

    @GetMapping("/rooms")
    public String rooms(HttpSession session, Model model) {
        SessionUser user = admin(session);
        List<Building> assigned = myBuildings(user.getUserId());
        model.addAttribute("user", user);
        model.addAttribute("buildings", assigned);
        List<Room> allRooms = appState.getRoomsForAdmin(user.getUserId());
        model.addAttribute("rooms", allRooms);
        List<Student> assignableStudents = appState.getBookedStudentsAwaitingRoom(user.getUserId());
        model.addAttribute("assignableStudents", assignableStudents);
        long assignedStudentCount = appState.getStudentsForAdmin(user.getUserId()).stream()
                .filter(s -> s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank())
                .count();
        model.addAttribute("assignedStudentCount", assignedStudentCount);
        List<RoommatePair> roommatePairs = appState.getAcceptedRoommatePairsAwaitingRoom(user.getUserId());
        model.addAttribute("roommatePairs", roommatePairs);
        model.addAttribute("roomPreferenceRequests", appState.getPendingRoomPreferenceRequestsForAdmin(user.getUserId()));
        Map<String, List<Student>> matchingStudentsByRoom = new HashMap<>();
        for (Room room : allRooms) {
            matchingStudentsByRoom.put(room.getRoomId(), assignableStudents.stream()
                    .filter(s -> appState.roomMatchesStudentPreferences(s.getStudentId(), room.getRoomId()))
                    .collect(Collectors.toList()));
        }
        model.addAttribute("matchingStudentsByRoom", matchingStudentsByRoom);
        Map<String, List<RoommatePair>> matchingPairsByRoom = new HashMap<>();
        for (Room room : allRooms) {
            matchingPairsByRoom.put(room.getRoomId(), roommatePairs.stream()
                    .filter(p -> appState.roomMatchesStudentPreferences(p.getStudent1Id(), room.getRoomId())
                            && appState.roomMatchesStudentPreferences(p.getStudent2Id(), room.getRoomId()))
                    .collect(Collectors.toList()));
        }
        model.addAttribute("matchingPairsByRoom", matchingPairsByRoom);
        return "admin/rooms";
    }

    @PostMapping("/approve-join")
    public String approveJoin(@RequestParam String requestId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!appState.wardenCanHandleStudentJoinRequest(user.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You can only approve requests for your hostel.");
            return "redirect:/admin/requests";
        }
        appState.approveStudentHostelRequest(requestId);
        redirect.addFlashAttribute("message", "Student hostel request approved.");
        return "redirect:/admin/requests";
    }

    @PostMapping("/reject-join")
    public String rejectJoin(@RequestParam String requestId, HttpSession session, RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!appState.wardenCanHandleStudentJoinRequest(user.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You can only reject requests for your hostel.");
            return "redirect:/admin/requests";
        }
        appState.rejectStudentHostelRequest(requestId);
        redirect.addFlashAttribute("message", "Student hostel request rejected.");
        return "redirect:/admin/requests";
    }

    @PostMapping("/assign-room")
    public String assignRoom(@RequestParam String studentId,
                            @RequestParam String roomId,
                            @RequestParam(required = false, defaultValue = "rooms") String returnTo,
                            HttpSession session,
                            RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (!appState.adminOwnsRoom(user.getUserId(), roomId)) {
            redirect.addFlashAttribute("error", "This room does not belong to your hostel.");
        } else if (!appState.assignRoom(studentId, roomId)) {
            redirect.addFlashAttribute("error",
                    "Could not assign room — check hostel approval, room availability, or student budget/amenity preferences.");
        } else {
            redirect.addFlashAttribute("message", "Room " + roomId + " assigned successfully.");
        }
        return "students".equals(returnTo) ? "redirect:/admin/students" : "redirect:/admin/rooms";
    }

    @PostMapping("/assign-room-pair")
    public String assignRoomPair(@RequestParam String pairKey,
                                 @RequestParam String roomId,
                                 @RequestParam(required = false, defaultValue = "students") String returnTo,
                                 HttpSession session,
                                 RedirectAttributes redirect) {
        SessionUser user = admin(session);
        String[] ids = pairKey != null ? pairKey.split("\\|", 2) : new String[0];
        if (ids.length != 2) {
            redirect.addFlashAttribute("error", "Invalid pair selection.");
            return "students".equals(returnTo) ? "redirect:/admin/students" : "redirect:/admin/rooms";
        }
        if (!appState.adminOwnsRoom(user.getUserId(), roomId)) {
            redirect.addFlashAttribute("error", "This room does not belong to your hostel.");
        } else if (!appState.assignRoomToPair(ids[0], ids[1], roomId)) {
            redirect.addFlashAttribute("error",
                    "Could not assign pair — check match, room capacity, or both students' budget/amenity preferences.");
        } else {
            redirect.addFlashAttribute("message", "Room " + roomId + " assigned to roommate pair.");
        }
        return "students".equals(returnTo) ? "redirect:/admin/students" : "redirect:/admin/rooms";
    }

    @PostMapping("/room-amenities")
    public String updateRoomAmenities(@RequestParam String roomId,
                                      @RequestParam(defaultValue = "false") boolean hasAC,
                                      @RequestParam(defaultValue = "false") boolean hasAttachedBathroom,
                                      @RequestParam(defaultValue = "false") boolean hasWifi,
                                      @RequestParam(defaultValue = "false") boolean hasFurnished,
                                      @RequestParam(defaultValue = "false") boolean hasKitchen,
                                      @RequestParam(defaultValue = "false") boolean hasLaundry,
                                      HttpSession session,
                                      RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!appState.updateRoomAmenities(user.getUserId(), roomId, hasAC, hasAttachedBathroom,
                hasWifi, hasFurnished, hasKitchen, hasLaundry)) {
            redirect.addFlashAttribute("error", "Could not update room.");
        } else {
            redirect.addFlashAttribute("message", "Room amenities saved — price updated automatically.");
        }
        return "redirect:/admin/rooms";
    }

    @PostMapping("/block-student")
    public String blockStudent(@RequestParam String studentId,
                                 HttpSession session,
                                 RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (appState.blockStudentByWarden(user.getUserId(), studentId)) {
            redirect.addFlashAttribute("message", "Student account blocked.");
        } else {
            redirect.addFlashAttribute("error", "Could not block — student is not linked to your hostel or already blocked.");
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/unblock-student")
    public String unblockStudent(@RequestParam String studentId,
                                   HttpSession session,
                                   RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (appState.wardenUnblockStudent(user.getUserId(), studentId)) {
            redirect.addFlashAttribute("message", "Student account unblocked.");
        } else {
            redirect.addFlashAttribute("error", "Could not unblock this student.");
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/approve-unblock")
    public String approveUnblock(@RequestParam String requestId,
                                   HttpSession session,
                                   RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!appState.wardenCanHandleUnblockRequest(user.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You cannot approve this unblock request.");
            return "redirect:/admin/students";
        }
        appState.approveUnblock(requestId);
        redirect.addFlashAttribute("message", "Unblock request approved — student account restored.");
        return "redirect:/admin/students";
    }

    @PostMapping("/reject-unblock")
    public String rejectUnblock(@RequestParam String requestId,
                                  HttpSession session,
                                  RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (user == null) {
            return "redirect:/login";
        }
        if (!appState.wardenCanHandleUnblockRequest(user.getUserId(), requestId)) {
            redirect.addFlashAttribute("error", "You cannot reject this unblock request.");
            return "redirect:/admin/students";
        }
        appState.rejectUnblock(requestId);
        redirect.addFlashAttribute("message", "Unblock request rejected.");
        return "redirect:/admin/students";
    }

    @PostMapping("/remove-student")
    public String removeStudent(@RequestParam String studentId,
                                HttpSession session,
                                RedirectAttributes redirect) {
        SessionUser user = admin(session);
        if (appState.removeStudentFromHostel(user.getUserId(), studentId)) {
            redirect.addFlashAttribute("message", "Student removed from your hostel.");
        } else {
            redirect.addFlashAttribute("error", "Could not remove — student is not linked to your hostel.");
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/resolve-payment")
    public String resolvePayment(@RequestParam String studentId,
                                 @RequestParam(defaultValue = "0") double amount,
                                 @RequestParam(required = false) String paymentMethod,
                                 @RequestParam(required = false) String feeMonth,
                                 HttpSession session,
                                 RedirectAttributes redirect) {
        SessionUser user = admin(session);
        boolean ownsStudent = appState.getStudentsForAdmin(user.getUserId()).stream()
                .anyMatch(s -> studentId.equals(s.getStudentId()));
        if (!ownsStudent) {
            redirect.addFlashAttribute("error", "This student does not belong to your hostel.");
            return "redirect:/admin/payments";
        }

        Student s = appState.getStudent(studentId);
        if (s == null) {
            redirect.addFlashAttribute("error", "Student not found.");
            return "redirect:/admin/payments";
        }

        double resolvedAmount = amount > 0 ? amount : s.getOutstandingBalance();
        if (resolvedAmount <= 0.0) {
            redirect.addFlashAttribute("error", "Enter a payment amount greater than zero.");
            return "redirect:/admin/payments";
        }
        if (resolvedAmount - s.getOutstandingBalance() > 0.01) {
            redirect.addFlashAttribute("error", "Payment amount cannot exceed the outstanding balance.");
            return "redirect:/admin/payments";
        }
        if (feeMonth == null || feeMonth.isBlank()) {
            redirect.addFlashAttribute("error", "Select the fee month this payment is for.");
            return "redirect:/admin/payments";
        }
        if (appState.hasStudentRoomPaymentForMonth(studentId, feeMonth)) {
            redirect.addFlashAttribute("error", "Fee for this month is already recorded for " + s.getName() + ".");
            return "redirect:/admin/payments";
        }

        if (!appState.recordPayment(studentId, resolvedAmount, paymentMethod, feeMonth)) {
            redirect.addFlashAttribute("error", "Could not record payment.");
            return "redirect:/admin/payments";
        }
        redirect.addFlashAttribute("message",
                "Recorded payment of " + String.format("%.2f", resolvedAmount) + " for " + s.getName());
        return "redirect:/admin/payments";
    }

    @PostMapping("/warden-payment")
    public String wardenPayment(@RequestParam String hostelId,
                                @RequestParam(defaultValue = "0") double amount,
                                @RequestParam(required = false) String paymentMethod,
                                @RequestParam(required = false) String feeMonth,
                                HttpSession session,
                                RedirectAttributes redirect) {
        SessionUser user = (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        if (feeMonth == null || feeMonth.isBlank()) {
            redirect.addFlashAttribute("error", "Select the rent month you are paying for.");
            return "redirect:/admin/payments";
        }
        if (appState.hasWardenHostelPaymentForMonth(user.getEmail(), hostelId, feeMonth)) {
            redirect.addFlashAttribute("error", "Rent for this month is already recorded for this hostel.");
            return "redirect:/admin/payments";
        }
        if (appState.makeWardenHostelPayment(user.getEmail(), hostelId, amount, paymentMethod, feeMonth)) {
            redirect.addFlashAttribute("message", "Monthly rent paid — 20% to owner, 80% to platform admin.");
        } else {
            redirect.addFlashAttribute("error", "Payment failed.");
        }
        return "redirect:/admin/payments";
    }
}
