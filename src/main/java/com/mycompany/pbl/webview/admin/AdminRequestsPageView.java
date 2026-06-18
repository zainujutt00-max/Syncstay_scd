package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminRequestsPageView extends AbstractJavaPageView {
    public AdminRequestsPageView() {
        super("admin/requests");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<HostelJoinRequest> pendingJoins = Html.model(model, "pendingJoins");
        Map<String, String> joinStudentNames = Html.model(model, "joinStudentNames");
        List<RoommateRequest> roommateRequests = Html.model(model, "roommateRequests");

        StringBuilder content = new StringBuilder();
        content.append("<h3>Hostel join requests</h3>");

        if (Html.isEmpty(pendingJoins)) {
            content.append("<p>No pending join requests.</p>");
        } else {
            for (HostelJoinRequest j : pendingJoins) {
                String name = joinStudentNames != null ? joinStudentNames.get(j.getStudentId()) : j.getStudentId();
                content.append("<div class=\"card\"><p>Student: <strong>").append(Html.esc(name))
                        .append("</strong> <span style=\"color:var(--muted)\">(").append(Html.esc(j.getStudentId()))
                        .append(")</span> → <span>").append(Html.esc(j.getBuildingId()))
                        .append("</span> <span class=\"badge\">").append(Html.esc(j.getHostelType()))
                        .append("</span></p>");
                content.append("""
                        <form method="post" action="/admin/approve-join" style="display:inline">
                          <input type="hidden" name="requestId" value="%s"/>
                          <button class="btn btn-primary">Approve</button>
                        </form>
                        <form method="post" action="/admin/reject-join" style="display:inline">
                          <input type="hidden" name="requestId" value="%s"/>
                          <button class="btn btn-secondary">Reject</button>
                        </form>
                        </div>
                        """.formatted(Html.esc(j.getRequestId()), Html.esc(j.getRequestId())));
            }
        }

        content.append("<h3 style=\"margin-top:2rem\">Roommate requests</h3>");
        content.append("<table><tr><th>From</th><th>To</th><th>Score</th><th>Status</th></tr>");
        if (roommateRequests != null) {
            for (RoommateRequest r : roommateRequests) {
                String rowStyle = r.getStatus() == RoommateRequest.Status.ACCEPTED
                        ? " style=\"background:rgba(34,197,94,0.08)\"" : "";
                content.append("<tr").append(rowStyle).append("><td>").append(Html.esc(r.getSenderId())).append("</td><td>")
                        .append(Html.esc(r.getReceiverId())).append("</td><td>")
                        .append((int) r.getCompatibilityScore()).append("%</td><td>");
                if (r.getStatus() == RoommateRequest.Status.ACCEPTED) {
                    content.append("<span class=\"badge badge-success\">Paired</span>");
                } else {
                    content.append(Html.esc(String.valueOf(r.getStatus())));
                }
                content.append("</td></tr>");
            }
        }
        content.append("</table>");
        if (Html.isEmpty(roommateRequests)) {
            content.append("<p>No roommate requests.</p>");
        }

        String header = PageLayout.wardenHeader(model, "Requests");

        return PageLayout.page(model, "Requests — Warden", header + "<div class=\"container\">" + content + "</div>");
    }
}
