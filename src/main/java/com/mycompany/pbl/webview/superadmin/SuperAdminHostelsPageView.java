package com.mycompany.pbl.webview.superadmin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ReviewViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminHostelsPageView extends AbstractJavaPageView {
    public SuperAdminHostelsPageView() {
        super("super-admin/hostels");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> hostels = Html.model(model, "hostels");
        Map<String, Double> hostelAvgRatings = Html.model(model, "hostelAvgRatings");
        Map<String, Integer> hostelReviewCounts = Html.model(model, "hostelReviewCounts");

        StringBuilder content = new StringBuilder();
        content.append("""
                <h3>Approved hostels</h3>
                <table>
                  <tr><th>Name</th><th>Side</th><th>Rating</th><th>Monthly Rent</th><th>Location</th><th>Owner</th><th>Warden</th></tr>
                """);

        if (hostels != null) {
            for (Building h : hostels) {
                String loc = h.getLocation() != null ? h.getLocation() : "—";
                String owner = h.getOwnerId() != null ? h.getOwnerId() : "—";
                String warden = h.getAssignedAdminId() != null ? h.getAssignedAdminId() : "Unassigned";
                double avg = hostelAvgRatings != null && h.getBuildingId() != null
                        ? hostelAvgRatings.getOrDefault(h.getBuildingId(), 0.0) : 0.0;
                int count = hostelReviewCounts != null && h.getBuildingId() != null
                        ? hostelReviewCounts.getOrDefault(h.getBuildingId(), 0) : 0;
                String ratingCell = count > 0
                        ? ReviewViewParts.summary(avg, count)
                        : "No reviews";
                content.append("<tr><td>").append(Html.esc(h.getBuildingName())).append("</td><td>")
                        .append(Html.esc(h.getHostelSide())).append("</td><td>")
                        .append(Html.esc(ratingCell)).append("</td><td>PKR ")
                        .append(h.getRentPerMonth()).append("</td><td>")
                        .append(Html.esc(loc)).append("</td><td>")
                        .append(Html.esc(owner)).append("</td><td>")
                        .append(Html.esc(warden)).append("</td></tr>");
            }
        }
        content.append("</table>");
        if (Html.isEmpty(hostels)) {
            content.append("<p style=\"color:var(--muted)\">No approved hostels yet.</p>");
        }

        return PageLayout.superAdminShell(model, "Hostels — Super Admin", "Hostels",
                "hostels", content.toString());
    }
}
