package com.mycompany.pbl.webview.owner;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OwnerRegisterPageView extends AbstractJavaPageView {
    public OwnerRegisterPageView() {
        super("owner/register");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String header = """
                <header class="app-header">
                  <div class="logo">%s</div>
                  <div class="header-actions">
                    %s
                    <a href="/login" class="btn btn-secondary">Back to Login</a>
                  </div>
                </header>
                """.formatted(PageLayout.brandLogo(PageLayout.OWNER_PORTAL, "Register"),
                PageLayout.themeToggle(model));
        String body = header + """
                <div class="container">
                  %s
                  <form method="post" action="/owner/register" class="card" style="max-width:560px;margin:auto">
                    <h3>Create Owner Account</h3>
                    <label>Full Name</label>
                    <input name="name" required/>
                    <label>Email (@owner.com)</label>
                    <input type="email" name="email" placeholder="name@owner.com" required/>
                    <label>Password</label>
                    <input type="password" name="password" required minlength="6"/>
                    <button type="submit" class="btn btn-primary">Register</button>
                  </form>
                </div>
                """.formatted(PageLayout.alerts(model));
        return PageLayout.page(model, "Owner Registration — SyncStay", body);
    }
}
