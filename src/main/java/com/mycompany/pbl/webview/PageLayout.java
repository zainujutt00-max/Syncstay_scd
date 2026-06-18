package com.mycompany.pbl.webview;

import java.util.Map;

import com.mycompany.pbl.model.SessionUser;

public final class PageLayout {
    public static final String PROJECT_NAME = "SyncStay";
    public static final String STUDENT_PORTAL = "Student Portal";
    public static final String WARDEN_PORTAL = "Warden Portal";
    public static final String OWNER_PORTAL = "Owner Portal";
    public static final String SUPER_ADMIN_PORTAL = "Super Admin Portal";

    private PageLayout() {
    }

    public static String brandLogo(String roleLabel, String pageTitle) {
        return brandLogo(roleLabel, pageTitle, null);
    }

    public static String brandLogo(String roleLabel, String pageTitle, Map<String, ?> model) {
        String page = pageTitle == null || pageTitle.isBlank()
                ? ""
                : "<span class=\"logo-page\">" + Html.esc(pageTitle) + "</span>";
        return PROJECT_NAME + " <span class=\"logo-role\">" + Html.esc(roleLabel) + "</span>"
                + userNameBadge(model)
                + page;
    }

    private static String userNameBadge(Map<String, ?> model) {
        String name = displayNameFromModel(model);
        if (name == null || name.isBlank()) {
            return "";
        }
        return "<span class=\"logo-user\">" + Html.esc(name) + "</span>";
    }

    static String displayNameFromModel(Map<String, ?> model) {
        if (model == null) {
            return null;
        }
        Object userObj = model.get("user");
        if (!(userObj instanceof SessionUser user)) {
            return null;
        }
        if (user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
            return user.getDisplayName();
        }
        return user.getEmail();
    }

    public static String page(Map<String, ?> model, String title, String body) {
        return page(model, title, "", body);
    }

    public static String page(Map<String, ?> model, String title, String bodyClass, String body) {
        String theme = Html.themeName(model);
        String bodyAttr = bodyClass == null || bodyClass.isBlank() ? "" : " class=\"" + bodyClass + "\"";
        return """
                <!DOCTYPE html>
                <html lang="en" data-theme="%s">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <script>(function(){var t='%s';var m=document.cookie.match(/(?:^|;\\s*)syncstayTheme=([^;]+)/);if(m)t=decodeURIComponent(m[1]);document.documentElement.setAttribute('data-theme',t==='light'?'light':'dark');})();</script>
                  <title>%s</title>
                  %s
                </head>
                <body%s>
                %s
                </body>
                </html>
                """.formatted(theme, theme, Html.esc(title), SyncStayStyles.styleTag(), bodyAttr, body);
    }

    public static String studentNav(String activeTab, Object pendingCount) {
        int count = 0;
        if (pendingCount instanceof Number n) {
            count = n.intValue();
        }
        String badge = count > 0
                ? "<span class=\"nav-badge\">" + count + "</span>"
                : "";
        return """
                <nav class="bottom-nav">
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                </nav>
                """.formatted(
                studentTab("/student/home", "home", activeTab, "Home", ""),
                studentTab("/student/rooms", "rooms", activeTab, "Rooms", ""),
                studentTab("/student/roommates", "roommates", activeTab, "Match", ""),
                studentTab("/student/skills", "skills", activeTab, "Skills", ""),
                studentTab("/student/inbox", "inbox", activeTab, "Inbox", badge),
                studentTab("/student/profile", "profile", activeTab, "Profile", ""));
    }

    private static String studentTab(String href, String id, String active, String label, String extra) {
        String cls = id.equals(active) ? " class=\"active\"" : "";
        return "<a href=\"" + href + "\"" + cls + ">" + label + extra + "</a>";
    }

    public static String authPage(Map<String, ?> model, String title, String body) {
        String theme = Html.themeName(model);
        return """
                <!DOCTYPE html>
                <html lang="en" data-theme="%s">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1"/>
                  <script>(function(){var t='%s';var m=document.cookie.match(/(?:^|;\\s*)syncstayTheme=([^;]+)/);if(m)t=decodeURIComponent(m[1]);document.documentElement.setAttribute('data-theme',t==='light'?'light':'dark');})();</script>
                  <title>%s</title>
                  %s
                </head>
                <body class="auth-page">
                %s
                </body>
                </html>
                """.formatted(theme, theme, Html.esc(title), SyncStayStyles.styleTag(), body);
    }

    public static String alerts(Map<String, ?> model) {
        String message = Html.model(model, "message");
        String error = Html.model(model, "error");
        StringBuilder sb = new StringBuilder();
        if (message != null && !String.valueOf(message).isBlank()) {
            sb.append("<div class=\"alert alert-success\">").append(Html.esc(message)).append("</div>");
        }
        if (error != null && !String.valueOf(error).isBlank()) {
            sb.append("<div class=\"alert alert-error\">").append(Html.esc(error)).append("</div>");
        }
        return sb.toString();
    }

    public static String themeToggle(Map<String, ?> model) {
        boolean dark = Html.darkMode(model);
        return "<a class=\"theme-toggle\" href=\"/theme/toggle\">" + (dark ? "☀ Light" : "🌙 Dark") + "</a>";
    }

    public static String appHeader(Map<String, ?> model, String roleLabel, String pageTitle, boolean logout) {
        String actions = themeToggle(model);
        if (logout) {
            actions += "<a href=\"/logout\" class=\"btn btn-secondary\">Logout</a>";
        }
        return roleHeader(model, roleLabel, pageTitle, actions);
    }

    public static String studentHeader(Map<String, ?> model, String pageTitle) {
        String actions = themeToggle(model)
                + "<a href=\"/student/notifications\" class=\"btn btn-secondary\">Alerts</a>"
                + "<a href=\"/logout\" class=\"btn btn-secondary\">Logout</a>";
        return roleHeader(model, STUDENT_PORTAL, pageTitle, actions);
    }

    public static String wardenHeader(Map<String, ?> model, String pageTitle) {
        String actions = themeToggle(model)
                + "<a href=\"/admin/dashboard\" class=\"btn btn-secondary\">Dashboard</a>"
                + "<a href=\"/logout\" class=\"btn btn-secondary\">Logout</a>";
        return roleHeader(model, WARDEN_PORTAL, pageTitle, actions);
    }

    private static String roleHeader(Map<String, ?> model, String roleLabel, String pageTitle, String actions) {
        return """
                <header class="app-header">
                  <div class="logo">%s</div>
                  <div class="header-actions">%s</div>
                </header>
                """.formatted(brandLogo(roleLabel, pageTitle, model), actions);
    }

    public static String superAdminNav(String activeTab) {
        return """
                <nav class="tabs">
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                </nav>
                """.formatted(
                tab("/super-admin/dashboard", "overview", activeTab, "Overview"),
                tab("/super-admin/requests", "requests", activeTab, "Requests"),
                tab("/super-admin/wardens", "wardens", activeTab, "Wardens"),
                tab("/super-admin/students", "students", activeTab, "Students"),
                tab("/super-admin/owners", "owners", activeTab, "Owners"),
                tab("/super-admin/hostels", "hostels", activeTab, "Hostels"));
    }

    private static String tab(String href, String id, String active, String label) {
        String cls = id.equals(active) ? " class=\"active\"" : "";
        return "<a href=\"" + href + "\"" + cls + ">" + label + "</a>";
    }

    public static String superAdminShell(Map<String, ?> model, String pageTitle, String headerPage,
                                         String activeTab, String content) {
        String body = appHeader(model, SUPER_ADMIN_PORTAL, headerPage, true)
                + "<div class=\"container\">"
                + superAdminNav(activeTab)
                + alerts(model)
                + content
                + "</div>";
        return page(model, pageTitle, body);
    }

    public static String ownerNav(String activeTab) {
        return """
                <nav class="tabs">
                  %s
                  %s
                  %s
                </nav>
                """.formatted(
                tab("/owner/dashboard", "overview", activeTab, "Overview"),
                tab("/owner/hostels", "hostels", activeTab, "Hostels"),
                tab("/owner/requests", "requests", activeTab, "Requests"));
    }

    public static String ownerHeader(Map<String, ?> model, String pageTitle) {
        String actions = "<a href=\"/owner/hostels/add\" class=\"btn btn-primary\">+ Add Hostel</a>"
                + themeToggle(model)
                + "<a href=\"/logout\" class=\"btn btn-secondary\">Logout</a>";
        return roleHeader(model, OWNER_PORTAL, pageTitle, actions);
    }

    public static String ownerShell(Map<String, ?> model, String pageTitle, String headerPage,
                                    String activeTab, String content) {
        String body = ownerHeader(model, headerPage)
                + "<div class=\"container\">"
                + ownerNav(activeTab)
                + alerts(model)
                + content
                + "</div>";
        return page(model, pageTitle, body);
    }
}
