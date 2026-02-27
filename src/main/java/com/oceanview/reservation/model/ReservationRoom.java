package com.oceanview.reservation.model;

import javax.persistence.*;

@Entity
@Table(name = "reservation_rooms")
public class ReservationRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "reservation_id", nullable = false)
    private Integer reservationId;

    @Column(name = "room_id", nullable = false)
    private Integer roomId;

    @Column(name = "room_type", nullable = false)
    private String roomType;

    @Column(name = "rate_per_night", precision = 10, scale = 2)
    private java.math.BigDecimal ratePerNight;

    // Constructors
    public ReservationRoom() {}

    public ReservationRoom(Integer reservationId, Integer roomId, String roomType, java.math.BigDecimal ratePerNight) {
        this.reservationId = reservationId;
        this.roomId = roomId;
        this.roomType = roomType;
        this.ratePerNight = ratePerNight;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getReservationId() {
        return reservationId;
    }

    public void setReservationId(Integer reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public java.math.BigDecimal getRatePerNight() {
        return ratePerNight;
    }

    public void setRatePerNight(java.math.BigDecimal ratePerNight) {
        this.ratePerNight = ratePerNight;
    }
}

