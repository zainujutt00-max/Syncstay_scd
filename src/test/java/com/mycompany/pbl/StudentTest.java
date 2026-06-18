package com.mycompany.pbl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class StudentTest {

    @Test
    public void testPaymentStatusPaidAndOutstanding() {
        Student s = new Student();
        s.setHostelFeeDue(1000.0);
        s.recordHostelPayment(1000.0);
        assertEquals("Paid", s.getPaymentStatus());
        assertEquals(0.0, s.getOutstandingBalance());
    }

    @Test
    public void testPaymentStatusPartial() {
        Student s = new Student();
        s.setHostelFeeDue(1000.0);
        s.recordHostelPayment(400.0);
        assertEquals("Partial", s.getPaymentStatus());
        assertEquals(600.0, s.getOutstandingBalance());
    }

    @Test
    public void testRecordHostelPaymentMarksFullyPaid() {
        Student s = new Student();
        s.setHostelFeeDue(1000.0);
        s.recordHostelPayment(1000.0);

        assertEquals(0.0, s.getHostelFeeDue());
        assertEquals(1000.0, s.getHostelFeePaid());
        assertEquals(0.0, s.getOutstandingBalance());
        assertEquals("Paid", s.getPaymentStatus());
    }

    @Test
    public void testRecordHostelPaymentHandlesRoundingGap() {
        Student s = new Student();
        s.setHostelFeeDue(1000.0);
        s.recordHostelPayment(999.99);
        assertEquals("Partial", s.getPaymentStatus());
        assertEquals(0.01, s.getOutstandingBalance());

        s.recordHostelPayment(0.01);
        assertEquals(0.0, s.getHostelFeeDue());
        assertEquals(1000.0, s.getHostelFeePaid());
        assertEquals("Paid", s.getPaymentStatus());
    }

    @Test
    public void testHostelSideFromGender() {
        Student s = new Student();
        s.setGender("female");
        assertEquals("Girls", s.getHostelSide());
        s.setGender("male");
        assertEquals("Boys", s.getHostelSide());
        s.setGender(null);
        assertEquals("General", s.getHostelSide());
    }

    @Test
    public void testCopyFromAndConstructors() {
        Student original = new Student("id1", "name1", "e1@test.com");
        original.setAge(20);
        original.setDepartment("CS");
        original.setQuizCompleted(true);

        Student copy = new Student();
        copy.copyFrom(original);
        assertEquals("id1", copy.getStudentId());
        assertEquals("name1", copy.getName());
        assertEquals(20, copy.getAge());
        assertEquals(true, copy.isQuizCompleted());

        Student withPass = new Student("id2", "pass2");
        assertEquals("id2", withPass.getStudentId());
        assertEquals("pass2", withPass.getPassword());
    }
}
