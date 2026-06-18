package com.mycompany.pbl.webview.student;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.model.PaymentRecord;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ReviewViewParts;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentHomePageView extends AbstractJavaPageView {
    public StudentHomePageView() {
        super("student/home");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Student student = Html.model(model, "student");
        BookingStatus bookingStatus = Html.model(model, "bookingStatus");
        Room assignedRoom = Html.model(model, "assignedRoom");
        HostelJoinRequest pendingJoin = Html.model(model, "pendingJoin");
        Boolean booked = Html.model(model, "booked");
        boolean canRequestHostel = Boolean.TRUE.equals(Html.model(model, "canRequestHostel"));
        List<Building> hostels = Html.model(model, "hostels");
        Map<String, Double> hostelAvgRatings = Html.model(model, "hostelAvgRatings");
        Map<String, Integer> hostelReviewCounts = Html.model(model, "hostelReviewCounts");
        Map<String, List<HostelReview>> hostelReviewPreviews = Html.model(model, "hostelReviewPreviews");
        List<PaymentRecord> paymentHistory = Html.model(model, "paymentHistory");
        String activeTab = Html.str(Html.model(model, "activeTab"), "home");
        Object pendingCount = model.get("pendingCount");

        if (bookingStatus == null) {
            bookingStatus = BookingStatus.NONE;
        }

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append(buildStepper(bookingStatus));
        content.append(buildAssignedRoom(assignedRoom, student, bookingStatus,
                Html.model(model, "reviewHostelId"), Html.model(model, "reviewHostelName"),
                Boolean.TRUE.equals(Html.model(model, "canReviewHostel")),
                Boolean.TRUE.equals(Html.model(model, "alreadyReviewedHostel")),
                paymentHistory, Html.model(model, "roomMonthlyRent")));
        content.append(buildPendingJoin(pendingJoin));
        content.append(buildAvailableHostels(student, assignedRoom, booked, pendingJoin, canRequestHostel, hostels,
                hostelAvgRatings, hostelReviewCounts, hostelReviewPreviews));
        content.append(buildBookedLinks(booked, assignedRoom));

        String header = PageLayout.studentHeader(model, "Home");

        String body = header + "<div class=\"container\">" + content + "</div>"
                + PageLayout.studentNav(activeTab, pendingCount);
        return PageLayout.page(model, "Home — SyncStay", "has-nav", body);
    }

    private String buildStepper(BookingStatus status) {
        String bs = status.name();
        return """
                <div class="stepper">
                  <div class="step%s">Suggested</div>
                  <div class="step%s">Assigned</div>
                  <div class="step%s">Accepted</div>
                  <div class="step%s">Paid</div>
                  <div class="step%s">Confirmed</div>
                </div>
                """.formatted(
                stepDone(!"NONE".equals(bs)),
                stepDone("ASSIGNED".equals(bs) || "ACCEPTED".equals(bs) || "PAID".equals(bs) || "CONFIRMED".equals(bs)),
                stepDone("ACCEPTED".equals(bs) || "PAID".equals(bs) || "CONFIRMED".equals(bs)),
                stepDone("PAID".equals(bs) || "CONFIRMED".equals(bs)),
                stepDone("CONFIRMED".equals(bs)));
    }

    private String stepDone(boolean done) {
        return done ? " done" : "";
    }

    private String buildAssignedRoom(Room assignedRoom, Student student, BookingStatus bookingStatus,
                                     String reviewHostelId, String reviewHostelName,
                                     boolean canReviewHostel, boolean alreadyReviewedHostel,
                                     List<PaymentRecord> paymentHistory, Double roomMonthlyRent) {
        if (assignedRoom == null) {
            return "";
        }
        String bs = bookingStatus.name();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h3>Your Room</h3>");
        sb.append("<p>").append(Html.esc(assignedRoom.getRoomId())).append(" — ")
                .append(Html.esc(assignedRoom.getStatus())).append("</p>");
        if (roomMonthlyRent != null && roomMonthlyRent > 0) {
            sb.append("<p>Monthly room rent: <strong>PKR ")
                    .append(String.format("%.2f", roomMonthlyRent)).append("</strong></p>");
        }
        if (student != null) {
            double due = student.getOutstandingBalance();
            String dueStyle = due > 0.01 ? "color:#f59e0b;font-weight:600" : "color:#22c55e";
            sb.append("<p>Pending dues: <span style=\"").append(dueStyle).append("\">PKR ")
                    .append(String.format("%.2f", due)).append("</span></p>");
            sb.append("<p>Paid: <strong>PKR ").append(String.format("%.2f", student.getHostelFeePaid()))
                    .append("</strong> · Status: <span class=\"badge\">")
                    .append(Html.esc(student.getPaymentStatus())).append("</span></p>");
            if (student.getLastPaymentDate() != null && !student.getLastPaymentDate().isBlank()) {
                sb.append("<p style=\"color:var(--muted);font-size:0.9rem\">Last payment: <strong>")
                        .append(Html.esc(student.getLastPaymentDate())).append("</strong></p>");
            }
        }
        if (paymentHistory != null && !paymentHistory.isEmpty()) {
            PaymentRecord latest = paymentHistory.get(0);
            sb.append("<p style=\"color:var(--muted);font-size:0.9rem\">Latest fee: <strong>")
                    .append(ViewParts.formatFeeMonth(latest.getFeeMonth()))
                    .append("</strong> · PKR ").append(String.format("%.2f", latest.getAmount()))
                    .append(" · ").append(ViewParts.formatDateTime(latest.getTimestamp())).append("</p>");
            sb.append("<p style=\"margin-top:0.35rem\"><a href=\"/student/rooms?view=payment\">View full fee history</a></p>");
        }
        if ("ASSIGNED".equals(bs)) {
            sb.append("<form method=\"post\" action=\"/student/accept-room\"><button type=\"submit\" class=\"btn btn-primary\">Accept Room</button></form>");
        }
        if ("ACCEPTED".equals(bs)) {
            sb.append("<a href=\"/student/rooms?view=payment\" class=\"btn btn-secondary\">Pay Now</a>");
        }
        if (alreadyReviewedHostel && reviewHostelName != null) {
            sb.append("<p style=\"color:#22c55e;font-size:0.9rem;margin-top:1rem\">✓ You reviewed ")
                    .append(Html.esc(reviewHostelName)).append("</p>");
        } else if (canReviewHostel && reviewHostelId != null) {
            sb.append(ReviewViewParts.reviewForm(reviewHostelId, reviewHostelName, "/student/review-submit",
                    "Rate <strong>%s</strong>",
                    false));
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String buildPendingJoin(HostelJoinRequest pendingJoin) {
        if (pendingJoin == null) {
            return "";
        }
        return """
                <div class="card">
                  <h3>Hostel request pending</h3>
                  <p>Waiting for admin approval for hostel <strong>%s</strong>.</p>
                  <form method="post" action="/student/hostel-cancel">
                    <input type="hidden" name="requestId" value="%s"/>
                    <button type="submit" class="btn btn-secondary">Cancel request</button>
                  </form>
                </div>
                """.formatted(Html.esc(pendingJoin.getBuildingId()), Html.esc(pendingJoin.getRequestId()));
    }

    private String buildAvailableHostels(Student student, Room assignedRoom, Boolean booked,
                                         HostelJoinRequest pendingJoin, boolean canRequestHostel,
                                         List<Building> hostels,
                                         Map<String, Double> hostelAvgRatings,
                                         Map<String, Integer> hostelReviewCounts,
                                         Map<String, List<HostelReview>> hostelReviewPreviews) {
        if (assignedRoom != null || Boolean.TRUE.equals(booked) || pendingJoin != null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h3>Available Hostels</h3>");
        if (student != null && !student.isProfileCompleted()) {
            sb.append("<p style=\"color:var(--muted)\">Complete your <a href=\"/student/profile\">Profile</a> first.</p>");
        } else if (student != null && !com.mycompany.pbl.utility.LocationUtils.hasRequiredLocation(student.getPreferredLocation())) {
            sb.append("<p style=\"color:#f59e0b;font-size:0.9rem\">Set location in <a href=\"/student/profile\">Profile</a>.</p>");
        } else if (student != null && student.getPreferredLocation() != null) {
            sb.append("<p style=\"color:var(--muted);font-size:0.85rem\">Location: <strong>")
                    .append(Html.esc(student.getPreferredLocation())).append("</strong></p>");
        }
        if (Html.isEmpty(hostels)) {
            sb.append("<p>No hostels available.</p>");
        } else {
            for (Building h : hostels) {
                sb.append("<div class=\"card\" style=\"margin-top:0.5rem\"><strong>")
                        .append(Html.esc(h.getBuildingName())).append("</strong> ");
                sb.append("<span class=\"badge\">").append(Html.esc(h.getHostelSide())).append("</span> ");
                double avg = hostelAvgRatings != null && h.getBuildingId() != null
                        ? hostelAvgRatings.getOrDefault(h.getBuildingId(), 0.0) : 0.0;
                int count = hostelReviewCounts != null && h.getBuildingId() != null
                        ? hostelReviewCounts.getOrDefault(h.getBuildingId(), 0) : 0;
                sb.append(ReviewViewParts.summaryBadge(avg, count));
                if (h.getLocation() != null && !h.getLocation().isBlank()) {
                    sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin:0.35rem 0 0\">")
                            .append(Html.esc(h.getLocation())).append("</p>");
                }
                if (count > 0 && hostelReviewPreviews != null && h.getBuildingId() != null) {
                    List<HostelReview> previews = hostelReviewPreviews.get(h.getBuildingId());
                    if (previews != null && !previews.isEmpty()) {
                        sb.append("<details style=\"margin-top:.5rem\"><summary style=\"cursor:pointer;color:var(--primary);font-size:0.9rem\">Recent reviews</summary>");
                        sb.append(ReviewViewParts.reviewList(previews, previews.size()));
                        sb.append("</details>");
                    }
                }
                if (h.getAssignedAdminId() != null && !h.getAssignedAdminId().isBlank() && canRequestHostel) {
                    sb.append("<form method=\"post\" action=\"/student/hostel-request\" style=\"margin-top:0.5rem\">");
                    sb.append("<input type=\"hidden\" name=\"buildingId\" value=\"").append(Html.esc(h.getBuildingId())).append("\"/>");
                    sb.append("<button type=\"submit\" class=\"btn btn-primary\">Send Hostel Request</button></form>");
                } else {
                    sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin-top:0.5rem\">Warden not assigned yet — owner must assign a warden before you can request.</p>");
                }
                sb.append("</div>");
            }
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String buildBookedLinks(Boolean booked, Room assignedRoom) {
        if (!Boolean.TRUE.equals(booked) || assignedRoom != null) {
            return "";
        }
        return """
                <div class="card">
                  <p class="badge badge-success">Hostel join approved</p>
                  <p>View <a href="/student/rooms">room suggestions</a>,
                    <a href="/student/roommates">roommate matching</a>, or
                    <a href="/student/skills">skill requests</a>.</p>
                </div>
                """;
    }
}
