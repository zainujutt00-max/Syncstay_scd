package com.mycompany.pbl.repository;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.mycompany.pbl.Room;
import com.mycompany.pbl.repository.jpa.RoomJpaRepository;

@Repository
@Primary
public class JpaRoomRepository implements RoomRepository {

    private final RoomJpaRepository jpa;

    public JpaRoomRepository(RoomJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Room> findAll() {
        return jpa.findAll();
    }

    @Override
    public void saveAll(List<Room> rooms) {
        jpa.saveAll(rooms);
    }
}
