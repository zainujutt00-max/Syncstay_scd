package com.mycompany.pbl.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mycompany.pbl.Room;

public interface RoomJpaRepository extends JpaRepository<Room, String> {
}
