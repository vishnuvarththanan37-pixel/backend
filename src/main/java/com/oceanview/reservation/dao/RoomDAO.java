package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomDAO extends JpaRepository<Room, Integer> {

    List<Room> findByRoomTypeAndIsAvailable(String roomType, Boolean isAvailable);

    Optional<Room> findFirstByRoomTypeAndIsAvailable(String roomType, Boolean isAvailable);

    @Query("SELECT COUNT(r) FROM Room r WHERE r.roomType = :roomType AND r.isAvailable = true")
    Long countAvailableRoomsByType(@Param("roomType") String roomType);
}
