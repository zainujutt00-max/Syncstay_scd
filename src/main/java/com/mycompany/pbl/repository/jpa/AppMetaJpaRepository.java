package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.model.AppMeta;

public interface AppMetaJpaRepository extends JpaRepository<AppMeta, String> {
}
