package com.mycompany.pbl.webview.superadmin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.utility.HostelLayoutUtils;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminRequestsPageView extends AbstractJavaPageView {
    public SuperAdminRequestsPageView() {
        super("super-admin/requests");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<AdminAccount> pendingAdmins = Html.model(model, "pendingAdmins");
        List<HostelRegistrationRequest> pendingOwnerHostelRequests = Html.model(model, "pendingOwnerHostelRequests");

        StringBuilder content = new StringBuilder();

        content.append("<h3>Warden Registration Requests");
        if (pendingAdmins != null && !pendingAdmins.isEmpty()) {
            content.append(" <span class=\"badge badge-pending\">").append(pendingAdmins.size()).append("</span>");
        }
        content.append("</h3>");

        if (Html.isEmpty(pendingAdmins)) {
            content.append("<p class=\"empty-state\">No pending warden registration requests.</p>");
        } else {
            for (AdminAccount a : pendingAdmins) {
                content.append("<div class=\"card\" style=\"border-left:4px solid #f59e0b\">");
                content.append("<strong>").append(Html.esc(a.getDisplayName())).append("</strong>");
                content.append(" <span class=\"badge badge-pending\" style=\"margin-left:.5rem\">Pending</span>");
                content.append("<p style=\"color:var(--muted);margin:.25rem 0\">").append(Html.esc(a.getEmail())).append("</p>");
                if (a.getHostelSide() != null) {
                    content.append("<p>Side: ").append(Html.esc(a.getHostelSide())).append("</p>");
                }
                if (a.getManagedByOwnerId() != null) {
                    content.append("<p>Created by owner: ").append(Html.esc(a.getManagedByOwnerId())).append("</p>");
                }
                String adminId = String.valueOf(a.getAdminId());
                content.append("""
                        <div style="display:flex;gap:.75rem;margin-top:.75rem">
                          <form method="post" action="/super-admin/admin/approve" style="display:inline">
                            <input type="hidden" name="adminId" value="%s"/>
                            <button class="btn btn-primary" type="submit">Approve</button>
                          </form>
                          <form method="post" action="/super-admin/admin/reject" style="display:inline"
                                onsubmit="return confirm('Reject this warden registration?')">
                            <input type="hidden" name="adminId" value="%s"/>
                            <button class="btn btn-secondary" type="submit">Reject</button>
                          </form>
                        </div>
                        </div>
                        """.formatted(Html.esc(adminId), Html.esc(adminId)));
            }
        }

        content.append("<h3 style=\"margin-top:2rem\">Hostel Registration Requests");
        if (pendingOwnerHostelRequests != null && !pendingOwnerHostelRequests.isEmpty()) {
            content.append(" <span class=\"badge badge-pending\">").append(pendingOwnerHostelRequests.size()).append("</span>");
        }
        content.append("</h3>");

        if (Html.isEmpty(pendingOwnerHostelRequests)) {
            content.append("<p style=\"color:var(--muted)\">No pending hostel registration requests.</p>");
        } else {
            for (HostelRegistrationRequest req : pendingOwnerHostelRequests) {
                String loc = req.getLocation() != null ? req.getLocation() : "N/A";
                content.append("<div class=\"card\" style=\"border-left:4px solid #6366f1\">");
                content.append("<strong>").append(Html.esc(req.getBuildingName())).append("</strong> ");
                content.append("<span class=\"badge\">").append(Html.esc(req.getHostelSide())).append("</span> ");
                content.append("<span class=\"badge badge-pending\" style=\"margin-left:.5rem\">Pending</span>");
                content.append("<p>Owner: <span>").append(Html.esc(req.getOwnerName())).append("</span> (")
                        .append(Html.esc(req.getOwnerEmail())).append(")</p>");
                content.append("<p>Side: ").append(Html.esc(req.getHostelSide()))
                        .append(", Rooms: ").append(Html.esc(layoutDescription(req))).append("</p>");
                content.append("<p>Monthly rent: PKR ").append(req.getRentPerMonth())
                        .append(", Location: ").append(Html.esc(loc)).append("</p>");
                content.append("""
                        <div style="display:flex;gap:.75rem;margin-top:.75rem">
                          <form method="post" action="/super-admin/owner-hostel/approve" style="display:inline">
                            <input type="hidden" name="requestId" value="%s"/>
                            <button class="btn btn-primary" type="submit">Approve</button>
                          </form>
                          <form method="post" action="/super-admin/owner-hostel/reject" style="display:inline"
                                onsubmit="return confirm('Reject this hostel registration?')">
                            <input type="hidden" name="requestId" value="%s"/>
                            <button class="btn btn-secondary" type="submit">Reject</button>
                          </form>
                        </div>
                        </div>
                        """.formatted(Html.esc(req.getRequestId()), Html.esc(req.getRequestId())));
            }
        }

        return PageLayout.superAdminShell(model, "Requests — Super Admin", "Requests",
                "requests", content.toString());
    }

    private static String layoutDescription(HostelRegistrationRequest req) {
        if (req.getFloorRoomLayout() != null && !req.getFloorRoomLayout().isBlank()) {
            return HostelLayoutUtils.describeLayout(req.getFloorRoomLayout());
        }
        return HostelLayoutUtils.describeLayout(
                HostelLayoutUtils.toLayout(java.util.Collections.nCopies(req.getFloors(), req.getRoomsPerFloor())));
    }
}
