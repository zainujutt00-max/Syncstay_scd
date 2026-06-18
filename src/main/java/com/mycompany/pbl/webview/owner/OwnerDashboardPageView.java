package com.mycompany.pbl.webview.owner;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.model.RequestStatus;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ReviewViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OwnerDashboardPageView extends AbstractJavaPageView {
    public OwnerDashboardPageView() {
        super("owner/dashboard");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> buildings = Html.model(model, "buildings");
        List<HostelRegistrationRequest> myRequests = Html.model(model, "myRequests");
        Map<String, Double> hostelAvgRatings = Html.model(model, "hostelAvgRatings");
        Map<String, Integer> hostelReviewCounts = Html.model(model, "hostelReviewCounts");
        Map<String, List<HostelReview>> hostelReviews = Html.model(model, "hostelReviews");

        int hostelCount = buildings != null ? buildings.size() : 0;
        long registrationPending = myRequests != null
                ? myRequests.stream().filter(r -> r.getStatus() == RequestStatus.PENDING).count()
                : 0;

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append("""
                <h3>Owner Overview</h3>
                <div class="grid" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:1rem;margin-bottom:1.5rem">
                  <div class="card"><strong>My Hostels</strong><p>%s</p>
                    <a href="/owner/hostels" class="btn btn-secondary" style="margin-top:.5rem;display:inline-block">View Hostels</a></div>
                  <div class="card"><strong>Hostel Registrations Pending</strong><p>%s</p>
                    <a href="/owner/requests" class="btn btn-secondary" style="margin-top:.5rem;display:inline-block">Track Status</a></div>
                </div>
                """.formatted(hostelCount, registrationPending));

        content.append("<h3>Student Reviews</h3>");
        content.append("<h3>Reviews</h3>");
        if (Html.isEmpty(buildings)) {
            content.append("<p style=\"color:var(--muted)\">No hostels yet.</p>");
        } else {
            for (Building b : buildings) {
                double avg = hostelAvgRatings != null && b.getBuildingId() != null
                        ? hostelAvgRatings.getOrDefault(b.getBuildingId(), 0.0) : 0.0;
                int count = hostelReviewCounts != null && b.getBuildingId() != null
                        ? hostelReviewCounts.getOrDefault(b.getBuildingId(), 0) : 0;
                content.append("<div class=\"card\" style=\"margin-bottom:1rem\"><strong>")
                        .append(Html.esc(b.getBuildingName())).append("</strong> ");
                content.append(ReviewViewParts.summaryBadge(avg, count));
                if (hostelReviews != null && b.getBuildingId() != null) {
                    content.append(ReviewViewParts.reviewList(hostelReviews.get(b.getBuildingId()), 3));
                }
                content.append("</div>");
            }
        }

        return PageLayout.ownerShell(model, "Dashboard — SyncStay", "Dashboard", "overview", content.toString());
    }
}
