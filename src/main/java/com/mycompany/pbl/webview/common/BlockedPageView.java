package com.mycompany.pbl.webview.common;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class BlockedPageView extends AbstractJavaPageView {
    public BlockedPageView() {
        super("blocked");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        boolean blocked = Boolean.TRUE.equals(Html.model(model, "blocked"));
        boolean hasPendingRequest = Boolean.TRUE.equals(Html.model(model, "hasPendingRequest"));
        boolean showReviewDialog = Boolean.TRUE.equals(Html.model(model, "showReviewDialog"));
        String blockReason = Html.model(model, "blockReason");
        String approverLabel = Html.model(model, "approverLabel");
        String reviewHostelId = Html.model(model, "reviewHostelId");
        String reviewHostelName = Html.model(model, "reviewHostelName");
        if (approverLabel == null || String.valueOf(approverLabel).isBlank()) {
            approverLabel = "your approver";
        }

        StringBuilder body = new StringBuilder();
        body.append(PageLayout.appHeader(model, PageLayout.STUDENT_PORTAL, "Blocked", true));
        body.append("<div class=\"container\">");
        body.append(PageLayout.alerts(model));

        if (showReviewDialog) {
            body.append(ReviewViewParts.reviewDialog(reviewHostelId, reviewHostelName));
        }

        StringBuilder card = new StringBuilder();
        card.append("<div class=\"card\"><h2>Account Blocked</h2>");
        if (blocked) {
            card.append("<p>Your account is blocked. You cannot use the dashboard until ")
                    .append(Html.esc(String.valueOf(approverLabel)))
                    .append(" unblocks you.</p>");
            if (blockReason != null && !String.valueOf(blockReason).isBlank()) {
                card.append("<p style=\"color:var(--muted);font-size:0.9rem\">")
                        .append(Html.esc(blockReason)).append("</p>");
            }
        } else {
            card.append("<p>Your account is not blocked. <a href=\"/login\">Go to login</a></p>");
        }
        if (blocked && hasPendingRequest) {
            card.append("<div class=\"alert alert-success\" style=\"margin-top:1rem\">")
                    .append("Unblock request sent to ").append(Html.esc(String.valueOf(approverLabel)))
                    .append(". Please wait for approval.")
                    .append("</div>");
        }
        if (blocked && !hasPendingRequest && !showReviewDialog) {
            card.append("""
                    <form method="post" action="/blocked/request" style="margin-top:1rem">
                      <label>Message to %s</label>
                      <textarea name="reason" rows="3" required placeholder="Explain why you should be unblocked..."></textarea>
                      <button type="submit" class="btn btn-primary" style="margin-top:0.75rem">Request Unblock</button>
                    </form>
                    """.formatted(Html.esc(String.valueOf(approverLabel))));
        } else if (blocked && !hasPendingRequest && showReviewDialog) {
            card.append("""
                    <form method="post" action="/blocked/request" style="margin-top:0.75rem">
                      <label>Message to %s</label>
                      <textarea name="reason" rows="3" required placeholder="Explain why you should be unblocked..."></textarea>
                      <button type="submit" class="btn btn-primary" style="margin-top:0.75rem">Request Unblock</button>
                    </form>
                    """.formatted(Html.esc(String.valueOf(approverLabel))));
        }
        card.append("<p style=\"margin-top:1.5rem\"><a href=\"/logout\">Log out</a></p>");
        card.append("</div>");
        body.append(card);
        body.append("</div>");

        return PageLayout.page(model, "Account Blocked — SyncStay", body.toString());
    }
}
