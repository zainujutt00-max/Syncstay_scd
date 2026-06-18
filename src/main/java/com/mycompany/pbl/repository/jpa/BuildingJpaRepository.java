package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.Building;

public interface BuildingJpaRepository extends JpaRepository<Building, String> {
}
