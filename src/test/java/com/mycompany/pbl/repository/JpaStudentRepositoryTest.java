package com.mycompany.pbl.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.repository.jpa.StudentJpaRepository;

@ExtendWith(MockitoExtension.class)
class JpaStudentRepositoryTest {

    @Mock
    private StudentJpaRepository jpa;

    @InjectMocks
    private JpaStudentRepository repository;

    @Test
    void findByEmailNullReturnsEmpty() {
        assertTrue(repository.findByEmail(null).isEmpty());
    }

    @Test
    void findByEmailTrimsAndDelegates() {
        Student student = new Student();
        when(jpa.findByEmailIgnoreCase("a@student.com")).thenReturn(Optional.of(student));

        Optional<Student> found = repository.findByEmail("  a@student.com  ");

        assertTrue(found.isPresent());
        assertEquals(student, found.get());
        verify(jpa).findByEmailIgnoreCase("a@student.com");
    }

    @Test
    void findByIdDelegates() {
        Student student = new Student();
        when(jpa.findById("s1")).thenReturn(Optional.of(student));

        assertEquals(student, repository.findById("s1").orElseThrow());
    }

    @Test
    void findAllAndSaveAllDelegate() {
        List<Student> students = List.of(new Student());
        when(jpa.findAll()).thenReturn(students);

        assertEquals(students, repository.findAll());
        repository.saveAll(students);
        verify(jpa).saveAll(students);
    }
}
