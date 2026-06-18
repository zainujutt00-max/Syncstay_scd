package com.mycompany.pbl.webview.owner;

import java.util.List;
import java.util.Map;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.utility.HostelLayoutUtils;
import com.mycompany.pbl.webview.Html;

public final class OwnerViewParts {
    private OwnerViewParts() {
    }

    public static String buildingCard(Building b) {
        return buildingCard(b, List.of(), Map.of());
    }

    public static String buildingCard(Building b, List<HostelJoinRequest> pendingWardenRequests) {
        return buildingCard(b, pendingWardenRequests, Map.of());
    }

    public static String buildingCard(Building b, List<HostelJoinRequest> pendingWardenRequests,
                                      java.util.Map<String, String> wardenNames) {
        boolean hasWarden = b.getAssignedAdminId() != null && !b.getAssignedAdminId().isBlank();

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"");
        if (hasWarden) {
            sb.append(" style=\"border-left:4px solid #22c55e\"");
        } else {
            sb.append(" style=\"border-left:4px solid #fef3c7\"");
        }
        sb.append(">");

        sb.append("<strong>").append(Html.esc(b.getBuildingName())).append("</strong> ");
        if ("Unassigned".equals(b.getHostelSide())) {
            sb.append("<span class=\"badge\">Type pending</span>");
        } else {
            sb.append("<span class=\"badge\">").append(Html.esc(b.getHostelSide())).append("</span>");
        }
        if (hasWarden) {
            sb.append(" <span class=\"badge\" style=\"background:#dcfce7;color:#166534\">Warden assigned</span>");
        } else {
            sb.append(" <span class=\"badge\" style=\"background:#fef3c7;color:#92400e\">No warden</span>");
        }

        String loc = b.getLocation() != null ? b.getLocation() : "N/A";
        sb.append("<p>Location: ").append(Html.esc(loc)).append(", Rent/month: PKR ")
                .append(b.getRentPerMonth()).append("</p>");
        sb.append("<p>Floors: ").append(b.getTotalFloors())
                .append(" (max ").append(b.getRoomsPerFloor()).append(" rooms on busiest floor)</p>");

        if (hasWarden) {
            sb.append("<p><strong>Assigned warden:</strong> ").append(Html.esc(b.getAssignedAdminId())).append("</p>");
        } else if (pendingWardenRequests != null && !pendingWardenRequests.isEmpty()) {
            sb.append("<p style=\"margin-top:0.75rem\"><strong>Pending warden requests:</strong></p>");
            for (HostelJoinRequest req : pendingWardenRequests) {
                if (!b.getBuildingId().equals(req.getBuildingId())) {
                    continue;
                }
                sb.append("<div style=\"margin:0.5rem 0;padding:0.5rem;background:var(--surface-alt);border-radius:8px\">");
                sb.append("<span class=\"badge\">")
                        .append(Html.esc(wardenNames != null
                                ? wardenNames.getOrDefault(req.getRequestId(), req.getStudentId())
                                : req.getStudentId()))
                        .append("</span> ");
                sb.append("<form method=\"post\" action=\"/owner/approve-warden-request\" style=\"display:inline;margin-left:0.5rem\">");
                sb.append("<input type=\"hidden\" name=\"requestId\" value=\"").append(Html.esc(req.getRequestId())).append("\"/>");
                sb.append("<button type=\"submit\" class=\"btn btn-primary\" style=\"padding:0.25rem 0.75rem;font-size:0.85rem\">Approve</button>");
                sb.append("</form> ");
                sb.append("<form method=\"post\" action=\"/owner/reject-warden-request\" style=\"display:inline\">");
                sb.append("<input type=\"hidden\" name=\"requestId\" value=\"").append(Html.esc(req.getRequestId())).append("\"/>");
                sb.append("<button type=\"submit\" class=\"btn btn-secondary\" style=\"padding:0.25rem 0.75rem;font-size:0.85rem\">Reject</button>");
                sb.append("</form></div>");
            }
        }

        sb.append("</div>");
        return sb.toString();
    }

    public static String hostelRegistrationCard(HostelRegistrationRequest r) {
        String loc = r.getLocation() != null ? r.getLocation() : "N/A";
        return "<div class=\"card\"><strong>" + Html.esc(r.getBuildingName())
                + "</strong><p>Side: " + Html.esc(r.getHostelSide())
                + ", Rent/month: PKR " + r.getRentPerMonth()
                + ", Location: " + Html.esc(loc) + "</p>"
                + "<p>Rooms: " + Html.esc(layoutDescription(r)) + "</p>"
                + "<span class=\"badge\">" + Html.esc(String.valueOf(r.getStatus()))
                + "</span></div>";
    }

    private static String layoutDescription(HostelRegistrationRequest r) {
        if (r.getFloorRoomLayout() != null && !r.getFloorRoomLayout().isBlank()) {
            return HostelLayoutUtils.describeLayout(r.getFloorRoomLayout());
        }
        return HostelLayoutUtils.describeLayout(
                HostelLayoutUtils.toLayout(java.util.Collections.nCopies(r.getFloors(), r.getRoomsPerFloor())));
    }
}
