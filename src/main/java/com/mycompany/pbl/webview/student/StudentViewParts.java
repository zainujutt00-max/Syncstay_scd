package com.mycompany.pbl.webview.student;

import java.util.List;
import java.util.Map;

import com.mycompany.pbl.RoomPreferenceRequest;
import com.mycompany.pbl.RoommateMatchingEngine.StudentMatch;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

public final class StudentViewParts {
    private StudentViewParts() {
    }

    public static String studentHeader(String title, Map<String, ?> model) {
        return PageLayout.studentHeader(model, title);
    }

    public static String buildRoommatesSection(Map<String, ?> model) {
        Student student = Html.model(model, "student");
        Student roommatePartner = Html.model(model, "roommatePartner");
        Boolean booked = Html.model(model, "booked");
        List<StudentMatch> suggestedRoommates = Html.model(model, "suggestedRoommates");
        List<RoommateRequest> incomingRoommates = Html.model(model, "incomingRoommates");
        List<RoommateRequest> sentRoommates = Html.model(model, "sentRoommates");

        StringBuilder sb = new StringBuilder("<section>");
        sb.append("<p style=\"color:var(--muted);margin-bottom:1rem\">Send requests only for matches of 75% or higher. After acceptance, the warden will assign you both to one room.</p>");

        if (student != null && student.getRoommateId() != null && !student.getRoommateId().isBlank()) {
            sb.append("<div class=\"card\" style=\"border-left:4px solid #22c55e\">");
            sb.append("<h3 style=\"margin:0 0 .5rem\">Paired with roommate</h3>");
            sb.append("<p style=\"margin:0\">You are paired with <strong>")
                    .append(Html.esc(roommatePartner != null ? roommatePartner.getName() : student.getRoommateId()))
                    .append("</strong>. The warden will assign a shared room for both of you.</p></div>");
            sb.append("</section>");
            return sb.toString();
        }

        if (!Boolean.TRUE.equals(booked)) {
            sb.append("<p class=\"alert alert-error\">Get your hostel join approved first — then roommate matches will appear.</p>");
        }
        sb.append("<h3>Suggested matches</h3>");
        if (Html.isEmpty(suggestedRoommates)) {
            if (Boolean.TRUE.equals(booked)) {
                sb.append("<p>No matches yet. Complete your profile and check back soon.</p>");
            }
        } else {
            for (StudentMatch m : suggestedRoommates) {
                Student s = m.getStudent();
                sb.append("<div class=\"card\"><strong>").append(Html.esc(s.getName())).append("</strong> ");
                sb.append("<span class=\"badge badge-success\">").append(ViewParts.formatDecimal(m.getCompatibilityScore(), 0, 0)).append("%</span>");
                sb.append("<p style=\"font-size:0.85rem;color:var(--muted)\">").append(Html.esc(s.getSkills())).append("</p>");
                sb.append("<form method=\"post\" action=\"/student/roommate-request\"><input type=\"hidden\" name=\"receiverId\" value=\"")
                        .append(Html.esc(s.getStudentId())).append("\"/><button class=\"btn btn-primary\" type=\"submit\">Send Roommate Request</button></form></div>");
            }
        }
        sb.append("<h3 style=\"margin-top:1.5rem\">Incoming requests</h3>");
        boolean anyIncoming = false;
        if (incomingRoommates != null) {
            for (RoommateRequest r : incomingRoommates) {
                if (r.getStatus() != RoommateRequest.Status.PENDING) {
                    continue;
                }
                if (r.getCompatibilityScore() < 75.0) {
                    continue;
                }
                anyIncoming = true;
                sb.append("<div class=\"card\"><span>").append(Html.esc(r.getSenderName())).append("</span> ");
                sb.append("<span class=\"badge\">").append(ViewParts.formatDecimal(r.getCompatibilityScore(), 0, 0)).append("%</span>");
                sb.append("<form method=\"post\" action=\"/student/roommate-accept\" style=\"display:inline;margin-top:0.5rem\"><input type=\"hidden\" name=\"senderId\" value=\"")
                        .append(Html.esc(r.getSenderId())).append("\"/><button class=\"btn btn-primary\" type=\"submit\">Accept</button></form> ");
                sb.append("<form method=\"post\" action=\"/student/roommate-decline\" style=\"display:inline\"><input type=\"hidden\" name=\"senderId\" value=\"")
                        .append(Html.esc(r.getSenderId())).append("\"/><button class=\"btn btn-secondary\" type=\"submit\">Decline</button></form></div>");
            }
        }
        if (!anyIncoming) {
            sb.append("<p>No incoming requests.</p>");
        }
        sb.append("<h3 style=\"margin-top:1.5rem\">Sent requests</h3>");
        if (Html.isEmpty(sentRoommates)) {
            sb.append("<p>No sent requests.</p>");
        } else {
            for (RoommateRequest r : sentRoommates) {
                sb.append("<div class=\"card\"><span>").append(Html.esc(r.getReceiverId())).append("</span> ");
                sb.append("<span class=\"badge\">").append(Html.esc(String.valueOf(r.getStatus()))).append("</span> ");
                sb.append("<span class=\"badge\">").append(ViewParts.formatDecimal(r.getCompatibilityScore(), 0, 0)).append("%</span>");
                if (r.getStatus() == RoommateRequest.Status.PENDING) {
                    sb.append("<form method=\"post\" action=\"/student/roommate-cancel\" style=\"margin-top:0.5rem\"><input type=\"hidden\" name=\"receiverId\" value=\"")
                            .append(Html.esc(r.getReceiverId())).append("\"/><button class=\"btn btn-secondary\" type=\"submit\">Cancel request</button></form>");
                }
                sb.append("</div>");
            }
        }
        sb.append("</section>");
        return sb.toString();
    }

    public static String buildSkillsSection(Map<String, ?> model) {
        List<String> teachSkills = Html.model(model, "teachSkills");
        List<String> learnSkills = Html.model(model, "learnSkills");
        List<Student> peers = Html.model(model, "peers");
        List<SkillRequest> incomingSkills = Html.model(model, "incomingSkills");
        List<SkillRequest> sentSkills = Html.model(model, "sentSkills");

        StringBuilder sb = new StringBuilder("<section>");
        sb.append("<p style=\"color:var(--muted);margin-bottom:1rem\">Send teach or learn requests to same-gender peers.</p>");
        sb.append("<div class=\"card\"><h3>Your skill profile</h3>");
        sb.append("<p><strong>Can teach:</strong> ");
        if (Html.isEmpty(teachSkills)) {
            sb.append("<span style=\"color:var(--muted)\">Add skills in your profile</span>");
        } else {
            sb.append(ViewParts.joinComma(teachSkills));
        }
        sb.append("</p><p><strong>Want to learn:</strong> ");
        if (Html.isEmpty(learnSkills)) {
            sb.append("<span style=\"color:var(--muted)\">Add skills in your profile</span>");
        } else {
            sb.append(ViewParts.joinComma(learnSkills));
        }
        sb.append("</p><a href=\"/student/profile\" class=\"btn btn-secondary\" style=\"margin-top:0.5rem\">Edit skills in profile</a></div>");

        sb.append("<h3>Send skill request</h3>");
        if (Html.isEmpty(peers)) {
            sb.append("<p>No peers found. Complete your profile and select skills.</p>");
        } else {
            for (Student p : peers) {
                sb.append("<div class=\"card skill-peer-card\"><strong>").append(Html.esc(p.getName())).append("</strong>");
                if (p.getSkillsToTeach() != null && !p.getSkillsToTeach().isBlank()) {
                    sb.append("<p class=\"skill-peer-line\"><span class=\"skill-tag-label\">Teaches:</span> ").append(Html.esc(p.getSkillsToTeach())).append("</p>");
                }
                if (p.getSkillsToLearn() != null && !p.getSkillsToLearn().isBlank()) {
                    sb.append("<p class=\"skill-peer-line\"><span class=\"skill-tag-label\">Wants to learn:</span> ").append(Html.esc(p.getSkillsToLearn())).append("</p>");
                }
                if (!Html.isEmpty(teachSkills)) {
                    sb.append(buildSkillForm(p.getStudentId(), "TEACH", teachSkills, "Send teach request"));
                }
                if (!Html.isEmpty(learnSkills)) {
                    sb.append(buildSkillForm(p.getStudentId(), "LEARN", learnSkills, "Send learn request"));
                }
                if (Html.isEmpty(teachSkills) && Html.isEmpty(learnSkills)) {
                    sb.append("<p style=\"color:var(--muted)\">Save teach/learn skills in your profile first.</p>");
                }
                sb.append("</div>");
            }
        }

        sb.append("<h3 style=\"margin-top:1.5rem\">Incoming skill requests</h3>");
        boolean anyIncoming = false;
        if (incomingSkills != null) {
            for (SkillRequest sr : incomingSkills) {
                if (sr.getStatus() != SkillRequest.Status.PENDING) {
                    continue;
                }
                anyIncoming = true;
                sb.append("<div class=\"card\"><strong>").append(Html.esc(sr.getSkillName())).append("</strong> ");
                sb.append("<span class=\"badge\">").append(Html.esc(String.valueOf(sr.getMode()))).append("</span>");
                sb.append("<p>From ").append(Html.esc(sr.getSenderName())).append("</p>");
                sb.append("<form method=\"post\" action=\"/student/skill-accept\" style=\"display:inline\"><input type=\"hidden\" name=\"requestId\" value=\"")
                        .append(Html.esc(sr.getRequestId())).append("\"/><button class=\"btn btn-primary\" type=\"submit\">Accept</button></form> ");
                sb.append("<form method=\"post\" action=\"/student/skill-decline\" style=\"display:inline\"><input type=\"hidden\" name=\"requestId\" value=\"")
                        .append(Html.esc(sr.getRequestId())).append("\"/><button class=\"btn btn-secondary\" type=\"submit\">Decline</button></form></div>");
            }
        }
        if (!anyIncoming) {
            sb.append("<p>No incoming skill requests.</p>");
        }

        sb.append("<h3 style=\"margin-top:1.5rem\">Sent skill requests</h3>");
        if (Html.isEmpty(sentSkills)) {
            sb.append("<p>No sent skill requests.</p>");
        } else {
            for (SkillRequest sr : sentSkills) {
                sb.append("<div class=\"card\"><strong>").append(Html.esc(sr.getSkillName())).append("</strong> ");
                sb.append("<span class=\"badge\">").append(Html.esc(String.valueOf(sr.getMode()))).append("</span> ");
                sb.append("<span class=\"badge\">").append(Html.esc(String.valueOf(sr.getStatus()))).append("</span>");
                sb.append("<p>To ").append(Html.esc(sr.getReceiverId())).append("</p>");
                if (sr.getStatus() == SkillRequest.Status.PENDING) {
                    sb.append("<form method=\"post\" action=\"/student/skill-cancel\" style=\"margin-top:0.5rem\"><input type=\"hidden\" name=\"requestId\" value=\"")
                            .append(Html.esc(sr.getRequestId())).append("\"/><button class=\"btn btn-secondary\" type=\"submit\">Cancel request</button></form>");
                }
                sb.append("</div>");
            }
        }
        sb.append("</section>");
        return sb.toString();
    }

    private static String buildSkillForm(String receiverId, String mode, List<String> skills, String buttonLabel) {
        String heading = "TEACH".equals(mode) ? "I can teach them" : "I want to learn from them";
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"skill-request-block\"><h4>").append(heading).append("</h4>");
        sb.append("<form method=\"post\" action=\"/student/skill-request\" class=\"skill-form\">");
        sb.append("<input type=\"hidden\" name=\"receiverId\" value=\"").append(Html.esc(receiverId)).append("\"/>");
        sb.append("<input type=\"hidden\" name=\"mode\" value=\"").append(mode).append("\"/>");
        sb.append("<div class=\"skill-radio-grid\">");
        for (String sk : skills) {
            sb.append("<label class=\"skill-radio-label\"><input type=\"radio\" name=\"skillName\" value=\"")
                    .append(Html.esc(sk)).append("\"/><span>").append(Html.esc(sk)).append("</span></label>");
        }
        sb.append("<label class=\"skill-radio-label\"><input type=\"radio\" name=\"skillName\" value=\"__other__\"/><span>Other</span></label>");
        sb.append("</div><label>Other skill (if selected)</label><input name=\"otherSkill\" placeholder=\"Custom skill name\"/>");
        sb.append("<button class=\"btn btn-primary\" type=\"submit\">").append(buttonLabel).append("</button></form></div>");
        return sb.toString();
    }
}
