package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoomPreferenceRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.RoommatePair;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminRoomsPageView extends AbstractJavaPageView {
    public AdminRoomsPageView() {
        super("admin/rooms");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> buildings = Html.model(model, "buildings");
        List<Student> assignableStudents = Html.model(model, "assignableStudents");
        List<Room> rooms = Html.model(model, "rooms");
        long assignedStudentCount = model.get("assignedStudentCount") instanceof Number n ? n.longValue() : 0;
        boolean hasOccupiedRooms = rooms != null && rooms.stream().anyMatch(r -> r.getCurrentOccupancy() > 0);
        List<RoomPreferenceRequest> roomPreferenceRequests = Html.model(model, "roomPreferenceRequests");
        List<RoommatePair> roommatePairs = Html.model(model, "roommatePairs");
        Map<String, List<Student>> matchingStudentsByRoom = Html.model(model, "matchingStudentsByRoom");
        Map<String, List<RoommatePair>> matchingPairsByRoom = Html.model(model, "matchingPairsByRoom");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));

        if (!Html.isEmpty(roomPreferenceRequests)) {
            content.append("<div class=\"card\" style=\"border-left:4px solid #6366f1;margin-bottom:1rem\">");
            content.append("<h3 style=\"margin:0 0 .5rem\">Student room requests</h3>");
            for (RoomPreferenceRequest req : roomPreferenceRequests) {
                content.append("<p><strong>").append(Html.esc(req.getStudentName())).append("</strong> wants ");
                content.append("<strong>").append(Html.esc(req.getRoomId())).append("</strong></p>");
            }
            content.append("</div>");
        }

        if (!Html.isEmpty(buildings)) {
            content.append("<div class=\"card\"><h3>Your hostels</h3>");
            for (Building b : buildings) {
                content.append("<p><strong>").append(Html.esc(b.getBuildingName()))
                        .append("</strong> <span class=\"badge\">").append(Html.esc(b.getHostelSide()))
                        .append("</span> <span style=\"color:var(--muted)\">(").append(Html.esc(b.getBuildingId()))
                        .append(")</span> · rent PKR ").append((long) b.getRentPerMonth()).append("/mo</p>");
            }
            if (Html.isEmpty(assignableStudents)) {
                if (assignedStudentCount > 0 || hasOccupiedRooms) {
                    content.append("<p class=\"alert alert-success\" style=\"margin-top:0.75rem\">All students assigned.</p>");
                } else {
                    content.append("<p class=\"alert alert-error\" style=\"margin-top:0.75rem\">No students waiting. <a href=\"/admin/requests\">Requests</a></p>");
                }
            }
            content.append("</div>");
        } else {
            content.append("<p class=\"card\" style=\"color:var(--muted)\">No hostel assigned yet. Contact the platform admin or hostel owner.</p>");
        }

        if (rooms != null) {
            for (Room r : rooms) {
                List<Student> matchingStudents = matchingStudentsByRoom != null
                        ? matchingStudentsByRoom.getOrDefault(r.getRoomId(), List.of()) : List.of();
                List<RoommatePair> matchingPairs = matchingPairsByRoom != null
                        ? matchingPairsByRoom.getOrDefault(r.getRoomId(), List.of()) : List.of();
                content.append(buildRoomCard(r, matchingStudents, roomPreferenceRequests, matchingPairs));
            }
        }
        if (!Html.isEmpty(buildings) && Html.isEmpty(rooms)) {
            content.append("<p style=\"color:var(--muted)\">No room records for this hostel yet.</p>");
        }

        String header = PageLayout.wardenHeader(model, "Rooms");

        return PageLayout.page(model, "Rooms — Warden", header + "<div class=\"container\">" + content + "</div>");
    }

    private String buildRoomCard(Room r, List<Student> matchingStudents, List<RoomPreferenceRequest> allRequests,
                                 List<RoommatePair> matchingPairs) {
        List<RoomPreferenceRequest> forRoom = pendingForRoom(allRequests, r.getRoomId());
        String building = r.getBuildingId() != null ? r.getBuildingId() : r.getBlockName();
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><strong>").append(Html.esc(r.getRoomId())).append("</strong>");
        sb.append(" <span style=\"color:var(--muted);font-size:0.85rem\"> · ").append(Html.esc(building)).append("</span>");
        sb.append(" <span class=\"badge\">").append(Html.esc(r.getStatus())).append("</span>");
        sb.append("<p>Cap ").append(r.getCapacity()).append(", occ ").append(r.getCurrentOccupancy()).append("</p>");
        double price = com.mycompany.pbl.utility.RoomPricingUtils.calculateMonthlyPricePerBed(r);
        sb.append("<p>PKR ").append(String.format("%.0f", price)).append("/bed</p>");
        sb.append("<p style=\"color:var(--muted);font-size:0.85rem\">Amenities: ");
        sb.append(r.isHasAC() ? "AC " : "").append(r.isHasWifi() ? "WiFi " : "")
                .append(r.isHasAttachedBathroom() ? "Bath " : "").append(r.isHasFurnished() ? "Furnished " : "")
                .append(r.isHasKitchen() ? "Kitchen " : "").append(r.isHasLaundry() ? "Laundry" : "");
        sb.append("</p>");
        if (!forRoom.isEmpty()) {
            sb.append("<p style=\"color:#6366f1;font-size:0.9rem\"><strong>Requested by:</strong> ");
            sb.append(forRoom.stream().map(RoomPreferenceRequest::getStudentName).map(Html::esc).reduce((a, b) -> a + ", " + b).orElse(""));
            sb.append("</p>");
        }
        sb.append("<div style=\"margin-top:0.75rem;border-top:1px solid var(--border);padding-top:0.75rem\">");
        sb.append("<h4 style=\"margin:0 0 0.5rem\">Room amenities</h4>");
        sb.append("<form method=\"post\" action=\"/admin/room-amenities\" class=\"amenity-grid\" style=\"margin-bottom:0.75rem\">");
        sb.append("<input type=\"hidden\" name=\"roomId\" value=\"").append(Html.esc(r.getRoomId())).append("\"/>");
        sb.append(amenityCheckbox("hasAC", r.isHasAC()));
        sb.append(amenityCheckbox("hasAttachedBathroom", r.isHasAttachedBathroom()));
        sb.append(amenityCheckbox("hasWifi", r.isHasWifi()));
        sb.append(amenityCheckbox("hasFurnished", r.isHasFurnished()));
        sb.append(amenityCheckbox("hasKitchen", r.isHasKitchen()));
        sb.append(amenityCheckbox("hasLaundry", r.isHasLaundry()));
        sb.append("<div style=\"grid-column:1/-1;margin-top:0.5rem\"><button class=\"btn btn-secondary\" type=\"submit\">Save amenities</button></div></form></div>");

        if (r.canAccommodate(2) && !Html.isEmpty(matchingPairs)) {
            sb.append("<div style=\"margin-top:0.75rem;border-top:1px solid var(--border);padding-top:0.75rem\">");
            sb.append("<h4 style=\"margin:0 0 0.5rem\">Assign roommate pair</h4>");
            sb.append("<form method=\"post\" action=\"/admin/assign-room-pair\">");
            sb.append("<input type=\"hidden\" name=\"returnTo\" value=\"rooms\"/>");
            sb.append("<input type=\"hidden\" name=\"roomId\" value=\"").append(Html.esc(r.getRoomId())).append("\"/>");
            sb.append("<label>Pair</label><select name=\"pairKey\" required><option value=\"\">— Select pair —</option>");
            for (RoommatePair pair : matchingPairs) {
                sb.append("<option value=\"").append(Html.esc(pair.getStudent1Id())).append("|")
                        .append(Html.esc(pair.getStudent2Id())).append("\">")
                        .append(Html.esc(pair.getStudent1Name())).append(" + ")
                        .append(Html.esc(pair.getStudent2Name())).append(" (")
                        .append((int) pair.getCompatibilityScore()).append("%)</option>");
            }
            sb.append("</select><button class=\"btn btn-primary\" type=\"submit\" style=\"margin-top:0.5rem\">Assign pair here</button></form></div>");
        }

        if (r.isAvailable() && !matchingStudents.isEmpty()) {
            sb.append("<div style=\"margin-top:0.75rem;border-top:1px solid var(--border);padding-top:0.75rem\">");
            sb.append("<h4 style=\"margin:0 0 0.5rem\">Assign student</h4>");
            sb.append("<form method=\"post\" action=\"/admin/assign-room\"><input type=\"hidden\" name=\"returnTo\" value=\"rooms\"/>");
            sb.append("<input type=\"hidden\" name=\"roomId\" value=\"").append(Html.esc(r.getRoomId())).append("\"/>");
            sb.append("<label>Student</label><select name=\"studentId\" required><option value=\"\">— Select student —</option>");
            for (Student s : matchingStudents) {
                boolean preferred = forRoom.stream().anyMatch(req -> s.getStudentId().equals(req.getStudentId()));
                sb.append("<option value=\"").append(Html.esc(s.getStudentId())).append("\"")
                        .append(preferred ? " selected" : "").append(">")
                        .append(Html.esc(s.getName())).append(" (").append(Html.esc(s.getStudentId()));
                if (preferred) {
                    sb.append(" — requested this room");
                }
                if (s.getRoommateId() != null && !s.getRoommateId().isBlank()) {
                    sb.append(" — paired");
                }
                sb.append(" · budget PKR ").append((long) s.getBudget());
                sb.append(")</option>");
            }
            sb.append("</select><button class=\"btn btn-primary\" type=\"submit\" style=\"margin-top:0.5rem\">Assign room</button></form></div>");
        } else if (r.isAvailable() && matchingStudents.isEmpty()) {
            sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin-top:0.5rem\">No matching students.</p>");
        } else if (!r.isAvailable()) {
            sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin-top:0.5rem\">Not available.</p>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String amenityCheckbox(String name, boolean checked) {
        String label = switch (name) {
            case "hasAC" -> "AC";
            case "hasAttachedBathroom" -> "Attached Bath";
            case "hasWifi" -> "WiFi";
            case "hasFurnished" -> "Furnished";
            case "hasKitchen" -> "Kitchen";
            case "hasLaundry" -> "Laundry";
            default -> name;
        };
        return "<label class=\"skill-check-label\"><input type=\"checkbox\" name=\"" + name
                + "\" value=\"true\"" + ViewParts.checked(checked) + "/><span>" + label + "</span></label>";
    }

    private static List<RoomPreferenceRequest> pendingForRoom(List<RoomPreferenceRequest> all, String roomId) {
        if (all == null || roomId == null) {
            return List.of();
        }
        return all.stream()
                .filter(r -> roomId.equals(r.getRoomId()))
                .filter(r -> r.getStatus() == RoomPreferenceRequest.Status.PENDING)
                .toList();
    }
}
