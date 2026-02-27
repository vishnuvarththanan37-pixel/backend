package com.oceanview.reservation.service;

import com.oceanview.reservation.dao.ReservationDAO;
import com.oceanview.reservation.dao.ReservationRoomDAO;
import com.oceanview.reservation.dao.RoomDAO;
import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.ReservationRoom;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.pattern.RoomFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ReservationService {
    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private RoomDAO roomDAO;

    @Autowired
    private ReservationRoomDAO reservationRoomDAO;

    @Transactional
    public Reservation createReservation(Reservation reservation) {
        // Validate dates
        if (reservation.getCheckOut().before(reservation.getCheckIn()) ||
            reservation.getCheckOut().equals(reservation.getCheckIn())) {
            throw new RuntimeException("Check-out date must be after check-in date");
        }

        // Check room availability
        if (!isRoomAvailable(reservation.getRoomType(), reservation.getCheckIn(), reservation.getCheckOut())) {
            throw new RuntimeException("Room not available for the selected dates");
        }

        // Calculate total cost based on actual room rate
        BigDecimal totalCost = calculateTotalCost(
            reservation.getRoomType(),
            reservation.getCheckIn(),
            reservation.getCheckOut(),
            reservation.getRoomId()
        );
        reservation.setTotalCost(totalCost);

        // Normalise advance payment
        if (reservation.getAdvancePayment() == null) {
            reservation.setAdvancePayment(BigDecimal.ZERO);
        } else if (reservation.getAdvancePayment().compareTo(totalCost) > 0) {
            reservation.setAdvancePayment(totalCost);
        }

        // All new reservations start as PENDING; they become CONFIRMED only via explicit admin approval.
        reservation.setStatus(Reservation.ReservationStatus.pending);

        return reservationDAO.save(reservation);
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.findAll();
    }

    public List<Reservation> getUserReservations(Integer userId) {
        return reservationDAO.findByUserId(userId);
    }

    public Reservation getReservationById(Integer reservationId) {
        return reservationDAO.findById(reservationId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));
    }

    public List<Reservation> searchReservationsByGuestName(String guestName) {
        return reservationDAO.findByGuestNameContainingIgnoreCase(guestName);
    }

    @Transactional
    public Reservation updateReservation(Integer reservationId, Reservation updatedReservation) {
        Reservation existing = getReservationById(reservationId);
        
        // Validate dates if changed
        if (updatedReservation.getCheckIn() != null && updatedReservation.getCheckOut() != null) {
            if (updatedReservation.getCheckOut().before(updatedReservation.getCheckIn()) ||
                updatedReservation.getCheckOut().equals(updatedReservation.getCheckIn())) {
                throw new RuntimeException("Check-out date must be after check-in date");
            }

            // Check availability (excluding current reservation)
            Reservation.RoomType roomType = updatedReservation.getRoomType() != null ? 
                updatedReservation.getRoomType() : existing.getRoomType();
            
            if (!isRoomAvailableForUpdate(roomType, updatedReservation.getCheckIn(), 
                updatedReservation.getCheckOut(), reservationId)) {
                throw new RuntimeException("Room not available for the selected dates");
            }

            // Recalculate cost
            BigDecimal totalCost = calculateTotalCost(
                roomType,
                updatedReservation.getCheckIn(),
                updatedReservation.getCheckOut(),
                updatedReservation.getRoomId() != null ? updatedReservation.getRoomId() : existing.getRoomId()
            );
            existing.setTotalCost(totalCost);
        }

        // Update fields
        if (updatedReservation.getGuestName() != null) {
            existing.setGuestName(updatedReservation.getGuestName());
        }
        if (updatedReservation.getContactNumber() != null) {
            existing.setContactNumber(updatedReservation.getContactNumber());
        }
        if (updatedReservation.getAddress() != null) {
            existing.setAddress(updatedReservation.getAddress());
        }
        if (updatedReservation.getRoomType() != null) {
            existing.setRoomType(updatedReservation.getRoomType());
        }
        if (updatedReservation.getCheckIn() != null) {
            existing.setCheckIn(updatedReservation.getCheckIn());
        }
        if (updatedReservation.getCheckOut() != null) {
            existing.setCheckOut(updatedReservation.getCheckOut());
        }
        if (updatedReservation.getRoomId() != null) {
            existing.setRoomId(updatedReservation.getRoomId());
        }
        if (updatedReservation.getAdvancePayment() != null) {
            BigDecimal ap = updatedReservation.getAdvancePayment();
            if (ap.compareTo(existing.getTotalCost()) > 0) {
                ap = existing.getTotalCost();
            }
            existing.setAdvancePayment(ap);
        }

        return reservationDAO.save(existing);
    }

    @Transactional
    public Reservation saveReservation(Reservation reservation) {
        return reservationDAO.save(reservation);
    }

    @Transactional
    public void cancelReservation(Integer reservationId) {
        Reservation reservation = getReservationById(reservationId);
        reservation.setStatus(Reservation.ReservationStatus.cancelled);
        reservationDAO.save(reservation);
    }

    // --- String-based (works for both standard and custom room types) ---
    public boolean isRoomAvailableByName(String roomTypeName, Date checkIn, Date checkOut) {
        List<Reservation> overlapping = reservationDAO.findOverlappingReservationsByTypeName(roomTypeName, checkIn, checkOut);
        Long availableCount = roomDAO.countAvailableRoomsByType(roomTypeName);
        return overlapping.size() < availableCount;
    }

    // --- Enum-based (kept for backward compat with createReservation / update) ---
    public boolean isRoomAvailable(Reservation.RoomType roomType, Date checkIn, Date checkOut) {
        return isRoomAvailableByName(roomType.name(), checkIn, checkOut);
    }

    private boolean isRoomAvailableForUpdate(Reservation.RoomType roomType, Date checkIn, Date checkOut, Integer excludeReservationId) {
        List<Reservation> overlapping = reservationDAO.findOverlappingReservationsByTypeName(roomType.name(), checkIn, checkOut);
        overlapping.removeIf(r -> r.getReservationId().equals(excludeReservationId));
        Long availableCount = roomDAO.countAvailableRoomsByType(roomType.name());
        return overlapping.size() < availableCount;
    }

    public BigDecimal calculateTotalCost(Reservation.RoomType roomType, Date checkIn, Date checkOut, Integer roomId) {
        BigDecimal ratePerNight = getRateForRoom(roomType, roomId);

        long diffInMillis = checkOut.getTime() - checkIn.getTime();
        long nights = diffInMillis / (1000 * 60 * 60 * 24);

        BigDecimal baseCost = ratePerNight.multiply(new BigDecimal(nights));
        BigDecimal tax = baseCost.multiply(new BigDecimal("0.10"));
        BigDecimal totalCost = baseCost.add(tax);

        return totalCost.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getRateForRoom(Reservation.RoomType roomType, Integer roomId) {
        return getRateForRoomByName(roomType.name(), roomId);
    }

    public BigDecimal getRateForRoomByName(String roomTypeName, Integer roomId) {
        if (roomId != null) {
            Room room = roomDAO.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found for id " + roomId));
            if (room.getRatePerNight() != null) {
                return room.getRatePerNight();
            }
        }
        // Fallback: first available room of that type
        return roomDAO.findFirstByRoomTypeAndIsAvailable(roomTypeName, true)
                .map(Room::getRatePerNight)
                .orElse(RoomFactory.getRateForRoomType(roomTypeName));
    }

    // --- Multiple Rooms Support ---
    @Transactional
    public void saveReservationRooms(Integer reservationId, List<Integer> roomIds) {
        // Delete existing rooms for this reservation
        reservationRoomDAO.deleteByReservationId(reservationId);

        if (roomIds == null || roomIds.isEmpty()) {
            return;
        }

        // Save new rooms
        for (Integer roomId : roomIds) {
            Room room = roomDAO.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));
            
            ReservationRoom rr = new ReservationRoom();
            rr.setReservationId(reservationId);
            rr.setRoomId(roomId);
            rr.setRoomType(room.getRoomType());
            rr.setRatePerNight(room.getRatePerNight());
            reservationRoomDAO.save(rr);
        }
    }

    public List<ReservationRoom> getReservationRooms(Integer reservationId) {
        return reservationRoomDAO.findByReservationId(reservationId);
    }

    public BigDecimal calculateRoomsTotalCost(Integer reservationId) {
        Reservation reservation = getReservationById(reservationId);
        List<ReservationRoom> rooms = reservationRoomDAO.findByReservationId(reservationId);

        if (rooms.isEmpty()) {
            // Fallback to single room calculation (backward compatibility)
            return calculateTotalCost(
                reservation.getRoomType(),
                reservation.getCheckIn(),
                reservation.getCheckOut(),
                reservation.getRoomId()
            );
        }

        long diffInMillis = reservation.getCheckOut().getTime() - reservation.getCheckIn().getTime();
        long nights = diffInMillis / (1000 * 60 * 60 * 24);

        BigDecimal totalBaseCost = BigDecimal.ZERO;
        for (ReservationRoom rr : rooms) {
            BigDecimal roomCost = rr.getRatePerNight().multiply(new BigDecimal(nights));
            totalBaseCost = totalBaseCost.add(roomCost);
        }

        BigDecimal tax = totalBaseCost.multiply(new BigDecimal("0.10"));
        return totalBaseCost.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
}

