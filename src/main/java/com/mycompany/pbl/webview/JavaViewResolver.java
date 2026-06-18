package com.mycompany.pbl.webview;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;

@Component
public class JavaViewResolver implements ViewResolver, Ordered {
    private final Map<String, View> views = new HashMap<>();

    public JavaViewResolver(List<AbstractJavaPageView> pageViews) {
        for (AbstractJavaPageView view : pageViews) {
            views.put(view.viewName(), view);
        }
    }

    @Override
    public View resolveViewName(String viewName, Locale locale) {
        return views.get(viewName);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
