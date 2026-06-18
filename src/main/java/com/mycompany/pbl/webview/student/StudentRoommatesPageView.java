package com.mycompany.pbl.webview.student;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentRoommatesPageView extends AbstractJavaPageView {
    public StudentRoommatesPageView() {
        super("student/roommates");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Object pendingCount = model.get("pendingCount");
        String body = StudentViewParts.studentHeader("Roommate Matching", model)
                + "<div class=\"container\">"
                + PageLayout.alerts(model)
                + StudentViewParts.buildRoommatesSection(model)
                + "</div>"
                + PageLayout.studentNav("roommates", pendingCount);
        return PageLayout.page(model, "Roommates — SyncStay", "has-nav", body);
    }
}
