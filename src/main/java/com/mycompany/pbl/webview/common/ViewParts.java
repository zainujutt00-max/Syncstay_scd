package com.mycompany.pbl.webview.common;

import java.util.Collection;
import java.util.List;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.PaymentRecord;
import com.mycompany.pbl.webview.Html;

public final class ViewParts {
    private ViewParts() {
    }

    public static String checked(boolean value) {
        return value ? " checked" : "";
    }

    public static String selected(boolean value) {
        return value ? " selected" : "";
    }

    public static String activeClass(String current, String tab) {
        return tab.equals(current) ? " class=\"active\"" : "";
    }

    public static String formatDecimal(double value, int minFrac, int maxFrac) {
        if (maxFrac <= 0) {
            return String.valueOf(Math.round(value));
        }
        return String.format("%." + maxFrac + "f", value);
    }

    public static boolean contains(Collection<String> selected, String skill) {
        return selected != null && selected.contains(skill);
    }

    @SuppressWarnings("unchecked")
    public static List<String> stringList(Object obj) {
        if (obj instanceof List<?> list) {
            return (List<String>) list;
        }
        return List.of();
    }

    public static String skillCategory(String prefix, Collection<String> selected,
                                       String categoryName, List<String> skills) {
        StringBuilder sb = new StringBuilder();
        sb.append("<p class=\"skill-category\">").append(Html.esc(categoryName)).append("</p>");
        sb.append("<div class=\"skill-checkbox-grid\">");
        for (String sk : skills) {
            sb.append("<label class=\"skill-check-label\">");
            sb.append("<input type=\"checkbox\" name=\"").append(Html.esc(prefix)).append("\" value=\"")
                    .append(Html.esc(sk)).append("\"").append(checked(contains(selected, sk))).append("/>");
            sb.append("<span>").append(Html.esc(sk)).append("</span></label>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    public static String adminTabs(String activeTab) {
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
                adminTab("/admin/dashboard", "overview", activeTab, "Overview"),
                adminTab("/admin/hostel-requests", "hostel-requests", activeTab, "Get Hostel"),
                adminTab("/admin/requests", "requests", activeTab, "Requests"),
                adminTab("/admin/rooms", "rooms", activeTab, "Rooms"),
                adminTab("/admin/students", "students", activeTab, "Students"),
                adminTab("/admin/payments", "payments", activeTab, "Payments"));
    }

    private static String adminTab(String href, String id, String active, String label) {
        return "<a href=\"" + href + "\"" + activeClass(active, id) + ">" + label + "</a>";
    }

    public static String joinComma(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(Html.esc(items.get(i)));
        }
        return sb.toString();
    }

    public static String formatFeeMonth(String feeMonth) {
        if (feeMonth == null || feeMonth.isBlank()) {
            return "—";
        }
        try {
            java.time.YearMonth ym = java.time.YearMonth.parse(feeMonth.trim());
            return ym.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy"));
        } catch (Exception e) {
            return Html.esc(feeMonth);
        }
    }

    public static String formatDateTime(java.time.LocalDateTime timestamp) {
        if (timestamp == null) {
            return "—";
        }
        return timestamp.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
    }

    public static String currentFeeMonthValue() {
        return java.time.YearMonth.now().toString();
    }

    public static String studentFeeDuesSummary(Student student) {
        return studentFeeDuesSummary(student, null);
    }

    public static String studentFeeDuesSummary(Student student, Double roomMonthlyRent) {
        if (student == null) {
            return "";
        }
        double due = student.getOutstandingBalance();
        double paid = student.getHostelFeePaid();
        String status = student.getPaymentStatus();
        String statusClass = due <= 0.01 ? "badge-success" : "badge";
        String dueStyle = due > 0.01 ? "color:#f59e0b;font-weight:600" : "color:#22c55e;font-weight:600";
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\" style=\"margin-bottom:1rem;background:var(--surface-alt)\">");
        sb.append("<h4 style=\"margin:0 0 0.75rem\">Pending dues</h4>");
        if (roomMonthlyRent != null && roomMonthlyRent > 0) {
            sb.append("<p style=\"margin:0.25rem 0\">Monthly room rent: <strong>PKR ")
                    .append(String.format("%.2f", roomMonthlyRent)).append("</strong></p>");
        }
        sb.append("<p style=\"margin:0.25rem 0\">Outstanding: <span style=\"").append(dueStyle).append("\">PKR ")
                .append(String.format("%.2f", due)).append("</span></p>");
        sb.append("<p style=\"margin:0.25rem 0\">Paid: <strong>PKR ")
                .append(String.format("%.2f", paid)).append("</strong></p>");
        sb.append("<p style=\"margin:0.25rem 0\">Status: <span class=\"badge ").append(statusClass).append("\">")
                .append(Html.esc(status)).append("</span></p>");
        if (student.getLastPaymentDate() != null && !student.getLastPaymentDate().isBlank()) {
            sb.append("<p style=\"margin:0.5rem 0 0;color:var(--muted);font-size:0.85rem\">Last payment: ")
                    .append(Html.esc(student.getLastPaymentDate())).append("</p>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    public static String paymentHistoryTable(List<PaymentRecord> records) {
        if (records == null || records.isEmpty()) {
            return "<p class=\"empty-state\">No payments recorded yet.</p>";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<table><tr><th>Fee month</th><th>Amount</th><th>Method</th><th>Paid on</th><th>Status</th></tr>");
        for (PaymentRecord p : records) {
            sb.append("<tr><td>").append(formatFeeMonth(p.getFeeMonth())).append("</td>");
            sb.append("<td>PKR ").append(String.format("%.2f", p.getAmount())).append("</td>");
            sb.append("<td>").append(Html.esc(p.getPaymentMethod() != null ? p.getPaymentMethod() : "—")).append("</td>");
            sb.append("<td>").append(formatDateTime(p.getTimestamp())).append("</td>");
            sb.append("<td><span class=\"badge\">").append(Html.esc(String.valueOf(p.getStatus()))).append("</span></td></tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }
}
