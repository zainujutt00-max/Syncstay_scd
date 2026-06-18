package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.model.UnblockRequest;

public interface UnblockRequestJpaRepository extends JpaRepository<UnblockRequest, String> {
}
