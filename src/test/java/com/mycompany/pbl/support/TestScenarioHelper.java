package com.mycompany.pbl.support;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.config.WebConfig;
import com.mycompany.pbl.model.AdminAccount;
import com.mycompany.pbl.model.HostelJoinRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;
import org.springframework.mock.web.MockHttpSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class TestScenarioHelper {
    private TestScenarioHelper() {
    }

    public static String createOwner(AppStateService app, String prefix) {
        String email = prefix + System.nanoTime() + "@owner.com";
        assertTrue(app.signupOwner(email, "123456", "Owner " + prefix));
        return email;
    }

    public static String createWarden(AppStateService app, String ownerEmail, String prefix) {
        return createWarden(app, ownerEmail, prefix, "Male");
    }

    public static String createWarden(AppStateService app, String ownerEmail, String prefix, String gender) {
        String email = prefix + System.nanoTime() + "@warden.com";
        assertTrue(app.signupAdmin(email, "123456", "Warden " + prefix, gender));
        AdminAccount admin = app.findAdminByEmail(email);
        assertNotNull(admin);
        assertTrue(app.approveAdminRegistration(String.valueOf(admin.getAdminId())));
        return email;
    }

    public static Student createStudent(AppStateService app, String prefix, String gender) {
        String email = prefix + System.nanoTime() + "@student.com";
        assertTrue(app.signupStudent(email, "secret1", prefix, gender));
        Student student = app.findStudentByEmail(email);
        assertNotNull(student);
        return student;
    }

    public static Building createApprovedHostel(AppStateService app, String ownerEmail, String side) {
        String location = "Lahore";
        assertTrue(app.submitOwnerHostelRegistration(ownerEmail,
                "Hostel " + System.nanoTime(), side, location, 25000.0, new int[]{2, 2}));
        List<HostelRegistrationRequest> pending = app.getPendingOwnerHostelRequests();
        assertFalse(pending.isEmpty());
        HostelRegistrationRequest req = pending.get(pending.size() - 1);
        assertTrue(app.approveOwnerHostelRequest(req.getRequestId()));
        return app.getBuildings().stream()
                .filter(b -> ownerEmail.equals(b.getOwnerId()))
                .reduce((a, c) -> c)
                .orElseThrow();
    }

    public static void assignWarden(AppStateService app, Building building, String wardenEmail) {
        assertTrue(app.assignAdminToBuilding(building.getBuildingId(), wardenEmail));
    }

    public static void prepareStudentForHostel(AppStateService app, Student student, Building building) {
        student.setProfileCompleted(true);
        student.setPreferredLocation(building.getLocation() != null ? building.getLocation() : "Lahore");
        if ("Boys".equalsIgnoreCase(building.getHostelSide())) {
            student.setGender("Male");
        } else if ("Girls".equalsIgnoreCase(building.getHostelSide())) {
            student.setGender("Female");
        }
        app.saveStudent(student);
    }

    public static void bookStudent(AppStateService app, Student student, Building building) {
        prepareStudentForHostel(app, student, building);
        assertTrue(app.sendStudentHostelRequest(student.getStudentId(), building.getBuildingId()));
        HostelJoinRequest pending = app.getPendingStudentHostelJoin(student.getStudentId()).orElseThrow();
        app.approveStudentHostelRequest(pending.getRequestId());
        List<Room> rooms = app.getRecommendedRooms(student.getStudentId());
        if (!rooms.isEmpty()) {
            app.assignRoom(student.getStudentId(), rooms.get(0).getRoomId());
            app.acceptRoom(student.getStudentId());
            Student refreshed = app.getStudent(student.getStudentId());
            double due = refreshed.getOutstandingBalance();
            if (due > 0) {
                app.recordPayment(student.getStudentId(), due, "Cash");
            }
        }
    }

    public static MockHttpSession studentSession(Student student) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.STUDENT, student.getStudentId(), student.getName(), student.getEmail()));
        return session;
    }

    public static MockHttpSession wardenSession(String wardenEmail) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.WARDEN, wardenEmail, "Warden", wardenEmail));
        return session;
    }

    public static MockHttpSession ownerSession(String ownerEmail) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.OWNER, ownerEmail, "Owner", ownerEmail));
        return session;
    }

    public static MockHttpSession superAdminSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(WebConfig.SESSION_USER,
                new SessionUser(UserRole.SUPER_ADMIN, "admin@syncstay.com", "Platform Admin", "admin@syncstay.com"));
        return session;
    }
}
