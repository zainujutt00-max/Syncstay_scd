package com.mycompany.pbl.webview.common;

import java.util.List;

import com.mycompany.pbl.model.HostelReview;
import com.mycompany.pbl.webview.Html;

public final class ReviewViewParts {
    private ReviewViewParts() {
    }

    public static String stars(int rating) {
        int r = Math.max(0, Math.min(5, rating));
        return "★".repeat(r) + "☆".repeat(5 - r);
    }

    public static String summary(double average, int count) {
        if (count <= 0) {
            return "No reviews yet";
        }
        return String.format("%.1f / 5 · %d review%s", average, count, count == 1 ? "" : "s");
    }

    public static String summaryBadge(double average, int count) {
        if (count <= 0) {
            return "<span class=\"badge\" style=\"background:#f3f4f6;color:#6b7280\">No reviews</span>";
        }
        return "<span class=\"badge\" style=\"background:#fef3c7;color:#92400e\">"
                + Html.esc(stars((int) Math.round(average)))
                + " " + String.format("%.1f", average)
                + " (" + count + ")</span>";
    }

    public static String reviewDialog(String hostelId, String hostelName) {
        return reviewForm(hostelId, hostelName, "/blocked/review-submit",
                "You left <strong>%s</strong>. Share your experience.", true);
    }

    public static String reviewForm(String hostelId, String hostelName, String submitAction,
                                    String introTemplate, boolean dialogStyle) {
        if (hostelId == null || hostelId.isBlank()) {
            return "";
        }
        String name = hostelName != null && !hostelName.isBlank() ? hostelName : hostelId;
        String intro = introTemplate != null && !introTemplate.isBlank()
                ? introTemplate.formatted(Html.esc(name))
                : "";
        String introBlock = intro.isBlank() ? "" : "<p style=\"color:var(--muted);font-size:0.9rem\">" + intro + "</p>";
        String cardStyle = dialogStyle
                ? "margin-bottom:1.5rem;border:2px solid var(--primary);box-shadow:0 8px 32px rgba(0,0,0,.15)"
                : "margin-top:1rem;background:var(--surface-alt)";
        return """
                <div class="card review-dialog" style="%s">
                  <h4 style="margin-top:0">Rate your hostel</h4>
                  %s
                  <form method="post" action="%s">
                    <input type="hidden" name="hostelId" value="%s"/>
                    <fieldset style="border:none;padding:0;margin:1rem 0">
                      <legend style="font-weight:600;margin-bottom:.5rem">Stars</legend>
                      <div class="star-rating" style="display:flex;flex-direction:column;gap:.35rem">
                        <label><input type="radio" name="rating" value="5" required/> ★★★★★ Excellent</label>
                        <label><input type="radio" name="rating" value="4"/> ★★★★☆ Good</label>
                        <label><input type="radio" name="rating" value="3"/> ★★★☆☆ Average</label>
                        <label><input type="radio" name="rating" value="2"/> ★★☆☆☆ Below average</label>
                        <label><input type="radio" name="rating" value="1"/> ★☆☆☆☆ Poor</label>
                      </div>
                    </fieldset>
                    <label>Comment (optional)</label>
                    <textarea name="comment" rows="3" placeholder="Cleanliness, warden support, facilities..."></textarea>
                    <div style="display:flex;gap:.75rem;margin-top:1rem;flex-wrap:wrap">
                      <button type="submit" class="btn btn-primary">Submit Review</button>
                      %s
                    </div>
                  </form>
                </div>
                """.formatted(cardStyle, introBlock, Html.esc(submitAction), Html.esc(hostelId),
                dialogStyle ? "<a href=\"/blocked\" class=\"btn btn-secondary\">Skip for now</a>" : "");
    }

    public static String reviewList(List<HostelReview> reviews) {
        return reviewList(reviews, 5);
    }

    public static String reviewList(List<HostelReview> reviews, int limit) {
        if (reviews == null || reviews.isEmpty()) {
            return "<p style=\"color:var(--muted);font-size:0.85rem\">No reviews yet.</p>";
        }
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (HostelReview r : reviews) {
            if (limit > 0 && shown >= limit) {
                break;
            }
            sb.append("<div class=\"card\" style=\"margin-top:.5rem;padding:.75rem;background:var(--surface-alt)\">");
            sb.append("<p style=\"margin:0\"><strong>").append(Html.esc(r.getStudentName() != null
                    ? r.getStudentName() : r.getStudentId())).append("</strong> ");
            sb.append("<span style=\"color:#f59e0b\">").append(stars(r.getRating())).append("</span></p>");
            if (r.getComment() != null && !r.getComment().isBlank()) {
                sb.append("<p style=\"margin:.35rem 0 0;font-size:0.9rem\">").append(Html.esc(r.getComment()))
                        .append("</p>");
            }
            sb.append("</div>");
            shown++;
        }
        if (limit > 0 && reviews.size() > limit) {
            sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin-top:.35rem\">+ ")
                    .append(reviews.size() - limit).append(" more review(s)</p>");
        }
        return sb.toString();
    }
}
