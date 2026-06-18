package com.mycompany.pbl.webview.student;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoomPreferenceRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.BookingStatus;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class StudentRoomsPageViewTest {

    @Autowired
    private StudentRoomsPageView studentRoomsPageView;

    @Test
    void rendersSuggestedPaymentAndAssignedViews() throws Exception {
        Student student = new Student("s@test.com", "p");
        student.setName("Student");
        student.setAssignedRoomId("R1");
        student.setHostelFeeDue(5000);
        student.setHostelFeePaid(1000);
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setMonthlyPricePerBed(12000);
        RoomPreferenceRequest pref = new RoomPreferenceRequest(
                student.getStudentId(), student.getName(), "R2", "B1");
        SessionUser user = new SessionUser(UserRole.STUDENT, student.getStudentId(), student.getName(), student.getEmail());

        for (String view : List.of("suggested", "payment", "assigned")) {
            Map<String, Object> model = new HashMap<>();
            model.put("student", student);
            model.put("user", user);
            model.put("view", view);
            model.put("booked", true);
            model.put("recommended", List.of(room));
            model.put("roomCosts", Map.of(room.getRoomId(), 12000.0));
            model.put("sentRoomRequests", List.of(pref));
            model.put("bookingStatus", BookingStatus.ASSIGNED);
            model.put("assignedRoom", room);
            model.put("pendingCount", 1);

            MockHttpServletResponse response = new MockHttpServletResponse();
            studentRoomsPageView.render(model, new MockHttpServletRequest(), response);
            String html = response.getContentAsString();
            assertFalse(html.isBlank(), "view=" + view);
            assertTrue(html.contains("Rooms") || html.contains("Payment") || html.contains("Assigned")
                    || html.contains("Suggested"), view);
        }
    }
}
