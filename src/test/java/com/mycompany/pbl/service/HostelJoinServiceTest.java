package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.HostelJoinRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HostelJoinServiceTest {

    private final HostelJoinService service = new HostelJoinService();

    @Test
    void canGenderRequestHostelWhenEligible() {
        Building b = new Building("H1", "Hostel A", "Boys", 3, 10, "admin1");
        assertTrue(service.canGenderRequestHostel("Male", b));
        assertFalse(service.canGenderRequestHostel("Female", b));
    }

    @Test
    void canStudentRequestWhenEligible() {
        Student s = new Student("s1", "p");
        s.setGender("Male");
        s.setPreferredLocation("Lahore");
        Building b = new Building("H1", "Hostel A", "Boys", 3, 10, "admin1");
        b.setLocation("Lahore, Pakistan");
        assertTrue(service.canStudentRequestHostel(s, b, false));
    }

    @Test
    void cannotRequestWithoutLocation() {
        Student s = new Student("s1", "p");
        s.setGender("Male");
        Building b = new Building("H1", "Hostel A", "Boys", 3, 10, "admin1");
        b.setLocation("Lahore, Pakistan");
        assertFalse(service.canStudentRequestHostel(s, b, false));
    }

    @Test
    void cannotRequestWhenGenderMismatch() {
        Student s = new Student("s1", "p");
        s.setGender("Female");
        Building b = new Building("H1", "Hostel A", "Boys", 3, 10, "admin1");
        assertFalse(service.canStudentRequestHostel(s, b, false));
    }

    @Test
    void cannotRequestWhenAlreadyBookedOrPending() {
        Student s = new Student("s1", "p");
        s.setGender("Male");
        Building b = new Building("H1", "Hostel A", "Boys", 3, 10, "admin1");
        assertFalse(service.canStudentRequestHostel(s, b, true));
    }

    @Test
    void cannotRequestWithoutWarden() {
        Student s = new Student("s1", "p");
        s.setGender("Female");
        s.setPreferredLocation("Lahore");
        Building b = new Building("H1", "Hostel A", "Girls", 3, 10, null);
        b.setOwnerId("owner@owner.com");
        b.setLocation("Lahore, Pakistan");
        assertFalse(service.canStudentRequestHostel(s, b, false));
    }

    @Test
    void isStudentBookedFromJoinList() {
        HostelJoinRequest j = new HostelJoinRequest("H1", "s1", "admin", "Boys", false);
        j.setStatus(HostelJoinRequest.Status.BOOKED);
        assertTrue(service.isStudentBooked("s1", List.of(j), false));
        assertFalse(service.isStudentBooked("s2", List.of(j), false));
    }
}
