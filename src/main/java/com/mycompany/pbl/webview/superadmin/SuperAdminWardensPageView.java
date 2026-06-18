package com.mycompany.pbl.webview.superadmin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminWardensPageView extends AbstractJavaPageView {
    public SuperAdminWardensPageView() {
        super("super-admin/wardens");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<AdminAccount> allAdmins = Html.model(model, "allAdmins");
        Map<String, String> wardenHostels = Html.model(model, "wardenHostels");

        StringBuilder content = new StringBuilder();
        content.append("<h3>Active wardens</h3>");
        content.append("<table><tr><th>Name</th><th>Email</th><th>Side</th><th>Hostel</th></tr>");

        boolean anyApproved = false;
        if (allAdmins != null) {
            for (AdminAccount a : allAdmins) {
                if (!a.isApproved()) {
                    continue;
                }
                anyApproved = true;
                String side = a.getHostelSide() != null ? a.getHostelSide() : "Unassigned";
                String hostel = "—";
                if (wardenHostels != null && a.getEmail() != null) {
                    String h = wardenHostels.get(a.getEmail());
                    if (h != null) {
                        hostel = h;
                    }
                }
                content.append("<tr><td>").append(Html.esc(a.getDisplayName())).append("</td><td>")
                        .append(Html.esc(a.getEmail())).append("</td><td>")
                        .append(Html.esc(side)).append("</td><td>")
                        .append(Html.esc(hostel)).append("</td></tr>");
            }
        }
        content.append("</table>");
        if (Html.isEmpty(allAdmins) || !anyApproved) {
            content.append("<p style=\"color:var(--muted)\">No wardens yet.</p>");
        }

        return PageLayout.superAdminShell(model, "Wardens — Super Admin", "Wardens",
                "wardens", content.toString());
    }
}
