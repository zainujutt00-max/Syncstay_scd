package com.mycompany.pbl.repository.jpa;

import com.mycompany.pbl.model.OwnerAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerAccountJpaRepository extends JpaRepository<OwnerAccount, String> {
    Optional<OwnerAccount> findByEmailIgnoreCase(String email);
}
