package com.mycompany.pbl.webview.owner;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OwnerHostelsPageView extends AbstractJavaPageView {
    public OwnerHostelsPageView() {
        super("owner/hostels");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> buildings = Html.model(model, "buildings");
        List<HostelJoinRequest> pendingWardenRequests = Html.model(model, "pendingWardenRequests");
        java.util.Map<String, String> wardenNames = Html.model(model, "wardenNames");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append("<h3>My Hostels</h3>");

        if (Html.isEmpty(buildings)) {
            content.append("<div class=\"card\">No approved hostels yet. ")
                    .append("<a href=\"/owner/hostels/add\">Register a new hostel</a>.</div>");
        } else {
            Map<String, Double> hostelAvgRatings = Html.model(model, "hostelAvgRatings");
            Map<String, Integer> hostelReviewCounts = Html.model(model, "hostelReviewCounts");
            for (Building b : buildings) {
                int count = hostelReviewCounts != null && b.getBuildingId() != null
                        ? hostelReviewCounts.getOrDefault(b.getBuildingId(), 0) : 0;
                content.append(OwnerViewParts.buildingCard(b, pendingWardenRequests, wardenNames));
                if (count > 0) {
                    content.append("<p style=\"margin:-0.5rem 0 1rem 0.5rem;font-size:0.85rem;color:var(--muted)\">")
                            .append("<a href=\"/owner/dashboard\">View reviews on Dashboard</a></p>");
                }
            }
        }

        return PageLayout.ownerShell(model, "Hostels — Owner", "Hostels", "hostels", content.toString());
    }
}
