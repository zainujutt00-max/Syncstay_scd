package com.mycompany.pbl.webview.auth;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class PendingApprovalPageView extends AbstractJavaPageView {
    public PendingApprovalPageView() {
        super("admin/pending-approval");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String body = """
                <div class="card auth-card" style="text-align:center;max-width:480px">
                  <div style="font-size:3rem;margin-bottom:1rem">⏳</div>
                  <h1 class="logo" style="font-size:1.5rem">Account Pending Approval</h1>
                  <p style="color:var(--muted);margin:1rem 0 1.5rem">
                    Your admin registration has been received. A <strong>Super Admin</strong> will review and
                    approve your account shortly. You will be able to log in once approved.
                  </p>
                  <p style="color:var(--muted);font-size:0.85rem;margin-bottom:1.5rem">
                    If you believe this is taking too long, please contact the system administrator.
                  </p>
                  <a href="/login" class="btn btn-primary" style="display:inline-block">Back to Login</a>
                </div>
                """;
        return PageLayout.authPage(model, "Account Pending Approval — SyncStay", body);
    }
}
