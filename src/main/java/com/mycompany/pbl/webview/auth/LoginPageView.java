package com.mycompany.pbl.webview.auth;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class LoginPageView extends AbstractJavaPageView {
    public LoginPageView() {
        super("login");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String body = """
                <div class="card auth-card">
                  <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem">
                    <h1 class="logo" style="margin:0">SyncStay</h1>
                    %s
                  </div>
                  <p style="color:var(--muted);margin-bottom:1.5rem">Rooms • Mates • Skills</p>
                  %s
                  <form method="post" action="/login">
                    <label>Email</label>
                    <input name="email" type="email" autocomplete="username" required/>
                    <label>Password</label>
                    <input name="password" type="password" autocomplete="current-password" required/>
                    <button type="submit" class="btn btn-primary" style="width:100%%">Sign In</button>
                  </form>
                  <p style="margin-top:1rem;font-size:0.85rem;color:var(--muted)">
                    New here? <a href="/signup">Create an account</a>
                  </p>
                </div>
                """.formatted(PageLayout.themeToggle(model), PageLayout.alerts(model));
        return PageLayout.authPage(model, "Login — SyncStay", body);
    }
}
