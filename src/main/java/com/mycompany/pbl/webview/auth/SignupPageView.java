package com.mycompany.pbl.webview.auth;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SignupPageView extends AbstractJavaPageView {
    public SignupPageView() {
        super("signup");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String body = """
                <div class="card auth-card">
                  <h1 class="logo">Sign Up</h1>
                  <p style="color:var(--muted);margin-bottom:1rem">
                    Email format sets your role automatically:
                    <strong>@student.com</strong> student,
                    <strong>@owner.com</strong> owner,
                    <strong>@warden.com</strong> warden.
                  </p>
                  %s
                  <form method="post" action="/signup">
                    <label>Email</label>
                    <input name="email" type="email" placeholder="you@student.com" required/>
                    <label>Password (min 6 characters)</label>
                    <input name="password" type="password" required/>
                    <label>Full Name</label>
                    <input name="name" type="text" required/>
                    <label>Gender</label>
                    <select name="gender">
                      <option value="">Select gender</option>
                      <option value="Male">Male</option>
                      <option value="Female">Female</option>
                    </select>
                    <button type="submit" class="btn btn-primary" style="width:100%%;margin-top:0.5rem">Create Account</button>
                  </form>
                  <p style="margin-top:0.5rem"><a href="/login">Back to login</a></p>
                </div>
                """.formatted(PageLayout.alerts(model));
        return PageLayout.authPage(model, "Sign Up — SyncStay", body);
    }
}
