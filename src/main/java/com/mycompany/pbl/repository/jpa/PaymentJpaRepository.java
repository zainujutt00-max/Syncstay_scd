package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.model.PaymentRecord;

public interface PaymentJpaRepository extends JpaRepository<PaymentRecord, String> {
}
