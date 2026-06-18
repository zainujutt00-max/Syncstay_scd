package com.mycompany.pbl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.mycompany.pbl.Student;
import com.mycompany.pbl.repository.jpa.StudentJpaRepository;

@Repository
@Primary
public class JpaStudentRepository implements StudentRepository {

    private final StudentJpaRepository jpa;

    public JpaStudentRepository(StudentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Student> findAll() {
        return jpa.findAll();
    }

    @Override
    public void saveAll(List<Student> students) {
        jpa.saveAll(students);
    }

    @Override
    public Optional<Student> findById(String studentId) {
        return jpa.findById(studentId);
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return jpa.findByEmailIgnoreCase(email.trim());
    }
}
