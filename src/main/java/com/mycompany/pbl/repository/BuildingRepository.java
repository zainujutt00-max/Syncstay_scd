package com.mycompany.pbl.repository;

import com.mycompany.pbl.Building;

import java.util.List;

public interface BuildingRepository {
    List<Building> findAll();
    void saveAll(List<Building> buildings);
}
