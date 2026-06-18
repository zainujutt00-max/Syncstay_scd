package com.mycompany.pbl.webview.common;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class ErrorPageView extends AbstractJavaPageView {
    public ErrorPageView() {
        super("error");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String message = Html.str(Html.model(model, "message"), "Something went wrong.");
        Object status = model.get("status");
        String statusHtml = status != null
                ? "<p style=\"color:var(--muted);font-size:0.9rem\">Status: <span>" + Html.esc(status) + "</span></p>"
                : "";
        String body = """
                <div class="card auth-card">
                  <h1 class="logo">SyncStay</h1>
                  <p class="alert alert-error">%s</p>
                  %s
                  <p style="margin-top:1.25rem">
                    <a href="/login" class="btn btn-primary">Go to login</a>
                    <a href="/splash" class="btn btn-secondary" style="margin-left:0.5rem">Home</a>
                  </p>
                </div>
                """.formatted(Html.esc(message), statusHtml);
        return PageLayout.authPage(model, "Error — SyncStay", body);
    }
}
