package com.mycompany.pbl.webview.student;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.utility.SkillCatalog;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class StudentProfilePageView extends AbstractJavaPageView {
    public StudentProfilePageView() {
        super("student/profile");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        Student student = Html.model(model, "student");
        List<String> departments = Html.model(model, "departments");
        boolean draftMode = Boolean.TRUE.equals(model.get("draftMode"));

        Collection<String> teachSelected = draftMode
                ? ViewParts.stringList(model.get("draftTeachSkills"))
                : Html.model(model, "teachSelected");
        Collection<String> learnSelected = draftMode
                ? ViewParts.stringList(model.get("draftLearnSkills"))
                : Html.model(model, "learnSelected");
        String otherTeach = draftMode
                ? Html.str(Html.model(model, "draftOtherTeach"), "")
                : Html.str(Html.model(model, "otherTeach"), "");
        String otherLearn = draftMode
                ? Html.str(Html.model(model, "draftOtherLearn"), "")
                : Html.str(Html.model(model, "otherLearn"), "");

        List<String> sports = ViewParts.stringList(model.get("sports"));
        List<String> gaming = ViewParts.stringList(model.get("gaming"));
        List<String> coding = ViewParts.stringList(model.get("coding"));
        List<String> design = ViewParts.stringList(model.get("design"));
        if (sports.isEmpty()) {
            sports = Arrays.asList(SkillCatalog.SPORTS);
        }
        if (gaming.isEmpty()) {
            gaming = Arrays.asList(SkillCatalog.GAMING);
        }
        if (coding.isEmpty()) {
            coding = Arrays.asList(SkillCatalog.CODING);
        }
        if (design.isEmpty()) {
            design = Arrays.asList(SkillCatalog.DESIGN);
        }

        String activeTab = Html.str(Html.model(model, "activeTab"), "profile");
        Object pendingCount = model.get("pendingCount");

        String locationSearchQuery = Html.str(Html.model(model, "locationSearchQuery"), "");
        String locationSearchStatus = Html.model(model, "locationSearchStatus");
        List<OsmPlace> locationSearchResults = Html.model(model, "locationSearchResults");

        String form = buildForm(model, student, departments, teachSelected, learnSelected, otherTeach, otherLearn,
                sports, gaming, coding, design, draftMode, locationSearchQuery, locationSearchStatus,
                locationSearchResults);

        String header = PageLayout.studentHeader(model, "Profile");

        String body = header + "<div class=\"container\">" + PageLayout.alerts(model) + form + "</div>"
                + PageLayout.studentNav(activeTab, pendingCount);
        return PageLayout.page(model, "Profile — SyncStay", "has-nav", body);
    }

    private String buildForm(Map<String, ?> model, Student student, List<String> departments,
                             Collection<String> teachSelected, Collection<String> learnSelected,
                             String otherTeach, String otherLearn,
                             List<String> sports, List<String> gaming,
                             List<String> coding, List<String> design,
                             boolean draftMode, String locationSearchQuery,
                             String locationSearchStatus, List<OsmPlace> locationSearchResults) {
        String rawName = draftRaw(model, "draftName", student != null ? student.getName() : "");
        String name = Html.esc(rawName);
        String email = student != null ? Html.esc(student.getEmail()) : "";
        String gender = student != null && student.getGender() != null ? Html.esc(student.getGender()) : "—";
        String rawPhone = draftRaw(model, "draftPhone",
                student != null && student.getPhoneNumber() != null ? student.getPhoneNumber() : "");
        String phone = Html.esc(rawPhone);
        String rawAge = draftMode
                ? Html.str(Html.model(model, "draftAge"), "")
                : (student != null && student.getAge() > 0 ? String.valueOf(student.getAge()) : "");
        String age = Html.esc(rawAge);
        String dept = draftMode
                ? Html.str(Html.model(model, "draftDepartment"), "")
                : (student != null ? student.getDepartment() : null);
        String sleep = draftMode
                ? Html.str(Html.model(model, "draftSleepSchedule"), "")
                : (student != null ? student.getSleepSchedule() : "");
        int studyHours = draftMode
                ? parseInt(Html.str(Html.model(model, "draftStudyHours"), "0"), student != null ? student.getStudyHoursPerDay() : 0)
                : (student != null ? student.getStudyHoursPerDay() : 0);
        int cleanliness = draftMode
                ? parseInt(Html.str(Html.model(model, "draftCleanliness"), "5"),
                student != null && student.getCleanlinessLevel() > 0 ? student.getCleanlinessLevel() : 5)
                : (student != null && student.getCleanlinessLevel() > 0 ? student.getCleanlinessLevel() : 5);
        int noise = draftMode
                ? parseInt(Html.str(Html.model(model, "draftNoise"), "5"),
                student != null && student.getNoiseTolerance() > 0 ? student.getNoiseTolerance() : 5)
                : (student != null && student.getNoiseTolerance() > 0 ? student.getNoiseTolerance() : 5);
        String guest = draftMode
                ? Html.str(Html.model(model, "draftGuestPolicy"), "")
                : (student != null ? student.getGuestPolicy() : "");
        boolean smoker = draftMode
                ? Boolean.TRUE.equals(model.get("draftSmoker"))
                : (student != null && student.isSmoker());
        double budget = draftMode
                ? parseDouble(Html.str(Html.model(model, "draftBudget"), "10000"),
                student != null && student.getBudget() > 0 ? student.getBudget() : 10000)
                : (student != null && student.getBudget() > 0 ? student.getBudget() : 10000);
        String prefLocRaw = draftMode
                ? Html.str(Html.model(model, "draftPreferredLocation"), "")
                : (student != null && student.getPreferredLocation() != null
                ? student.getPreferredLocation() : "");
        String prefLoc = Html.esc(prefLocRaw);

        boolean reqAc = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresAC"))
                : (student != null && student.isRequiresAC());
        boolean reqBath = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresAttachedBath"))
                : (student != null && student.isRequiresAttachedBath());
        boolean reqWifi = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresWifi"))
                : (student != null && student.isRequiresWifi());
        boolean reqFurn = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresFurnished"))
                : (student != null && student.isRequiresFurnished());
        boolean reqKitchen = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresKitchen"))
                : (student != null && student.isRequiresKitchen());
        boolean reqLaundry = draftMode ? Boolean.TRUE.equals(model.get("draftRequiresLaundry"))
                : (student != null && student.isRequiresLaundry());

        String searchResults = buildSearchResults(locationSearchResults, locationSearchQuery,
                rawName, rawPhone, rawAge, dept, teachSelected, learnSelected, otherTeach, otherLearn,
                sleep, studyHours, cleanliness, noise, guest, smoker, budget,
                reqAc, reqBath, reqWifi, reqFurn, reqKitchen, reqLaundry);
        String statusHtml = locationSearchStatus != null && !String.valueOf(locationSearchStatus).isBlank()
                ? "<p class=\"map-status\">" + Html.esc(locationSearchStatus) + "</p>"
                : "";

        StringBuilder sb = new StringBuilder();
        sb.append("<form method=\"post\" action=\"/student/profile\" class=\"card profile-form\">");

        sb.append("<section class=\"form-section\"><h3 class=\"form-section-title\">Personal Information</h3>");
        sb.append("<div class=\"form-grid-2\">");
        sb.append("<div><label>Full Name</label><input name=\"name\" value=\"").append(name).append("\" required/></div>");
        sb.append("<div><label>Email</label><div class=\"field-readonly\">").append(email).append("</div></div>");
        sb.append("<div><label>Gender</label><div class=\"field-readonly\">").append(gender).append("</div></div>");
        sb.append("<div><label>Phone</label><input name=\"phone\" type=\"tel\" placeholder=\"03xx-xxxxxxx\" value=\"").append(phone).append("\"/></div>");
        sb.append("<div><label>Age</label><input name=\"age\" type=\"number\" min=\"16\" max=\"40\" value=\"").append(age).append("\"/></div>");
        sb.append("<div><label>Department</label><select name=\"department\" required>");
        boolean deptBlank = dept == null || dept.isBlank();
        sb.append("<option value=\"\" disabled").append(deptBlank ? " selected" : "").append(">Select department</option>");
        if (departments != null) {
            for (String d : departments) {
                sb.append("<option value=\"").append(Html.esc(d)).append("\"")
                        .append(d.equals(dept) ? " selected" : "").append(">").append(Html.esc(d)).append("</option>");
            }
        }
        if (dept != null && !dept.isBlank() && (departments == null || !departments.contains(dept))) {
            sb.append("<option value=\"").append(Html.esc(dept)).append("\" selected>").append(Html.esc(dept)).append("</option>");
        }
        sb.append("</select></div></div></section>");

        sb.append("<section class=\"form-section\"><h3 class=\"form-section-title\">Skills I Can Teach</h3>");
        sb.append(ViewParts.skillCategory("teachSkills", teachSelected, "🏆 Sports", sports));
        sb.append(ViewParts.skillCategory("teachSkills", teachSelected, "🎮 Gaming", gaming));
        sb.append(ViewParts.skillCategory("teachSkills", teachSelected, "💻 Coding", coding));
        sb.append(ViewParts.skillCategory("teachSkills", teachSelected, "🎨 Design", design));
        sb.append("<label>Other skills to teach (comma separated)</label>");
        sb.append("<input name=\"otherTeach\" placeholder=\"e.g. Guitar, Cooking\" value=\"").append(Html.esc(otherTeach)).append("\"/></section>");

        sb.append("<section class=\"form-section\"><h3 class=\"form-section-title\">Skills I Want to Learn</h3>");
        sb.append(ViewParts.skillCategory("learnSkills", learnSelected, "🏆 Sports", sports));
        sb.append(ViewParts.skillCategory("learnSkills", learnSelected, "🎮 Gaming", gaming));
        sb.append(ViewParts.skillCategory("learnSkills", learnSelected, "💻 Coding", coding));
        sb.append(ViewParts.skillCategory("learnSkills", learnSelected, "🎨 Design", design));
        sb.append("<label>Other skills to learn (comma separated)</label>");
        sb.append("<input name=\"otherLearn\" placeholder=\"e.g. Piano, French\" value=\"").append(Html.esc(otherLearn)).append("\"/></section>");

        sb.append("<section class=\"form-section\"><h3 class=\"form-section-title\">Roommate Preferences</h3>");
        sb.append("<div class=\"form-grid-2\">");
        sb.append("<div><label>Sleep Schedule</label><select name=\"sleepSchedule\">");
        sb.append(option("early_bird", "Early Bird", sleep));
        sb.append(option("night_owl", "Night Owl", sleep));
        sb.append(option("flexible", "Flexible", sleep));
        sb.append("</select></div>");
        sb.append("<div><label>Study Hours / Day</label><input name=\"studyHours\" type=\"number\" min=\"0\" max=\"12\" value=\"").append(studyHours).append("\"/></div>");
        sb.append("<div><label>Cleanliness (1 for low, 10 for high)</label><input name=\"cleanliness\" type=\"number\" min=\"1\" max=\"10\" value=\"").append(cleanliness).append("\"/></div>");
        sb.append("<div><label>Noise Tolerance (1 for low, 10 for high)</label><input name=\"noise\" type=\"number\" min=\"1\" max=\"10\" value=\"").append(noise).append("\"/></div>");
        sb.append("<div><label>Guest Policy</label><select name=\"guestPolicy\">");
        sb.append(option("never", "Never", guest));
        sb.append(option("rarely", "Rarely", guest));
        sb.append(option("sometimes", "Sometimes", guest));
        sb.append(option("often", "Often", guest));
        sb.append("</select></div></div>");
        sb.append("<label class=\"inline-check\" style=\"margin-top:0.5rem\"><input type=\"checkbox\" name=\"smoker\" value=\"true\"")
                .append(ViewParts.checked(smoker)).append("/><span>Smoker</span></label></section>");

        sb.append("<section class=\"form-section\"><h3 class=\"form-section-title\">Room Preferences</h3>");
        sb.append("<div class=\"location-search-block\" style=\"margin-bottom:1rem\">");
        sb.append("<h4 class=\"form-section-title\" style=\"font-size:1rem;margin-bottom:0.35rem\">Location search</h4>");
        sb.append("<label>Search location</label>");
        sb.append("<div class=\"map-search-row\">");
        sb.append("<input name=\"locationSearch\" type=\"text\" placeholder=\"City or area\" value=\"")
                .append(Html.esc(locationSearchQuery)).append("\"/>");
        sb.append("<button type=\"submit\" formaction=\"/student/profile\" formmethod=\"get\" class=\"btn btn-secondary\">Search</button>");
        sb.append("</div>");
        sb.append(statusHtml);
        sb.append(searchResults);
        sb.append("</div>");
        sb.append("<div><label>Preferred Location <span style=\"color:#f59e0b\">*</span></label>");
        sb.append("<input name=\"preferredLocation\" required placeholder=\"City or area\" value=\"").append(prefLoc).append("\"/></div>");
        sb.append("<div><label>Monthly Budget (PKR)</label><input name=\"budget\" type=\"number\" min=\"0\" step=\"500\" value=\"").append(budget).append("\"/></div>");
        sb.append("<label>Required Amenities</label><div class=\"amenity-grid\">");
        sb.append(amenity("requiresAC", "AC", reqAc));
        sb.append(amenity("requiresAttachedBath", "Attached Bath", reqBath));
        sb.append(amenity("requiresWifi", "WiFi", reqWifi));
        sb.append(amenity("requiresFurnished", "Furnished", reqFurn));
        sb.append(amenity("requiresKitchen", "Kitchen", reqKitchen));
        sb.append(amenity("requiresLaundry", "Laundry", reqLaundry));
        sb.append("</div></section>");
        sb.append("<button type=\"submit\" class=\"btn btn-primary btn-block\">Save Profile</button></form>");
        return sb.toString();
    }

    private static String buildSearchResults(List<OsmPlace> results, String query,
                                             String name, String phone, String age, String dept,
                                             Collection<String> teachSelected, Collection<String> learnSelected,
                                             String otherTeach, String otherLearn, String sleep,
                                             int studyHours, int cleanliness, int noise, String guest,
                                             boolean smoker, double budget,
                                             boolean reqAc, boolean reqBath, boolean reqWifi,
                                             boolean reqFurn, boolean reqKitchen, boolean reqLaundry) {
        if (results == null || results.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("<ul class=\"map-results\">");
        for (OsmPlace place : results) {
            String href = "/student/profile?locationSearch=" + urlEnc(query)
                    + "&pickedLocation=" + urlEnc(place.getDisplayName())
                    + "&preferredLocation=" + urlEnc(place.getDisplayName())
                    + profilePreservationQuery(name, phone, age, dept, teachSelected, learnSelected,
                    otherTeach, otherLearn, sleep, studyHours, cleanliness, noise, guest, smoker,
                    budget, reqAc, reqBath, reqWifi, reqFurn, reqKitchen, reqLaundry);
            sb.append("<li><a href=\"").append(href).append("\">")
                    .append(Html.esc(place.getDisplayName())).append("</a></li>");
        }
        sb.append("</ul>");
        return sb.toString();
    }

    private static String profilePreservationQuery(String name, String phone, String age, String dept,
                                                   Collection<String> teachSelected, Collection<String> learnSelected,
                                                   String otherTeach, String otherLearn, String sleep,
                                                   int studyHours, int cleanliness, int noise, String guest,
                                                   boolean smoker, double budget,
                                                   boolean reqAc, boolean reqBath, boolean reqWifi,
                                                   boolean reqFurn, boolean reqKitchen, boolean reqLaundry) {
        StringBuilder sb = new StringBuilder();
        appendParam(sb, "name", name);
        appendParam(sb, "phone", phone);
        appendParam(sb, "age", age);
        appendParam(sb, "department", dept);
        if (teachSelected != null) {
            for (String skill : teachSelected) {
                appendParam(sb, "teachSkills", skill);
            }
        }
        if (learnSelected != null) {
            for (String skill : learnSelected) {
                appendParam(sb, "learnSkills", skill);
            }
        }
        appendParam(sb, "otherTeach", otherTeach);
        appendParam(sb, "otherLearn", otherLearn);
        appendParam(sb, "sleepSchedule", sleep);
        appendParam(sb, "studyHours", String.valueOf(studyHours));
        appendParam(sb, "cleanliness", String.valueOf(cleanliness));
        appendParam(sb, "noise", String.valueOf(noise));
        appendParam(sb, "guestPolicy", guest);
        if (smoker) {
            sb.append("&smoker=true");
        }
        appendParam(sb, "budget", String.valueOf(budget));
        if (reqAc) sb.append("&requiresAC=true");
        if (reqBath) sb.append("&requiresAttachedBath=true");
        if (reqWifi) sb.append("&requiresWifi=true");
        if (reqFurn) sb.append("&requiresFurnished=true");
        if (reqKitchen) sb.append("&requiresKitchen=true");
        if (reqLaundry) sb.append("&requiresLaundry=true");
        return sb.toString();
    }

    private static void appendParam(StringBuilder sb, String key, String value) {
        if (value != null && !value.isBlank()) {
            sb.append("&").append(key).append("=").append(urlEnc(value));
        }
    }

    private static String draftRaw(Map<String, ?> model, String key, String fallback) {
        if (Boolean.TRUE.equals(model.get("draftMode"))) {
            Object v = model.get(key);
            if (v != null) {
                return String.valueOf(v);
            }
        }
        return fallback != null ? fallback : "";
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String urlEnc(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String option(String value, String label, String current) {
        return "<option value=\"" + value + "\"" + (value.equals(current) ? " selected" : "") + ">" + label + "</option>";
    }

    private String amenity(String name, String label, boolean checked) {
        return "<label class=\"skill-check-label\"><input type=\"checkbox\" name=\"" + name
                + "\" value=\"true\"" + ViewParts.checked(checked) + "/><span>" + label + "</span></label>";
    }
}
