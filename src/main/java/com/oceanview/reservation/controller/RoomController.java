package com.oceanview.reservation.controller;

import com.oceanview.reservation.dao.ReservationDAO;
import com.oceanview.reservation.dao.ReservationRoomDAO;
import com.oceanview.reservation.dao.RoomDAO;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.pattern.RoomFactory;
import com.oceanview.reservation.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    @Autowired
    private RoomDAO roomDAO;

    @Autowired
    private AuthService authService;

    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private ReservationRoomDAO reservationRoomDAO;

    // ── Get Room by ID (Admin only, used for Edit) ────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoomById(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            Optional<Room> roomOpt = roomDAO.findById(id);
            if (roomOpt.isEmpty()) {
                return errorResponse("Room not found", HttpStatus.NOT_FOUND);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("room", roomOpt.get());
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Get All Rooms (public - for availability check) ─────────────────────
    @GetMapping("/all")
    public ResponseEntity<?> getAllRooms(
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            List<Room> rooms = roomDAO.findAll();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rooms", rooms);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Add Room (Admin only) ────────────────────────────────────────────────
    @PostMapping("/add")
    public ResponseEntity<?> addRoom(
            @RequestBody Room room,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);

            // Use Factory Pattern to set default rate if not provided
            if (room.getRatePerNight() == null || room.getRatePerNight().compareTo(BigDecimal.ZERO) == 0) {
                room.setRatePerNight(RoomFactory.getRateForRoomType(room.getRoomType()));
            }
            if (room.getDescription() == null || room.getDescription().isBlank()) {
                Room template = RoomFactory.createRoom(room.getRoomType());
                room.setDescription(template.getDescription());
            }
            if (room.getIsAvailable() == null) {
                room.setIsAvailable(true);
            }
            if (room.getMaxOccupancy() == null) {
                room.setMaxOccupancy(2);
            }

            Room saved = roomDAO.save(room);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Room added successfully");
            response.put("room", saved);
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Update Room (Admin only) ─────────────────────────────────────────────
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateRoom(
            @PathVariable Integer id,
            @RequestBody Room updatedRoom,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            Optional<Room> existing = roomDAO.findById(id);
            if (existing.isEmpty()) {
                return errorResponse("Room not found", HttpStatus.NOT_FOUND);
            }
            Room room = existing.get();
            if (updatedRoom.getRoomNumber() != null)    room.setRoomNumber(updatedRoom.getRoomNumber());
            if (updatedRoom.getRoomType() != null)      room.setRoomType(updatedRoom.getRoomType());
            if (updatedRoom.getRatePerNight() != null)  room.setRatePerNight(updatedRoom.getRatePerNight());
            if (updatedRoom.getDescription() != null)   room.setDescription(updatedRoom.getDescription());
            if (updatedRoom.getIsAvailable() != null)   room.setIsAvailable(updatedRoom.getIsAvailable());
            if (updatedRoom.getImageUrl() != null)      room.setImageUrl(updatedRoom.getImageUrl());
            if (updatedRoom.getMaxOccupancy() != null)  room.setMaxOccupancy(updatedRoom.getMaxOccupancy());

            Room saved = roomDAO.save(room);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Room updated successfully");
            response.put("room", saved);
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Toggle Availability (Admin only) ─────────────────────────────────────
    @PatchMapping("/toggle/{id}")
    public ResponseEntity<?> toggleAvailability(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            Optional<Room> existing = roomDAO.findById(id);
            if (existing.isEmpty()) {
                return errorResponse("Room not found", HttpStatus.NOT_FOUND);
            }
            Room room = existing.get();
            room.setIsAvailable(!Boolean.TRUE.equals(room.getIsAvailable()));
            roomDAO.save(room);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Room availability updated");
            response.put("room", room);
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Delete Room (Admin only) ─────────────────────────────────────────────
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteRoom(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            if (!roomDAO.existsById(id)) {
                return errorResponse("Room not found", HttpStatus.NOT_FOUND);
            }
            roomDAO.deleteById(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Room deleted successfully");
            return ResponseEntity.ok(response);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Available rooms by type (used by reservation availability check) ─────
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableByType(
            @RequestParam String roomType,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date checkIn,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date checkOut) {
        try {
            List<Room> rooms = roomDAO.findByRoomTypeAndIsAvailable(roomType, true);
            
            java.util.Set<Integer> reservedRoomIds = new java.util.HashSet<>();
            java.util.Date today = new java.util.Date();
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(today);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            java.util.Date todayStart = cal.getTime();
            
            // If dates provided, filter out rooms reserved for those dates
            if (checkIn != null && checkOut != null && checkOut.after(checkIn)) {
                // Get all reservations for this room type and dates
                List<com.oceanview.reservation.model.Reservation> overlapping = 
                    reservationDAO.findOverlappingReservationsByTypeName(roomType, checkIn, checkOut);
                
                // Get room IDs that are reserved from Reservation.roomId
                for (com.oceanview.reservation.model.Reservation res : overlapping) {
                    if (res.getRoomId() != null) {
                        reservedRoomIds.add(res.getRoomId());
                    }
                }
                
                // Also check ReservationRoom table for multiple rooms per reservation
                for (com.oceanview.reservation.model.Reservation res : overlapping) {
                    List<com.oceanview.reservation.model.ReservationRoom> reservationRooms = 
                        reservationRoomDAO.findByReservationId(res.getReservationId());
                    for (com.oceanview.reservation.model.ReservationRoom rr : reservationRooms) {
                        if (rr.getRoomType().equals(roomType)) {
                            reservedRoomIds.add(rr.getRoomId());
                        }
                    }
                }
            } else {
                // If no dates provided, filter out rooms that are currently reserved (active reservations)
                // Get all active reservations (where today is between checkIn and checkOut)
                List<com.oceanview.reservation.model.Reservation> allReservations = 
                    reservationDAO.findAll().stream()
                        .filter(r -> r.getStatus() == com.oceanview.reservation.model.Reservation.ReservationStatus.confirmed)
                        .filter(r -> {
                            java.util.Date resCheckIn = r.getCheckIn();
                            java.util.Date resCheckOut = r.getCheckOut();
                            return (resCheckIn.before(todayStart) || resCheckIn.equals(todayStart)) && 
                                   resCheckOut.after(todayStart);
                        })
                        .collect(java.util.stream.Collectors.toList());
                
                // Get room IDs from active reservations
                for (com.oceanview.reservation.model.Reservation res : allReservations) {
                    // Check if reservation is for this room type
                    boolean matchesType = false;
                    if (res.getRoomType() != null) {
                        // RoomType is an enum, compare by name
                        matchesType = res.getRoomType().name().equals(roomType);
                    }
                    
                    if (matchesType && res.getRoomId() != null) {
                        reservedRoomIds.add(res.getRoomId());
                    }
                    
                    // Always check ReservationRoom table (handles multiple rooms per reservation)
                    List<com.oceanview.reservation.model.ReservationRoom> reservationRooms = 
                        reservationRoomDAO.findByReservationId(res.getReservationId());
                    for (com.oceanview.reservation.model.ReservationRoom rr : reservationRooms) {
                        if (rr.getRoomType().equals(roomType)) {
                            reservedRoomIds.add(rr.getRoomId());
                        }
                    }
                }
            }
            
            // Filter out reserved rooms
            final java.util.Set<Integer> finalReservedIds = reservedRoomIds;
            rooms = rooms.stream()
                .filter(r -> !finalReservedIds.contains(r.getRoomId()))
                .collect(java.util.stream.Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rooms", rooms);
            response.put("count", rooms.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Helper ──────────────────────────────────────────────────────────────
    private void requireAdmin(String sessionId) {
        if (sessionId == null) throw new SecurityException("Authentication required");
        User user = authService.getCurrentUser(sessionId);
        if (user == null) throw new SecurityException("Session expired");
        if (user.getRole() != User.Role.admin) throw new SecurityException("Admin access required");
    }

    private ResponseEntity<Map<String, Object>> errorResponse(String message, HttpStatus status) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", false);
        resp.put("message", message);
        return ResponseEntity.status(status).body(resp);
    }
}

