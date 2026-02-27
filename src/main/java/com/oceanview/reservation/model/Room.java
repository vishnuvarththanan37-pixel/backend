package com.oceanview.reservation.model;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer roomId;

    @Column(name = "room_number")
    private String roomNumber;

    // Changed from Reservation.RoomType enum to String to support custom room types
    @Column(name = "room_type")
    private String roomType;

    @Column(name = "rate_per_night", precision = 10, scale = 2)
    private BigDecimal ratePerNight;

    @Column(name = "max_occupancy")
    private Integer maxOccupancy;

    @Column(name = "is_available")
    private Boolean isAvailable = true;

    private String description;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    // Constructors
    public Room() {}

    public Room(String roomType, BigDecimal ratePerNight, Boolean isAvailable, String description) {
        this.roomType = roomType;
        this.ratePerNight = ratePerNight;
        this.isAvailable = isAvailable;
        this.description = description;
    }

    // Getters and Setters
    public Integer getRoomId() { return roomId; }
    public void setRoomId(Integer roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public BigDecimal getRatePerNight() { return ratePerNight; }
    public void setRatePerNight(BigDecimal ratePerNight) { this.ratePerNight = ratePerNight; }

    public Integer getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(Integer maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
