package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.model.AppNotification;

public interface NotificationJpaRepository extends JpaRepository<AppNotification, String> {
}
