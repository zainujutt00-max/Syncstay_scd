package com.mycompany.pbl.repository.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.model.AdminAccount;

public interface AdminAccountJpaRepository extends JpaRepository<AdminAccount, Long> {

    Optional<AdminAccount> findByEmailIgnoreCase(String email);
}
