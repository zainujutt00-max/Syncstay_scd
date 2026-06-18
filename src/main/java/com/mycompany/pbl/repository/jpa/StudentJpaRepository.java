package com.mycompany.pbl.repository.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.Student;

public interface StudentJpaRepository extends JpaRepository<Student, String> {
    Optional<Student> findByEmailIgnoreCase(String email);
}
