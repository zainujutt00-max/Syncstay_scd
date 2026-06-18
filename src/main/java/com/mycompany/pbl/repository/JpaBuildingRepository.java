package com.mycompany.pbl.repository;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.repository.jpa.BuildingJpaRepository;

@Repository
@Primary
public class JpaBuildingRepository implements BuildingRepository {

    private final BuildingJpaRepository jpa;

    public JpaBuildingRepository(BuildingJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Building> findAll() {
        return jpa.findAll();
    }

    @Override
    public void saveAll(List<Building> buildings) {
        jpa.saveAll(buildings);
    }
}
