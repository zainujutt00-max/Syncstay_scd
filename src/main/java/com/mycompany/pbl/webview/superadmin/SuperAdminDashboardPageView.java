package com.mycompany.pbl.webview.superadmin;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminDashboardPageView extends AbstractJavaPageView {
    public SuperAdminDashboardPageView() {
        super("super-admin/dashboard");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Object totalHostels = model.get("totalHostels");
        Object totalWardens = model.get("totalWardens");
        Object totalStudents = model.get("totalStudents");
        Object totalOwners = model.get("totalOwners");
        Object pendingRequestCount = model.get("pendingRequestCount");

        String content = """
                <h3>System Overview</h3>
                <div class="grid" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:1rem;margin-bottom:1.5rem">
                  <div class="card"><strong>Hostels</strong><p>%s</p></div>
                  <div class="card"><strong>Wardens</strong><p>%s</p></div>
                  <div class="card"><strong>Students</strong><p>%s</p></div>
                  <div class="card"><strong>Owners</strong><p>%s</p></div>
                  <div class="card" style="border-left:4px solid #f59e0b">
                    <strong>Pending Requests</strong>
                    <p>%s</p>
                    <a href="/super-admin/requests" class="btn btn-primary" style="margin-top:.5rem;display:inline-block">View Requests</a>
                  </div>
                </div>
                """.formatted(
                Html.esc(totalHostels), Html.esc(totalWardens), Html.esc(totalStudents),
                Html.esc(totalOwners), Html.esc(pendingRequestCount));

        return PageLayout.superAdminShell(model, "Dashboard — SyncStay", "Dashboard",
                "overview", content);
    }
}
