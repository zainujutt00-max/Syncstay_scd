package com.mycompany.pbl.webview.student;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.AppNotification;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentNotificationsPageView extends AbstractJavaPageView {
    public StudentNotificationsPageView() {
        super("student/notifications");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<AppNotification> notifications = Html.model(model, "notifications");
        String activeTab = Html.str(Html.model(model, "activeTab"), "notifications");
        Object pendingCount = model.get("pendingCount");

        StringBuilder content = new StringBuilder();
        if (Html.isEmpty(notifications)) {
            content.append("<p>No notifications yet.</p>");
        } else {
            for (AppNotification n : notifications) {
                content.append("<div class=\"card\"><span class=\"badge\">")
                        .append(Html.esc(String.valueOf(n.getType()))).append("</span>");
                content.append("<p>").append(Html.esc(n.getMessage())).append("</p>");
                content.append("<small style=\"color:var(--muted)\">").append(Html.esc(n.getCreatedAt())).append("</small></div>");
            }
        }

        String header = PageLayout.studentHeader(model, "Notifications");

        String body = header + "<div class=\"container\">" + content + "</div>"
                + PageLayout.studentNav(activeTab, pendingCount);
        return PageLayout.page(model, "Notifications — SyncStay", "has-nav", body);
    }
}
