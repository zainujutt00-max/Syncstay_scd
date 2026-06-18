package com.mycompany.pbl.webview;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateMatchingEngine.StudentMatch;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.RoommatePair;
import com.mycompany.pbl.model.UnblockRequest;
import com.mycompany.pbl.webview.admin.AdminStudentsPageView;
import com.mycompany.pbl.webview.student.StudentViewParts;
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
class WebviewDedicatedRenderTest {

    @Autowired
    private AdminStudentsPageView adminStudentsPageView;

    @Test
    void adminStudentsPageWithFullAssignmentModel() throws Exception {
        Student s1 = new Student("s1@test.com", "p");
        s1.setName("Student One");
        s1.setBudget(50000);
        s1.setRoommateId("s2@test.com");
        Student s2 = new Student("s2@test.com", "p");
        s2.setName("Student Two");
        Room room = new Room("R1", "B1", 1, "101", 2);
        room.setHasAC(true);
        room.setMonthlyPricePerBed(15000);
        RoommatePair pair = new RoommatePair(s1.getStudentId(), s2.getStudentId(), s1.getName(), s2.getName(), 88.0);
        UnblockRequest unblock = new UnblockRequest(s1.getStudentId(), "Please");

        Map<String, Object> model = new HashMap<>();
        model.put("assignableStudents", List.of(s1));
        model.put("roommatePairs", List.of(pair));
        model.put("rooms", List.of(room));
        model.put("roomsByStudent", Map.of(s1.getStudentId(), List.of(room)));
        model.put("roomsByPair", Map.of(pair.pairKey(), List.of(room)));
        model.put("unblockRequests", List.of(unblock));
        model.put("students", List.of(s1, s2));

        MockHttpServletResponse response = new MockHttpServletResponse();
        adminStudentsPageView.render(model, new MockHttpServletRequest(), response);
        String html = response.getContentAsString();
        assertFalse(html.isBlank());
        assertTrue(html.contains("Assign student"));
        assertTrue(html.contains("Roommate pairs"));
    }

    @Test
    void studentViewPartsAllBranches() {
        Student student = new Student("s@test.com", "p");
        student.setName("Tester");
        student.setSkills("Java, Python");
        Student partner = new Student("p@test.com", "p");
        partner.setName("Partner");
        student.setRoommateId(partner.getStudentId());

        Map<String, Object> paired = new HashMap<>();
        paired.put("student", student);
        paired.put("roommatePartner", partner);
        paired.put("booked", true);
        assertTrue(StudentViewParts.buildRoommatesSection(paired).contains("Paired"));

        StudentMatch match = new StudentMatch(partner, 80.0);
        RoommateRequest incoming = new RoommateRequest(student.getStudentId(), partner.getStudentId(), "Tester", 85);
        Map<String, Object> active = new HashMap<>();
        active.put("student", student);
        active.put("booked", true);
        active.put("suggestedRoommates", List.of(match));
        active.put("incomingRoommates", List.of(incoming));
        active.put("sentRoommates", List.of(incoming));
        assertFalse(StudentViewParts.buildRoommatesSection(active).isBlank());

        SkillRequest skill = new SkillRequest(student.getStudentId(), partner.getStudentId(),
                "Tester", "Java", SkillRequest.Mode.TEACH);
        Map<String, Object> skills = new HashMap<>();
        skills.put("student", student);
        skills.put("booked", true);
        skills.put("peers", List.of(partner));
        skills.put("incomingSkills", List.of(skill));
        skills.put("sentSkills", List.of(skill));
        assertFalse(StudentViewParts.buildSkillsSection(skills).isBlank());
    }
}
