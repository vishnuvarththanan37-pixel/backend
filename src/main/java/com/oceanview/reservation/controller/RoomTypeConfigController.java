package com.oceanview.reservation.controller;

import com.oceanview.reservation.dao.RoomTypeConfigDAO;
import com.oceanview.reservation.model.RoomTypeConfig;
import com.oceanview.reservation.model.User;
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
@RequestMapping("/room-types")
@CrossOrigin(origins = "*")
public class RoomTypeConfigController {

    @Autowired
    private RoomTypeConfigDAO roomTypeConfigDAO;

    @Autowired
    private AuthService authService;

    // ── Seed defaults if none exist ───────────────────────────────────────────
    @PostMapping("/seed")
    public ResponseEntity<?> seed(
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            seedDefaults();
            Map<String, Object> r = new HashMap<>();
            r.put("success", true);
            r.put("message", "Default room types seeded");
            return ResponseEntity.ok(r);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Get All (public) ─────────────────────────────────────────────────────
    @GetMapping("/all")
    public ResponseEntity<?> getAll() {
        try {
            List<RoomTypeConfig> types = roomTypeConfigDAO.findAll();
            // Auto-seed if empty
            if (types.isEmpty()) {
                seedDefaults();
                types = roomTypeConfigDAO.findAll();
            }
            Map<String, Object> r = new HashMap<>();
            r.put("success", true);
            r.put("roomTypes", types);
            return ResponseEntity.ok(r);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Add ──────────────────────────────────────────────────────────────────
    @PostMapping("/add")
    public ResponseEntity<?> add(
            @RequestBody RoomTypeConfig config,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            if (config.getTypeName() == null || config.getTypeName().isBlank())
                return errorResponse("Type name is required", HttpStatus.BAD_REQUEST);
            if (roomTypeConfigDAO.existsByTypeName(config.getTypeName()))
                return errorResponse("Room type '" + config.getTypeName() + "' already exists", HttpStatus.CONFLICT);
            if (config.getRatePerNight() == null || config.getRatePerNight().compareTo(BigDecimal.ZERO) <= 0)
                return errorResponse("Rate per night must be positive", HttpStatus.BAD_REQUEST);
            if (config.getMaxOccupancy() == null || config.getMaxOccupancy() < 1)
                config.setMaxOccupancy(2);

            RoomTypeConfig saved = roomTypeConfigDAO.save(config);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true);
            r.put("message", "Room type added successfully");
            r.put("roomType", saved);
            return ResponseEntity.ok(r);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Update ───────────────────────────────────────────────────────────────
    @PutMapping("/update/{id}")
    public ResponseEntity<?> update(
            @PathVariable Integer id,
            @RequestBody RoomTypeConfig updated,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            Optional<RoomTypeConfig> opt = roomTypeConfigDAO.findById(id);
            if (opt.isEmpty()) return errorResponse("Room type not found", HttpStatus.NOT_FOUND);
            RoomTypeConfig existing = opt.get();
            if (updated.getTypeName() != null && !updated.getTypeName().isBlank())
                existing.setTypeName(updated.getTypeName());
            if (updated.getRatePerNight() != null)
                existing.setRatePerNight(updated.getRatePerNight());
            if (updated.getMaxOccupancy() != null)
                existing.setMaxOccupancy(updated.getMaxOccupancy());
            if (updated.getDescription() != null)
                existing.setDescription(updated.getDescription());
            RoomTypeConfig saved = roomTypeConfigDAO.save(existing);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true);
            r.put("message", "Room type updated successfully");
            r.put("roomType", saved);
            return ResponseEntity.ok(r);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Delete ───────────────────────────────────────────────────────────────
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            if (!roomTypeConfigDAO.existsById(id))
                return errorResponse("Room type not found", HttpStatus.NOT_FOUND);
            roomTypeConfigDAO.deleteById(id);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true);
            r.put("message", "Room type deleted successfully");
            return ResponseEntity.ok(r);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void seedDefaults() {
        if (!roomTypeConfigDAO.existsByTypeName("Single"))
            roomTypeConfigDAO.save(new RoomTypeConfig("Single", new BigDecimal("1000.00"), 1, "Comfortable single room with ocean view"));
        if (!roomTypeConfigDAO.existsByTypeName("Double"))
            roomTypeConfigDAO.save(new RoomTypeConfig("Double", new BigDecimal("5000.00"), 2, "Spacious double room with ocean view"));
        if (!roomTypeConfigDAO.existsByTypeName("Suite"))
            roomTypeConfigDAO.save(new RoomTypeConfig("Suite", new BigDecimal("10000.00"), 4, "Luxurious suite with premium ocean view"));
    }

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

