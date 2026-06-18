package com.mycompany.pbl.webview.superadmin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SuperAdminStudentsPageView extends AbstractJavaPageView {
    public SuperAdminStudentsPageView() {
        super("super-admin/students");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Student> students = Html.model(model, "students");

        StringBuilder content = new StringBuilder();
        content.append("<h3>All Students</h3><table>");
        content.append("<tr><th>Name</th><th>Email</th><th>Gender</th><th>Location</th><th>Room</th><th>Status</th></tr>");

        if (students != null) {
            for (Student s : students) {
                String loc = s.getPreferredLocation() != null ? s.getPreferredLocation() : "—";
                String room = s.getAssignedRoomId() != null ? s.getAssignedRoomId() : "—";
                String status = s.isAccountBlocked() ? "Blocked" : "Active";
                content.append("<tr><td>").append(Html.esc(s.getName())).append("</td><td>")
                        .append(Html.esc(s.getEmail())).append("</td><td>")
                        .append(Html.esc(s.getGender())).append("</td><td>")
                        .append(Html.esc(loc)).append("</td><td>")
                        .append(Html.esc(room)).append("</td><td>")
                        .append(status).append("</td></tr>");
            }
        }
        content.append("</table>");
        if (Html.isEmpty(students)) {
            content.append("<p style=\"color:var(--muted)\">No students registered.</p>");
        }

        return PageLayout.superAdminShell(model, "Students — Super Admin", "Students",
                "students", content.toString());
    }
}
