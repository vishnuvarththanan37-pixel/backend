package com.oceanview.reservation.pattern;

import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Room;
import java.math.BigDecimal;

/**
 * Factory Pattern Implementation
 * Creates Room objects dynamically based on room type
 */
public class RoomFactory {
    // Base prices in LKR for each default room type
    private static final BigDecimal SINGLE_RATE  = new BigDecimal("1000.00");
    private static final BigDecimal DOUBLE_RATE  = new BigDecimal("5000.00");
    private static final BigDecimal SUITE_RATE   = new BigDecimal("10000.00");

    /** Create a default Room from a String type name (Single / Double / Suite). */
    public static Room createRoom(String roomType) {
        Room room = new Room();
        room.setRoomType(roomType);
        room.setIsAvailable(true);
        switch (roomType) {
            case "Single":
                room.setRatePerNight(SINGLE_RATE);
                room.setMaxOccupancy(1);
                room.setDescription("Comfortable single room with ocean view");
                break;
            case "Double":
                room.setRatePerNight(DOUBLE_RATE);
                room.setMaxOccupancy(2);
                room.setDescription("Spacious double room with ocean view");
                break;
            case "Suite":
                room.setRatePerNight(SUITE_RATE);
                room.setMaxOccupancy(4);
                room.setDescription("Luxurious suite with premium ocean view");
                break;
            default:
                // Custom type: just set a default rate
                room.setRatePerNight(new BigDecimal("1000.00"));
                room.setMaxOccupancy(2);
                room.setDescription(roomType + " room");
                break;
        }
        return room;
    }

    /** Legacy overload kept for backward compatibility (Reservation.RoomType enum). */
    public static Room createRoom(Reservation.RoomType roomType) {
        return createRoom(roomType.name());
    }

    public static BigDecimal getRateForRoomType(String roomType) {
        switch (roomType) {
            case "Single": return SINGLE_RATE;
            case "Double": return DOUBLE_RATE;
            case "Suite":  return SUITE_RATE;
            default:       return SINGLE_RATE; // fallback for custom types
        }
    }

    /** Legacy overload kept for backward compatibility (Reservation.RoomType enum). */
    public static BigDecimal getRateForRoomType(Reservation.RoomType roomType) {
        return getRateForRoomType(roomType.name());
    }
}
