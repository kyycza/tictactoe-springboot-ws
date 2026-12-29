package com.svi.training.tictactoe.repository;

import com.svi.training.tictactoe.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    Optional<Room> findByCode(String code);

    List<Room> findAll();

    void save(Room room);
}
