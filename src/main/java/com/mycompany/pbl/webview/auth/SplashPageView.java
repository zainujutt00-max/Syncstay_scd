package com.mycompany.pbl.webview.auth;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class SplashPageView extends AbstractJavaPageView {
    public SplashPageView() {
        super("splash");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String body = """
                <div class="splash-screen">
                  <h1 class="logo">SyncStay</h1>
                  <p class="muted">Rooms • Mates • Skills</p>
                  <p class="splash-loading">Loading...</p>
                </div>
                <script>
                  setTimeout(function () {
                    window.location.replace('/login');
                  }, 1200);
                </script>
                """;
        return PageLayout.page(model, "SyncStay", "splash-page", body);
    }
}
