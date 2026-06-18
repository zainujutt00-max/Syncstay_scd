package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminHostelRequestsPageView extends AbstractJavaPageView {
    public AdminHostelRequestsPageView() {
        super("admin/hostel-requests");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> available = Html.model(model, "availableHostels");
        List<HostelJoinRequest> pending = Html.model(model, "pendingWardenRequests");
        Map<String, String> buildingNames = Html.model(model, "buildingNames");

        StringBuilder availableCards = new StringBuilder();
        if (Html.isEmpty(available)) {
            availableCards.append("<p class=\"empty-state\">No unassigned hostels available right now.</p>");
        } else {
            for (Building b : available) {
                String loc = b.getLocation() != null ? b.getLocation() : "N/A";
                availableCards.append("<div class=\"card\" style=\"margin-bottom:1rem\">");
                availableCards.append("<strong>").append(Html.esc(b.getBuildingName())).append("</strong> ");
                availableCards.append("<span class=\"badge\">").append(Html.esc(b.getHostelSide())).append("</span>");
                availableCards.append("<p>Location: ").append(Html.esc(loc))
                        .append(" · Rent/month: PKR ").append(b.getRentPerMonth()).append("</p>");
                availableCards.append("<form method=\"post\" action=\"/admin/hostel-request\" style=\"margin-top:0.75rem\">");
                availableCards.append("<input type=\"hidden\" name=\"buildingId\" value=\"")
                        .append(Html.esc(b.getBuildingId())).append("\"/>");
                availableCards.append("<button type=\"submit\" class=\"btn btn-primary\">Request assignment</button>");
                availableCards.append("</form></div>");
            }
        }

        StringBuilder pendingCards = new StringBuilder();
        if (Html.isEmpty(pending)) {
            pendingCards.append("<p class=\"empty-state\">No pending requests.</p>");
        } else {
            for (HostelJoinRequest r : pending) {
                String name = buildingNames != null && r.getBuildingId() != null
                        ? buildingNames.getOrDefault(r.getBuildingId(), r.getBuildingId())
                        : r.getBuildingId();
                pendingCards.append("<div class=\"card\" style=\"margin-bottom:0.75rem\">");
                pendingCards.append("<strong>").append(Html.esc(name)).append("</strong> ");
                pendingCards.append("<span class=\"badge\">Pending</span></div>");
            }
        }

        String content = ViewParts.adminTabs("hostel-requests")
                + PageLayout.alerts(model)
                + """
                <div class="grid-2">
                  <div class="card">
                    <h3>Request a Hostel</h3>
                    <p style="color:var(--muted);font-size:0.9rem;margin-bottom:1rem">
                      Choose an unassigned hostel. The owner will approve or reject your request.
                    </p>
                    %s
                  </div>
                  <div class="card">
                    <h3>Your Pending Requests</h3>
                    %s
                  </div>
                </div>
                """.formatted(availableCards, pendingCards);

        String header = PageLayout.wardenHeader(model, "Request Hostel");
        return PageLayout.page(model, "Request Hostel — SyncStay", header + "<div class=\"container\">" + content + "</div>");
    }
}
