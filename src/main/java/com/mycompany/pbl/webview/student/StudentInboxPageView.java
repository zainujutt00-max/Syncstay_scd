package com.mycompany.pbl.webview.student;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.InboxItem;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentInboxPageView extends AbstractJavaPageView {
    public StudentInboxPageView() {
        super("student/inbox");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Student student = Html.model(model, "student");
        String inboxTab = Html.str(Html.model(model, "inboxTab"), "incoming");
        String inboxFilter = Html.str(Html.model(model, "inboxFilter"), "all");
        List<InboxItem> items = Html.model(model, "items");
        Object pendingCount = model.get("pendingCount");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));
        content.append("""
                <div class="tabs inbox-tabs">
                  <a href="/student/inbox?tab=incoming&filter=%s"%s>Incoming</a>
                  <a href="/student/inbox?tab=sent&filter=%s"%s>Sent</a>
                  <a href="/student/inbox?tab=history&filter=%s"%s>History</a>
                  <a href="/student/inbox?tab=%s&filter=all"%s>All</a>
                  <a href="/student/inbox?tab=%s&filter=roommate"%s>Roommate</a>
                  <a href="/student/inbox?tab=%s&filter=skill"%s>Skill</a>
                </div>
                """.formatted(
                Html.esc(inboxFilter), ViewParts.activeClass(inboxTab, "incoming"),
                Html.esc(inboxFilter), ViewParts.activeClass(inboxTab, "sent"),
                Html.esc(inboxFilter), ViewParts.activeClass(inboxTab, "history"),
                Html.esc(inboxTab), ViewParts.activeClass(inboxFilter, "all"),
                Html.esc(inboxTab), ViewParts.activeClass(inboxFilter, "roommate"),
                Html.esc(inboxTab), ViewParts.activeClass(inboxFilter, "skill")));

        if (Html.isEmpty(items)) {
            content.append("<div class=\"card\"><p style=\"color:var(--muted);margin:0\">No requests in this view.</p></div>");
        } else {
            for (InboxItem item : items) {
                content.append(buildItem(item, inboxTab, inboxFilter));
            }
        }

        String header = PageLayout.studentHeader(model, "Inbox");

        String body = header + "<div class=\"container\">" + content + "</div>"
                + PageLayout.studentNav("inbox", pendingCount);
        return PageLayout.page(model, "Inbox — SyncStay", "has-nav", body);
    }

    private String buildItem(InboxItem item, String inboxTab, String inboxFilter) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><div class=\"inbox-item-title\"><span>")
                .append(Html.esc(item.getKind().name())).append("</span> · <span>")
                .append(Html.esc(item.getOtherPartyName())).append("</span></div>");
        sb.append("<p class=\"inbox-item-meta\"><span>").append(Html.esc(item.getDirection().name()))
                .append("</span> · Status: <span>").append(Html.esc(item.getStatus())).append("</span>");
        if (item.getKind() == InboxItem.Kind.ROOMMATE) {
            sb.append(" · Match: <strong>").append(ViewParts.formatDecimal(item.getCompatibilityScore(), 1, 0))
                    .append("%</strong>");
        }
        if (item.getKind() == InboxItem.Kind.SKILL) {
            sb.append(" · Skill: <strong>").append(Html.esc(item.getSkillName())).append("</strong> (")
                    .append(Html.esc(item.getSkillMode())).append(")");
        }
        sb.append("</p>");
        if (item.isActionable()) {
            sb.append("<div class=\"inbox-actions\">");
            if (item.getKind() == InboxItem.Kind.ROOMMATE) {
                sb.append(roommateForm("/student/inbox/roommate/accept", "Accept", "btn-primary", item, inboxTab, inboxFilter));
                sb.append(roommateForm("/student/inbox/roommate/reject", "Reject", "btn-danger", item, inboxTab, inboxFilter));
            }
            if (item.getKind() == InboxItem.Kind.SKILL) {
                sb.append(skillForm("/student/inbox/skill/accept", "Accept", "btn-primary", item, inboxTab, inboxFilter));
                sb.append(skillForm("/student/inbox/skill/reject", "Reject", "btn-danger", item, inboxTab, inboxFilter));
            }
            sb.append("</div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String roommateForm(String action, String label, String btnClass, InboxItem item,
                                String tab, String filter) {
        return """
                <form method="post" action="%s">
                  <input type="hidden" name="senderId" value="%s"/>
                  <input type="hidden" name="tab" value="%s"/>
                  <input type="hidden" name="filter" value="%s"/>
                  <button type="submit" class="btn %s btn-block">%s</button>
                </form>
                """.formatted(action, Html.esc(item.getOtherPartyId()), Html.esc(tab), Html.esc(filter), btnClass, label);
    }

    private String skillForm(String action, String label, String btnClass, InboxItem item,
                             String tab, String filter) {
        return """
                <form method="post" action="%s">
                  <input type="hidden" name="requestId" value="%s"/>
                  <input type="hidden" name="tab" value="%s"/>
                  <input type="hidden" name="filter" value="%s"/>
                  <button type="submit" class="btn %s btn-block">%s</button>
                </form>
                """.formatted(action, Html.esc(item.getRequestId()), Html.esc(tab), Html.esc(filter), btnClass, label);
    }
}
