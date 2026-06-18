package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.RoomPreferenceRequest;

public interface RoomPreferenceRequestJpaRepository extends JpaRepository<RoomPreferenceRequest, String> {
}
