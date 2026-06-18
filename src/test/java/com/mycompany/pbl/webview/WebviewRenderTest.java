package com.mycompany.pbl.webview;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateMatchingEngine.StudentMatch;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.AppNotification;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.model.InboxItem;
import com.mycompany.pbl.model.OwnerAccount;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.webview.common.ReviewViewParts;
import com.mycompany.pbl.webview.owner.OwnerViewParts;
import com.mycompany.pbl.webview.student.StudentViewParts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.HashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class WebviewRenderTest {

    @Autowired
    private List<AbstractJavaPageView> pageViews;

    private Map<String, Object> richModel() {
        Student student = new Student("stu@test.com", "pass");
        student.setEmail("stu@test.com");
        student.setName("Test Student");
        student.setProfileCompleted(true);
        student.setPreferredLocation("Lahore");
        student.setGender("Male");

        Building building = new Building("B1", "Test Hostel", "Boys", 2, 2, "warden@test.com");
        building.setLocation("Lahore");
        building.setOwnerId("owner@test.com");
        building.setRentPerMonth(25000);

        Room room = new Room("R1", "B1", 1, "101", 2);
        HostelJoinRequest join = new HostelJoinRequest("B1", student.getStudentId(), "warden@test.com", "Boys", false);
        AdminAccount admin = new AdminAccount("a1", "warden@test.com", "pass", "Warden", true);
        OwnerAccount owner = new OwnerAccount("owner@test.com", "owner@test.com", "pass", "Owner");
        SessionUser user = new SessionUser(UserRole.STUDENT, student.getStudentId(), student.getName(), student.getEmail());
        HostelReview review = new HostelReview(student.getStudentId(), student.getName(), "B1", "Test Hostel", 4, "Nice");
        HostelRegistrationRequest reg = new HostelRegistrationRequest("owner@test.com", "Owner", "owner@test.com",
                "New Hostel", "Boys", 2, 2, "Lahore");
        UnblockRequest unblock = new UnblockRequest(student.getStudentId(), "Please unblock");
        AppNotification notification = new AppNotification("Hello", AppNotification.Type.INFO, student.getStudentId());
        InboxItem inbox = new InboxItem();
        inbox.setRequestId("1");
        inbox.setOtherPartyName("Peer");

        Map<String, Object> model = new HashMap<>();
        model.put("student", student);
        model.put("user", user);
        model.put("bookingStatus", BookingStatus.ASSIGNED);
        model.put("assignedRoom", room);
        model.put("pendingJoin", join);
        model.put("booked", true);
        model.put("canRequestHostel", true);
        model.put("hostels", List.of(building));
        model.put("hostelAvgRatings", Map.of("B1", 4.5));
        model.put("hostelReviewCounts", Map.of("B1", 1));
        model.put("hostelReviewPreviews", Map.of("B1", List.of(review)));
        model.put("activeTab", "home");
        model.put("pendingCount", 2);
        model.put("reviewHostelId", "B1");
        model.put("reviewHostelName", "Test Hostel");
        model.put("canReviewHostel", true);
        model.put("alreadyReviewedHostel", false);
        model.put("buildings", List.of(building));
        model.put("rooms", List.of(room));
        model.put("admins", List.of(admin));
        model.put("allAdmins", List.of(admin));
        model.put("owners", List.of(owner));
        model.put("owner", owner);
        model.put("students", List.of(student));
        model.put("pendingRequests", List.of());
        model.put("pendingAdmins", List.of(admin));
        model.put("pendingOwnerHostelRequests", List.of(reg));
        model.put("pendingBuildingRequests", List.of());
        model.put("hostelReviews", Map.of("B1", List.of(review)));
        model.put("pendingJoins", List.of(join));
        model.put("reviews", List.of(review));
        model.put("notifications", List.of(notification));
        model.put("inboxItems", List.of(inbox));
        model.put("blocked", true);
        model.put("blockReason", "Test block");
        model.put("approverLabel", "warden");
        model.put("hasPendingRequest", false);
        model.put("showReviewDialog", true);
        model.put("role", "STUDENT");
        model.put("totalHostels", 1);
        model.put("totalStudents", 1);
        model.put("totalOwners", 1);
        model.put("totalWardens", 1);
        model.put("pendingRequestCount", 1);
        model.put("wardenHostels", Map.of("warden@test.com", "Test Hostel"));
        model.put("suggestedRoommates", List.of(new StudentMatch(student, 88.0)));
        model.put("incomingRoommates", List.of(new RoommateRequest("other", student.getStudentId(), "Other", 90)));
        model.put("sentRoommates", List.of());
        model.put("incomingSkills", List.of());
        model.put("sentSkills", List.of());
        model.put("peers", List.of(student));
        model.put("error", "Sample error");
        model.put("message", "Sample message");
        model.put("appName", "SyncStay");
        model.put("theme", "dark");
        return model;
    }

    @Test
    void allPageViewsRenderHtml() throws Exception {
        Map<String, Object> model = richModel();
        MockHttpServletRequest request = new MockHttpServletRequest();
        assertFalse(pageViews.isEmpty());
        for (AbstractJavaPageView view : pageViews) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            try {
                view.render(model, request, response);
            } catch (RuntimeException ex) {
                throw new AssertionError("Render failed for " + view.viewName() + ": " + ex.getMessage(), ex);
            }
            String html = response.getContentAsString();
            assertNotNull(html);
            assertFalse(html.isBlank(), "Empty HTML for " + view.viewName());
            assertTrue(html.contains("<html") || html.contains("<!DOCTYPE"), view.viewName());
        }
    }

    @Test
    void viewPartsProduceMarkup() {
        Map<String, Object> model = richModel();
        assertFalse(StudentViewParts.studentHeader("Title", model).isBlank());
        assertFalse(StudentViewParts.buildRoommatesSection(model).isBlank());
        assertFalse(StudentViewParts.buildSkillsSection(model).isBlank());

        Building b = new Building("B1", "Hostel", "Boys", 2, 2, "w@test.com");
        b.setLocation("Lahore");
        AdminAccount admin = new AdminAccount("w1", "w@test.com", "p", "W", true);
        assertFalse(OwnerViewParts.buildingCard(b).isBlank());
        HostelRegistrationRequest reg = new HostelRegistrationRequest("o@test.com", "Owner", "o@test.com",
                "H", "Boys", 2, 2, "Lahore");
        assertFalse(OwnerViewParts.hostelRegistrationCard(reg).isBlank());

        assertFalse(ReviewViewParts.stars(4).isBlank());
        assertFalse(ReviewViewParts.summary(4.2, 3).isBlank());
        assertFalse(ReviewViewParts.summaryBadge(4.0, 2).isBlank());
        assertFalse(ReviewViewParts.reviewDialog("B1", "Hostel").isBlank());
        assertFalse(ReviewViewParts.reviewForm("B1", "Hostel", "/submit", "Rate %s", false).isBlank());
        HostelReview r = new HostelReview("s", "Name", "B1", "H", 5, "Good");
        assertFalse(ReviewViewParts.reviewList(List.of(r)).isBlank());

        assertFalse(PageLayout.page(model, "T", "body").contains("null"));
        assertFalse(PageLayout.studentNav("home", 1).isBlank());
        assertFalse(PageLayout.alerts(model).isBlank());

        Map<String, Object> unbooked = new HashMap<>(model);
        unbooked.put("booked", false);
        unbooked.put("suggestedRoommates", List.of());
        unbooked.put("incomingRoommates", List.of());
        assertFalse(StudentViewParts.buildRoommatesSection(unbooked).isBlank());
        assertFalse(StudentViewParts.buildSkillsSection(unbooked).isBlank());
    }
}
