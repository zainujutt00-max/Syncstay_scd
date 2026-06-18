package com.mycompany.pbl.webview.admin;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.AdminAccount;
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

@SpringBootTest
class AdminRoomsPageViewTest {

    @Autowired
    private AdminRoomsPageView adminRoomsPageView;

    @Test
    void rendersWithRoomsAndStudents() throws Exception {
        Student student = new Student("s@test.com", "p");
        student.setName("Student");
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        room.setMonthlyPricePerBed(15000);
        AdminAccount admin = new AdminAccount("w1", "w@test.com", "p", "Warden", true);
        SessionUser user = new SessionUser(UserRole.WARDEN, "w@test.com", "Warden", "w@test.com");

        Map<String, Object> model = new HashMap<>();
        model.put("user", user);
        model.put("rooms", List.of(room));
        model.put("students", List.of(student));
        model.put("assignableStudents", List.of(student));
        model.put("bookedStudents", List.of(student));

        MockHttpServletResponse response = new MockHttpServletResponse();
        adminRoomsPageView.render(model, new MockHttpServletRequest(), response);
        assertFalse(response.getContentAsString().isBlank());
    }
}
