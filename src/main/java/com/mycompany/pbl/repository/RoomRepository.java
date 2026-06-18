package com.mycompany.pbl.repository;

import com.mycompany.pbl.Room;

import java.util.List;

public interface RoomRepository {
    List<Room> findAll();
    void saveAll(List<Room> rooms);
}
