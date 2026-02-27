package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * DAO Pattern Implementation
 * Data Access Object for Reservation entity
 */
@Repository
public interface ReservationDAO extends JpaRepository<Reservation, Integer> {
    List<Reservation> findByUserId(Integer userId);
    
    List<Reservation> findByGuestNameContainingIgnoreCase(String guestName);
    
    // For standard enum-based room types (legacy)
    @Query("SELECT r FROM Reservation r WHERE r.roomType = :roomType " +
           "AND r.status = 'confirmed' " +
           "AND ((r.checkIn <= :checkIn AND r.checkOut > :checkIn) OR " +
           "(r.checkIn < :checkOut AND r.checkOut >= :checkOut) OR " +
           "(r.checkIn >= :checkIn AND r.checkOut <= :checkOut))")
    List<Reservation> findOverlappingReservations(
        @Param("roomType") Reservation.RoomType roomType,
        @Param("checkIn") Date checkIn,
        @Param("checkOut") Date checkOut
    );

    // For string-based room types (custom + standard)
    @Query("SELECT r FROM Reservation r WHERE CAST(r.roomType AS string) = :roomTypeName " +
           "AND r.status = 'confirmed' " +
           "AND ((r.checkIn <= :checkIn AND r.checkOut > :checkIn) OR " +
           "(r.checkIn < :checkOut AND r.checkOut >= :checkOut) OR " +
           "(r.checkIn >= :checkIn AND r.checkOut <= :checkOut))")
    List<Reservation> findOverlappingReservationsByTypeName(
        @Param("roomTypeName") String roomTypeName,
        @Param("checkIn") Date checkIn,
        @Param("checkOut") Date checkOut
    );

    // Find reservations for specific room IDs and dates
    @Query("SELECT r FROM Reservation r WHERE r.roomId IN :roomIds " +
           "AND r.status = 'confirmed' " +
           "AND ((r.checkIn <= :checkIn AND r.checkOut > :checkIn) OR " +
           "(r.checkIn < :checkOut AND r.checkOut >= :checkOut) OR " +
           "(r.checkIn >= :checkIn AND r.checkOut <= :checkOut))")
    List<Reservation> findOverlappingReservationsByRoomIds(
        @Param("roomIds") List<Integer> roomIds,
        @Param("checkIn") Date checkIn,
        @Param("checkOut") Date checkOut
    );
}

