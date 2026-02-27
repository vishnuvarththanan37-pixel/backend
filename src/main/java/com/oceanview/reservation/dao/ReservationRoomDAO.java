package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.ReservationRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRoomDAO extends JpaRepository<ReservationRoom, Integer> {
    List<ReservationRoom> findByReservationId(Integer reservationId);
    
    void deleteByReservationId(Integer reservationId);
}

