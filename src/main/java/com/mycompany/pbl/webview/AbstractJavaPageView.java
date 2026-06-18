package com.mycompany.pbl.webview;

import java.util.Locale;
import java.util.Map;

import org.springframework.web.servlet.View;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public abstract class AbstractJavaPageView implements View {
    private final String viewName;

    protected AbstractJavaPageView(String viewName) {
        this.viewName = viewName;
    }

    public String viewName() {
        return viewName;
    }

    protected abstract String buildHtml(Map<String, ?> model, HttpServletRequest request);

    @Override
    public String getContentType() {
        return "text/html;charset=UTF-8";
    }

    @Override
    public void render(Map<String, ?> model, HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(getContentType());
        response.getWriter().write(buildHtml(model, request));
    }
}
