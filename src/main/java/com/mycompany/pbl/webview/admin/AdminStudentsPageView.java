package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.RoommatePair;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminStudentsPageView extends AbstractJavaPageView {
    public AdminStudentsPageView() {
        super("admin/students");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Student> assignableStudents = Html.model(model, "assignableStudents");
        List<RoommatePair> roommatePairs = Html.model(model, "roommatePairs");
        List<Room> rooms = Html.model(model, "rooms");
        Map<String, List<Room>> roomsByStudent = Html.model(model, "roomsByStudent");
        Map<String, List<Room>> roomsByPair = Html.model(model, "roomsByPair");
        List<Student> students = Html.model(model, "students");
        List<UnblockRequest> pendingUnblockRequests = Html.model(model, "pendingUnblockRequests");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));

        if (!Html.isEmpty(pendingUnblockRequests)) {
            content.append("<div class=\"card\" style=\"border-left:4px solid #f59e0b;margin-bottom:1rem\">");
            content.append("<h3>Pending unblock requests</h3>");
            content.append("<table><tr><th>Student</th><th>Message</th><th>Actions</th></tr>");
            for (UnblockRequest req : pendingUnblockRequests) {
                String name = req.getStudentName() != null ? req.getStudentName() : req.getStudentId();
                content.append("<tr><td>").append(Html.esc(name)).append("<br><small style=\"color:var(--muted)\">")
                        .append(Html.esc(req.getStudentId())).append("</small></td><td>")
                        .append(Html.esc(req.getReason())).append("</td><td>");
                content.append("""
                        <form method="post" action="/admin/approve-unblock" style="display:inline">
                          <input type="hidden" name="requestId" value="%s"/>
                          <button class="btn btn-primary" type="submit">Approve</button>
                        </form>
                        <form method="post" action="/admin/reject-unblock" style="display:inline;margin-left:0.25rem">
                          <input type="hidden" name="requestId" value="%s"/>
                          <button class="btn btn-secondary" type="submit">Reject</button>
                        </form>
                        """.formatted(Html.esc(req.getRequestId()), Html.esc(req.getRequestId())));
                content.append("</td></tr>");
            }
            content.append("</table></div>");
        }

        if (!Html.isEmpty(roommatePairs) && !Html.isEmpty(rooms)) {
            content.append("<div class=\"card\" style=\"border-left:4px solid #22c55e;margin-bottom:1rem\">");
            content.append("<h3>Roommate pairs</h3>");
            content.append("<form method=\"post\" action=\"/admin/assign-room-pair\" id=\"pairAssignForm\">");
            content.append("<input type=\"hidden\" name=\"returnTo\" value=\"students\"/>");
            content.append("<label>Pair</label><select name=\"pairKey\" id=\"pairSelect\" required>");
            content.append("<option value=\"\">— Select pair —</option>");
            for (RoommatePair pair : roommatePairs) {
                String key = pair.getStudent1Id() + "|" + pair.getStudent2Id();
                content.append("<option value=\"").append(Html.esc(key)).append("\">")
                        .append(Html.esc(pair.getStudent1Name())).append(" + ")
                        .append(Html.esc(pair.getStudent2Name())).append(" (")
                        .append((int) pair.getCompatibilityScore()).append("%)</option>");
            }
            content.append("</select>");
            content.append("<label>Room</label><select name=\"roomId\" id=\"pairRoomSelect\" required>");
            content.append("<option value=\"\">— Select pair first —</option>");
            for (Room r : rooms) {
                if (r.getCapacity() >= 2 && r.canAccommodate(2)) {
                    content.append("<option value=\"").append(Html.esc(r.getRoomId())).append("\" hidden>")
                            .append(" cap ").append(r.getCapacity())
                            .append(", free ").append(r.getCapacity() - r.getCurrentOccupancy())
                            .append("</option>");
                }
            }
            content.append("</select><button class=\"btn btn-primary\" type=\"submit\" style=\"margin-top:0.75rem\">Assign pair to room</button></form></div>");
        }

        if (!Html.isEmpty(assignableStudents) && !Html.isEmpty(rooms)) {
            content.append("<div class=\"card\"><h3>Assign student</h3>");
            content.append("<form method=\"post\" action=\"/admin/assign-room\" id=\"singleAssignForm\">");
            content.append("<input type=\"hidden\" name=\"returnTo\" value=\"students\"/>");
            content.append("<label>Student</label><select name=\"studentId\" id=\"studentSelect\" required>");
            content.append("<option value=\"\">— Select student —</option>");
            for (Student s : assignableStudents) {
                content.append("<option value=\"").append(Html.esc(s.getStudentId())).append("\">")
                        .append(Html.esc(s.getName())).append(" (").append(Html.esc(s.getStudentId()));
                if (s.getRoommateId() != null && !s.getRoommateId().isBlank()) {
                    content.append(" — paired");
                }
                content.append(" · budget PKR ").append((long) s.getBudget());
                content.append(")</option>");
            }
            content.append("</select><label>Room</label><select name=\"roomId\" id=\"studentRoomSelect\" required>");
            content.append("<option value=\"\">— Select student first —</option>");
            for (Room r : rooms) {
                content.append("<option value=\"").append(Html.esc(r.getRoomId())).append("\" hidden>")
                        .append(" cap ").append(r.getCapacity())
                        .append(", occ ").append(r.getCurrentOccupancy()).append("</option>");
            }
            content.append("</select><button class=\"btn btn-primary\" type=\"submit\" style=\"margin-top:0.75rem\">Assign room</button></form></div>");
            content.append(buildPreferenceFilterScript(roomsByStudent, roomsByPair, rooms));
        } else if (Html.isEmpty(assignableStudents)) {
            content.append("<p class=\"card\" style=\"color:var(--muted);font-size:0.9rem\">Approve join requests on <a href=\"/admin/requests\">Requests</a> first.</p>");
        }

        content.append("<h3 style=\"margin-top:2rem\">Your hostel students</h3>");
        content.append("<table><tr><th>ID</th><th>Name</th><th>Gender</th><th>Room</th><th>Status</th><th>Payment</th><th>Actions</th></tr>");
        if (students != null) {
            for (Student s : students) {
                String room = formatRoomCell(s);
                String status = formatStudentStatus(s);
                content.append("<tr><td>").append(Html.esc(s.getStudentId())).append("</td><td>")
                        .append(Html.esc(s.getName())).append("</td><td>")
                        .append(Html.esc(s.getGender())).append("</td><td>")
                        .append(Html.esc(room)).append("</td><td>")
                        .append(Html.esc(status)).append("</td><td>")
                        .append(Html.esc(s.getPaymentStatus())).append("</td><td>");
                if (s.isAccountBlocked()) {
                    content.append("""
                            <form method="post" action="/admin/unblock-student" style="display:inline">
                              <input type="hidden" name="studentId" value="%s"/>
                              <button class="btn btn-primary" type="submit">Unblock</button>
                            </form>
                            """.formatted(Html.esc(s.getStudentId())));
                } else {
                    content.append("""
                            <form method="post" action="/admin/block-student" style="display:inline"
                                  onsubmit="return confirm('Block this student account? They will not be able to use the app until you unblock them.');">
                              <input type="hidden" name="studentId" value="%s"/>
                              <button class="btn btn-secondary" type="submit">Block</button>
                            </form>
                            """.formatted(Html.esc(s.getStudentId())));
                }
                content.append("</td></tr>");
            }
        }
        content.append("</table>");
        if (Html.isEmpty(students)) {
            content.append("<p style=\"color:var(--muted)\">No students linked to your hostel yet.</p>");
        }

        String header = PageLayout.wardenHeader(model, "Students");

        return PageLayout.page(model, "Students — Warden", header + "<div class=\"container\">" + content + "</div>");
    }

    private static String formatRoomCell(Student s) {
        if (s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()) {
            return s.getAssignedRoomId();
        }
        if ("left".equalsIgnoreCase(s.getAssignmentStatus()) && s.getLastLeftRoomId() != null) {
            return s.getLastLeftRoomId() + " (left)";
        }
        if (s.getLastLeftRoomId() != null && !s.getLastLeftRoomId().isBlank()) {
            return s.getLastLeftRoomId();
        }
        return "-";
    }

    private static String formatStudentStatus(Student s) {
        if (s.isAccountBlocked()) {
            return "Blocked";
        }
        if ("left".equalsIgnoreCase(s.getAssignmentStatus())) {
            return "Left room";
        }
        if (s.getAssignedRoomId() != null && !s.getAssignedRoomId().isBlank()) {
            return "In room";
        }
        return "Active";
    }

    private static String buildPreferenceFilterScript(Map<String, List<Room>> roomsByStudent,
                                                      Map<String, List<Room>> roomsByPair,
                                                      List<Room> allRooms) {
        String studentJson = toRoomIdsJson(roomsByStudent);
        String pairJson = toRoomIdsJson(roomsByPair);
        String roomLabels = allRooms.stream()
                .map(r -> "\"" + escapeJs(r.getRoomId()) + "\":\"" + escapeJs(r.getRoomId())
                        + " — cap " + r.getCapacity() + ", free "
                        + (r.getCapacity() - r.getCurrentOccupancy()) + "\"")
                .collect(Collectors.joining(","));
        return """
                <script>
                const roomsByStudent = %s;
                const roomsByPair = %s;
                const roomLabels = {%s};
                function filterStudentRooms() {
                  const sid = document.getElementById('studentSelect')?.value;
                  const sel = document.getElementById('studentRoomSelect');
                  if (!sel) return;
                  const allowed = sid ? (roomsByStudent[sid] || []) : [];
                  sel.innerHTML = '<option value="">— Select room —</option>';
                  allowed.forEach(id => {
                    const opt = document.createElement('option');
                    opt.value = id;
                    opt.textContent = roomLabels[id] || id;
                    sel.appendChild(opt);
                  });
                  if (allowed.length === 0 && sid) {
                    sel.innerHTML = '<option value="">No rooms match this student\\'s preferences</option>';
                  }
                }
                function filterPairRooms() {
                  const key = document.getElementById('pairSelect')?.value;
                  const sel = document.getElementById('pairRoomSelect');
                  if (!sel) return;
                  const allowed = key ? (roomsByPair[key] || []) : [];
                  sel.innerHTML = '<option value="">— Select room —</option>';
                  allowed.forEach(id => {
                    const opt = document.createElement('option');
                    opt.value = id;
                    opt.textContent = roomLabels[id] || id;
                    sel.appendChild(opt);
                  });
                  if (allowed.length === 0 && key) {
                    sel.innerHTML = '<option value="">No rooms match both students\\' preferences</option>';
                  }
                }
                document.getElementById('studentSelect')?.addEventListener('change', filterStudentRooms);
                document.getElementById('pairSelect')?.addEventListener('change', filterPairRooms);
                </script>
                """.formatted(studentJson, pairJson, roomLabels);
    }

    private static String toRoomIdsJson(Map<String, List<Room>> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, List<Room>> e : map.entrySet()) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append("\"").append(escapeJs(e.getKey())).append("\":[");
            List<Room> list = e.getValue();
            if (list != null) {
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        sb.append(",");
                    }
                    sb.append("\"").append(escapeJs(list.get(i).getRoomId())).append("\"");
                }
            }
            sb.append("]");
        }
        sb.append("}");
        return sb.toString();
    }

    private static String escapeJs(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
