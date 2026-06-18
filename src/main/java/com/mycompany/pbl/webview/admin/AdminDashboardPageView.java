package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ReviewViewParts;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminDashboardPageView extends AbstractJavaPageView {
    public AdminDashboardPageView() {
        super("admin/dashboard");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> buildings = Html.model(model, "buildings");
        List<?> pendingJoins = Html.model(model, "pendingJoins");
        Map<String, Double> hostelAvgRatings = Html.model(model, "hostelAvgRatings");
        Map<String, Integer> hostelReviewCounts = Html.model(model, "hostelReviewCounts");
        Map<String, List<HostelReview>> hostelReviews = Html.model(model, "hostelReviews");

        StringBuilder hostels = new StringBuilder();
        if (Html.isEmpty(buildings)) {
            hostels.append("<p>No hostel assigned yet.</p>");
            hostels.append("<p><a href=\"/admin/hostel-requests\" class=\"btn btn-primary\">Request a hostel from owner</a></p>");
        } else {
            for (Building b : buildings) {
                double avg = hostelAvgRatings != null && b.getBuildingId() != null
                        ? hostelAvgRatings.getOrDefault(b.getBuildingId(), 0.0) : 0.0;
                int count = hostelReviewCounts != null && b.getBuildingId() != null
                        ? hostelReviewCounts.getOrDefault(b.getBuildingId(), 0) : 0;
                hostels.append("<div style=\"margin-bottom:1rem\">");
                hostels.append("<p><strong>").append(Html.esc(b.getBuildingName()))
                        .append("</strong> <span class=\"badge\">").append(Html.esc(b.getHostelSide()))
                        .append("</span></p>");
                hostels.append("<p style=\"color:var(--muted);font-size:0.85rem;margin:.25rem 0\">")
                        .append(ReviewViewParts.summary(avg, count)).append("</p>");
                if (hostelReviews != null && b.getBuildingId() != null) {
                    hostels.append(ReviewViewParts.reviewList(hostelReviews.get(b.getBuildingId()), 3));
                }
                hostels.append("</div>");
            }
        }

        int pendingCount = pendingJoins != null ? pendingJoins.size() : 0;

        String content = ViewParts.adminTabs("overview")
                + """
                <div class="grid-2">
                  <div class="card">
                    <h3>My Hostels &amp; Reviews</h3>
                    %s
                  </div>
                  <div class="card">
                    <h3>Pending Join Requests</h3>
                    <p>%d pending</p>
                    <a href="/admin/requests" class="btn btn-primary">Review</a>
                  </div>
                </div>
                """.formatted(hostels, pendingCount);

        String header = PageLayout.wardenHeader(model, "Dashboard");

        return PageLayout.page(model, "Warden — SyncStay", header + "<div class=\"container\">" + content + "</div>");
    }
}
