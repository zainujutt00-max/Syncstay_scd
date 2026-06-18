package com.mycompany.pbl.webview.owner;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.utility.HostelLayoutUtils;
import com.mycompany.pbl.webview.Html;

public final class OwnerViewParts {
    private OwnerViewParts() {
    }

    public static String buildingCard(Building b) {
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
