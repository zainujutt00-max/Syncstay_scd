package com.mycompany.pbl.webview.superadmin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.OwnerAccount;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminOwnersPageView extends AbstractJavaPageView {
    public SuperAdminOwnersPageView() {
        super("super-admin/owners");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<OwnerAccount> owners = Html.model(model, "owners");
        Map<String, ?> ownerHostelCounts = Html.model(model, "ownerHostelCounts");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append("<h3>Owner Accounts</h3>");

        if (Html.isEmpty(owners)) {
            content.append("<p style=\"color:var(--muted)\">No owner accounts yet.</p>");
        } else {
            for (OwnerAccount o : owners) {
                int count = Html.mapCount(ownerHostelCounts, o.getOwnerId());
                content.append("<div class=\"card\"><strong>").append(Html.esc(o.getDisplayName()))
                        .append("</strong> <span class=\"badge badge-success\">Active</span>");
                content.append("<p>").append(Html.esc(o.getEmail())).append("</p>")
                        .append("<p style=\"color:var(--muted);font-size:0.85rem\">Hostels: ")
                        .append(count).append("</p></div>");
            }
        }

        return PageLayout.superAdminShell(model, "Owners — Super Admin", "Owners",
                "owners", content.toString());
    }
}
