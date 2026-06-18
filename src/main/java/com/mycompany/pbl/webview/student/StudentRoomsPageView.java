package com.mycompany.pbl.webview.student;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoomPreferenceRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.PaymentRecord;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentRoomsPageView extends AbstractJavaPageView {
    public StudentRoomsPageView() {
        super("student/rooms");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String view = Html.str(Html.model(model, "view"), "suggested");
        Object pendingCount = model.get("pendingCount");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append(buildTabs(view));
        content.append(switch (view) {
            case "assigned" -> buildAssigned(model);
            case "payment" -> buildPayment(model);
            default -> buildSuggested(model);
        });

        String body = StudentViewParts.studentHeader("Rooms", model)
                + "<div class=\"container\">" + content + "</div>"
                + PageLayout.studentNav("rooms", pendingCount);
        return PageLayout.page(model, "Rooms — SyncStay", "has-nav", body);
    }

    private String buildTabs(String view) {
        return """
                <div class="tabs">
                  <a href="/student/rooms?view=suggested"%s>Suggested</a>
                  <a href="/student/rooms?view=assigned"%s>Assigned</a>
                  <a href="/student/rooms?view=payment"%s>Payment</a>
                </div>
                <p style="color:var(--muted);font-size:0.9rem;margin-bottom:1rem">
                  <a href="/student/roommates">Roommate matching</a> ·
                  <a href="/student/skills">Skill requests</a>
                </p>
                """.formatted(
                ViewParts.activeClass(view, "suggested"),
                ViewParts.activeClass(view, "assigned"),
                ViewParts.activeClass(view, "payment"));
    }

    private String buildSuggested(Map<String, ?> model) {
        Student student = Html.model(model, "student");
        Boolean booked = Html.model(model, "booked");
        List<Room> recommended = Html.model(model, "recommended");
        List<RoomPreferenceRequest> sentRoomRequests = Html.model(model, "sentRoomRequests");
        Room assignedRoom = Html.model(model, "assignedRoom");

        StringBuilder sb = new StringBuilder("<section>");
        if (assignedRoom != null || (student != null && student.getAssignedRoomId() != null && !student.getAssignedRoomId().isBlank())) {
            sb.append("<div class=\"card\" style=\"border-left:4px solid #22c55e\">");
            sb.append("<h3 style=\"margin:0 0 .5rem\">Room already assigned</h3>");
            sb.append("<p style=\"margin:0;color:var(--muted)\">Room suggestions are hidden once you have a room. ");
            sb.append("<a href=\"/student/rooms?view=assigned\">View assigned room</a>.</p></div>");
            sb.append("</section>");
            return sb.toString();
        }
        if (student != null && !student.isProfileCompleted()) {
            sb.append("<p style=\"color:var(--muted);font-size:0.9rem\">Complete your profile first to see room suggestions.</p>");
        }
        if (student != null && student.isProfileCompleted() && !Boolean.TRUE.equals(booked)) {
            sb.append("<p style=\"color:var(--muted);font-size:0.9rem\">Room suggestions appear after your hostel join request is approved.</p>");
        }
        if (Boolean.TRUE.equals(booked) && student != null && student.isProfileCompleted()) {
            sb.append("<p style=\"color:var(--muted);margin-bottom:1rem\">Rooms shown match your monthly budget (PKR ")
                    .append((long) student.getBudget()).append(") and required amenities. Request one you like.</p>");
        }
        Map<String, Double> roomCosts = Html.model(model, "roomCosts");
        if (recommended != null && !recommended.isEmpty()) {
            for (Room r : recommended) {
                sb.append("<div class=\"card\"><strong>").append(Html.esc(r.getRoomId())).append("</strong> ");
                sb.append("<span class=\"badge\">").append(Html.esc(r.getHostelSide())).append("</span>");
                sb.append("<p>Floor ").append(r.getFloorNumber()).append(", capacity ").append(r.getCapacity()).append("</p>");
                if (roomCosts != null && roomCosts.containsKey(r.getRoomId())) {
                    sb.append("<p style=\"color:var(--muted);font-size:0.9rem\">Monthly price: PKR ")
                            .append(String.format("%.0f", roomCosts.get(r.getRoomId()))).append("</p>");
                }
                if (r.isAvailable()) {
                    sb.append("<span class=\"badge badge-success\">Available</span> ");
                    if (student != null && hasPendingForRoom(sentRoomRequests, r.getRoomId())) {
                        sb.append("<span class=\"badge badge-pending\">Request pending</span>");
                    } else if (student != null) {
                        sb.append("""
                                <form method="post" action="/student/room-request" style="margin-top:0.75rem">
                                  <input type="hidden" name="roomId" value="%s"/>
                                  <button class="btn btn-primary" type="submit">Request this room</button>
                                </form>
                                """.formatted(Html.esc(r.getRoomId())));
                    }
                }
                sb.append("</div>");
            }
        } else if (Boolean.TRUE.equals(booked) && student != null && student.isProfileCompleted()) {
            sb.append("<p>No rooms match your budget and amenities right now. Try raising your budget in ");
            sb.append("<a href=\"/student/profile\">Profile</a> or ask the warden to update room amenities.</p>");
        }

        if (sentRoomRequests != null && !sentRoomRequests.isEmpty()) {
            sb.append("<h3 style=\"margin-top:1.5rem\">Your room requests</h3>");
            for (RoomPreferenceRequest req : sentRoomRequests) {
                sb.append("<div class=\"card\"><strong>").append(Html.esc(req.getRoomId())).append("</strong> ");
                sb.append("<span class=\"badge\">").append(Html.esc(String.valueOf(req.getStatus()))).append("</span>");
                if (req.getStatus() == RoomPreferenceRequest.Status.PENDING) {
                    sb.append("<form method=\"post\" action=\"/student/room-request/cancel\" style=\"margin-top:0.5rem\">");
                    sb.append("<input type=\"hidden\" name=\"requestId\" value=\"").append(Html.esc(req.getRequestId())).append("\"/>");
                    sb.append("<button class=\"btn btn-secondary\" type=\"submit\">Cancel request</button></form>");
                }
                sb.append("</div>");
            }
        }
        sb.append("</section>");
        return sb.toString();
    }

    private static boolean hasPendingForRoom(List<RoomPreferenceRequest> requests, String roomId) {
        if (requests == null) {
            return false;
        }
        return requests.stream()
                .anyMatch(r -> roomId.equals(r.getRoomId())
                        && r.getStatus() == RoomPreferenceRequest.Status.PENDING);
    }

    private String buildAssigned(Map<String, ?> model) {
        Room assignedRoom = Html.model(model, "assignedRoom");
        BookingStatus bookingStatus = Html.model(model, "bookingStatus");
        if (bookingStatus == null) {
            bookingStatus = BookingStatus.NONE;
        }
        String bs = bookingStatus.name();
        StringBuilder sb = new StringBuilder("<section>");
        if (assignedRoom != null) {
            sb.append("<div class=\"card\"><h3>Assigned room</h3>");
            sb.append("<p>").append(Html.esc(assignedRoom.getRoomId())).append(" — ").append(Html.esc(assignedRoom.getStatus())).append("</p>");
            sb.append("<p>Booking: ").append(Html.esc(bs)).append("</p>");
            if ("ASSIGNED".equals(bs)) {
                sb.append("<form method=\"post\" action=\"/student/accept-room\"><button class=\"btn btn-primary\" type=\"submit\">Accept assignment</button></form>");
            }
            if ("ACCEPTED".equals(bs)) {
                sb.append("<a href=\"/student/rooms?view=payment\" class=\"btn btn-secondary\">Go to payment</a>");
            }
            sb.append("</div>");
        } else {
            sb.append("<p class=\"card\" style=\"color:var(--muted)\">No room assigned yet. Request a matching room from Suggested or wait for warden assignment.</p>");
        }
        sb.append("</section>");
        return sb.toString();
    }

    private String buildPayment(Map<String, ?> model) {
        Room assignedRoom = Html.model(model, "assignedRoom");
        Student student = Html.model(model, "student");
        BookingStatus bookingStatus = Html.model(model, "bookingStatus");
        List<PaymentRecord> paymentHistory = Html.model(model, "paymentHistory");
        Double roomMonthlyRent = Html.model(model, "roomMonthlyRent");
        if (bookingStatus == null) {
            bookingStatus = BookingStatus.NONE;
        }
        String bs = bookingStatus.name();
        String currentMonth = ViewParts.currentFeeMonthValue();
        double defaultAmount = roomMonthlyRent != null && roomMonthlyRent > 0
                ? roomMonthlyRent
                : (student != null ? student.getOutstandingBalance() : 0);
        StringBuilder sb = new StringBuilder("<section><div class=\"card\"><h3>Hostel payment</h3>");
        if (assignedRoom != null) {
            sb.append("<p>Room: <strong>").append(Html.esc(assignedRoom.getRoomId())).append("</strong></p>");
        }
        if (roomMonthlyRent != null && roomMonthlyRent > 0) {
            sb.append("<p>Monthly room rent: <strong>PKR ")
                    .append(String.format("%.2f", roomMonthlyRent))
                    .append("</strong></p>");
        }
        sb.append("<p>Booking: ").append(Html.esc(bs)).append("</p>");
        if ("ACCEPTED".equals(bs) || "PAID".equals(bs)) {
            sb.append("""
                    <form method="post" action="/student/payment">
                      <label>Fee month <span style="color:#f59e0b">*</span></label>
                      <input name="feeMonth" type="month" required value="%s"/>
                      <label>Amount (monthly room rent)</label>
                      <input name="amount" type="number" min="0" step="0.01" value="%s"/>
                      <label>Payment method</label>
                      <select name="paymentMethod">
                        <option value="Cash">Cash</option>
                        <option value="Bank Transfer">Bank Transfer</option>
                        <option value="Mobile Wallet">Mobile Wallet</option>
                        <option value="Card">Card</option>
                      </select>
                      <button class="btn btn-primary" type="submit">Pay now</button>
                    </form>
                    """.formatted(currentMonth, String.format("%.2f", defaultAmount)));
        }
        if ("CONFIRMED".equals(bs)) {
            sb.append("<p class=\"badge badge-success\">Booking confirmed</p>");
        }
        if ("ASSIGNED".equals(bs)) {
            sb.append("<p style=\"color:var(--muted)\">Accept your room assignment first from the Assigned tab.</p>");
        }
        sb.append("</div>");

        sb.append(ViewParts.studentFeeDuesSummary(student, roomMonthlyRent));
        sb.append("<div class=\"card\" style=\"margin-top:1rem\"><h3>Fee history</h3>");
        sb.append(ViewParts.paymentHistoryTable(paymentHistory));
        sb.append("</div></section>");
        return sb.toString();
    }
}
