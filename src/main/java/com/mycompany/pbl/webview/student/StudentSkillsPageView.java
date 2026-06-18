package com.mycompany.pbl.webview.student;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentSkillsPageView extends AbstractJavaPageView {
    public StudentSkillsPageView() {
        super("student/skills");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Object pendingCount = model.get("pendingCount");
        String body = StudentViewParts.studentHeader("Skill Exchange", model)
                + "<div class=\"container\">"
                + PageLayout.alerts(model)
                + StudentViewParts.buildSkillsSection(model)
                + "</div>"
                + PageLayout.studentNav("skills", pendingCount);
        return PageLayout.page(model, "Skills — SyncStay", "has-nav", body);
    }
}
