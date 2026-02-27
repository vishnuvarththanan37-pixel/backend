package com.oceanview.reservation.controller;

import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.ReservationRoom;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.pattern.RoomFactory;
import com.oceanview.reservation.service.AuthService;
import com.oceanview.reservation.service.ExpenseService;
import com.oceanview.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reservations")
@CrossOrigin(origins = "*")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private AuthService authService;

    @Autowired
    private ExpenseService expenseService;

    // ── Availability Check ──────────────────────────────────────────────────
    @GetMapping("/availability")
    public ResponseEntity<?> checkAvailability(
            @RequestParam String roomType,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkIn,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkOut,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            if (roomType == null || roomType.isBlank()) {
                Map<String, Object> resp = new HashMap<>();
                resp.put("available", false);
                resp.put("message", "Room type is required");
                return ResponseEntity.badRequest().body(resp);
            }

            // Check dates
            if (!checkOut.after(checkIn)) {
                Map<String, Object> resp = new HashMap<>();
                resp.put("available", false);
                resp.put("message", "Check-out date must be after check-in date.");
                return ResponseEntity.badRequest().body(resp);
            }

            // Use string-based check — works for both standard (Single/Double/Suite) and custom types
            boolean available = reservationService.isRoomAvailableByName(roomType, checkIn, checkOut);

            // Calculate nights & cost using real room rate
            long nights = (checkOut.getTime() - checkIn.getTime()) / (1000 * 60 * 60 * 24);
            BigDecimal rate = reservationService.getRateForRoomByName(roomType, null);
            BigDecimal subtotal = rate.multiply(BigDecimal.valueOf(nights));
            BigDecimal total = subtotal.multiply(new BigDecimal("1.10"))
                                       .setScale(2, java.math.RoundingMode.HALF_UP);

            Map<String, Object> resp = new HashMap<>();
            resp.put("available", available);
            resp.put("ratePerNight", rate);
            resp.put("nights", nights);
            resp.put("estimatedTotal", total);
            if (!available) {
                resp.put("message", "No rooms of type '" + roomType + "' are available for the selected dates.");
            }
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("available", false);
            resp.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(resp);
        }
    }

    // ── Add Reservation ─────────────────────────────────────────────────────
    @PostMapping("/add")
    public ResponseEntity<?> addReservation(
            @RequestBody Map<String, Object> requestBody,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            // Extract reservation data
            Reservation reservation = new Reservation();
            reservation.setGuestName((String) requestBody.get("guestName"));
            reservation.setContactNumber((String) requestBody.get("contactNumber"));
            reservation.setAddress((String) requestBody.get("address"));
            
            // Handle roomType - try enum first, fallback to string conversion
            String roomTypeStr = (String) requestBody.get("roomType");
            try {
                reservation.setRoomType(Reservation.RoomType.valueOf(roomTypeStr));
            } catch (IllegalArgumentException e) {
                // If not a standard enum, use the first enum value as fallback
                // (This maintains backward compatibility while supporting custom types via ReservationRoom)
                reservation.setRoomType(Reservation.RoomType.Single);
            }
            
            // Parse dates
            if (requestBody.get("checkIn") instanceof String) {
                reservation.setCheckIn(new java.text.SimpleDateFormat("yyyy-MM-dd").parse((String) requestBody.get("checkIn")));
            }
            if (requestBody.get("checkOut") instanceof String) {
                reservation.setCheckOut(new java.text.SimpleDateFormat("yyyy-MM-dd").parse((String) requestBody.get("checkOut")));
            }
            
            if (requestBody.get("roomId") != null) {
                reservation.setRoomId(((Number) requestBody.get("roomId")).intValue());
            }
            // Save original advance payment before createReservation might cap it
            // NOTE: For customer self-bookings we do NOT treat this as already-paid.
            BigDecimal originalAdvance = null;

            if (user.getRole() == User.Role.customer) {
                // Customer reservation: status starts as pending, no advance recorded yet.
                reservation.setStatus(Reservation.ReservationStatus.pending);
                // Ignore any advancePayment coming from the client (it's only informational on customer side)
                reservation.setAdvancePayment(BigDecimal.ZERO);
                reservation.setUserId(user.getUserId());
                reservation.setGuestName(user.getName());
                reservation.setContactNumber(user.getContactNumber());
                reservation.setAddress(user.getAddress());
            } else {
                // Admin-created reservation: allow setting advance payment immediately
                if (requestBody.get("advancePayment") != null) {
                    originalAdvance = new BigDecimal(requestBody.get("advancePayment").toString());
                    reservation.setAdvancePayment(originalAdvance);
                }

                if (reservation.getUserId() == null) {
                    reservation.setUserId(user.getUserId());
                }
            }

            Reservation created = reservationService.createReservation(reservation);

            // Handle multiple rooms if provided
            if (requestBody.get("roomIds") != null && requestBody.get("roomIds") instanceof List) {
                List<Integer> roomIds = new ArrayList<>();
                for (Object id : (List<?>) requestBody.get("roomIds")) {
                    if (id instanceof Number) {
                        roomIds.add(((Number) id).intValue());
                    }
                }
                if (!roomIds.isEmpty()) {
                    reservationService.saveReservationRooms(created.getReservationId(), roomIds);
                    // Recalculate total cost with ALL rooms
                    BigDecimal newTotal = reservationService.calculateRoomsTotalCost(created.getReservationId());
                    created.setTotalCost(newTotal);

                    // For admin-created reservations, restore/correct advance payment based on full total.
                    if (originalAdvance != null && authService.getCurrentUser(sessionId).getRole() == User.Role.admin) {
                        BigDecimal correctedAdvance = originalAdvance.compareTo(newTotal) > 0 ? newTotal : originalAdvance;
                        created.setAdvancePayment(correctedAdvance);
                    }

                    created = reservationService.saveReservation(created);
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation created successfully! Confirmation #" + created.getReservationId());
            response.put("reservation", created);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Get All ──────────────────────────────────────────────────────────────
    @GetMapping("/all")
    public ResponseEntity<?> getAllReservations(
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            List<Reservation> reservations = (user.getRole() == User.Role.admin)
                ? reservationService.getAllReservations()
                : reservationService.getUserReservations(user.getUserId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("reservations", reservations);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // ── Get By ID ────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getReservation(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            Reservation reservation = reservationService.getReservationById(id);
            if (user.getRole() == User.Role.customer &&
                !reservation.getUserId().equals(user.getUserId())) {
                throw new RuntimeException("Access denied");
            }

            // Get associated rooms
            List<ReservationRoom> rooms = reservationService.getReservationRooms(id);
            
            // Get expenses
            List<com.oceanview.reservation.model.Expense> expenses = expenseService.getExpensesByReservationId(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("reservation", reservation);
            response.put("rooms", rooms);
            response.put("expenses", expenses);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Upload offline payment proof (customer) ─────────────────────────────
    @PostMapping("/{id}/payment-proof")
    public ResponseEntity<?> uploadPaymentProof(
            @PathVariable Integer id,
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            Reservation reservation = reservationService.getReservationById(id);

            // Simple ownership / admin check
            if (user.getRole() != User.Role.admin &&
                (reservation.getUserId() == null || !reservation.getUserId().equals(user.getUserId()))) {
                throw new RuntimeException("You are not allowed to upload proof for this reservation");
            }

            if (file.isEmpty()) throw new RuntimeException("File is empty");

            // Store file under uploads/payment-proofs
            String uploadDir = "uploads/payment-proofs";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "proof";
            String cleanName = originalName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
            String filename = "reservation-" + id + "-" + System.currentTimeMillis() + "-" + cleanName;
            Path target = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // Save relative URL to reservation
            reservation.setPaymentProofUrl("/uploads/payment-proofs/" + filename);
            reservationService.saveReservation(reservation);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Payment proof uploaded successfully");
            resp.put("url", reservation.getPaymentProofUrl());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", false);
            resp.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(resp);
        }
    }

    // ── Confirm reservation (admin) ─────────────────────────────────────────
    @PutMapping("/confirm/{id}")
    public ResponseEntity<?> confirmReservation(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null || user.getRole() != User.Role.admin) {
                throw new RuntimeException("Only admin can confirm reservations");
            }

            Reservation reservation = reservationService.getReservationById(id);
            reservation.setStatus(Reservation.ReservationStatus.confirmed);
            reservationService.saveReservation(reservation);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Reservation confirmed");
            resp.put("reservation", reservation);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", false);
            resp.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(resp);
        }
    }

    // ── Search ───────────────────────────────────────────────────────────────
    @GetMapping("/search")
    public ResponseEntity<?> searchReservations(
            @RequestParam(required = false) String guestName,
            @RequestParam(required = false) Integer reservationId,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            List<Reservation> reservations;
            if (reservationId != null) {
                Reservation r = reservationService.getReservationById(reservationId);
                if (user.getRole() == User.Role.customer &&
                    !r.getUserId().equals(user.getUserId())) {
                    throw new RuntimeException("Access denied");
                }
                reservations = List.of(r);
            } else if (guestName != null && user.getRole() == User.Role.admin) {
                reservations = reservationService.searchReservationsByGuestName(guestName);
            } else if (user.getRole() == User.Role.customer) {
                reservations = reservationService.getUserReservations(user.getUserId());
            } else {
                reservations = reservationService.getAllReservations();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("reservations", reservations);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Update ───────────────────────────────────────────────────────────────
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateReservation(
            @PathVariable Integer id,
            @RequestBody Reservation reservation,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            Reservation existing = reservationService.getReservationById(id);
            if (user.getRole() == User.Role.customer &&
                !existing.getUserId().equals(user.getUserId())) {
                throw new RuntimeException("Access denied");
            }

            Reservation updated = reservationService.updateReservation(id, reservation);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation updated successfully");
            response.put("reservation", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Record Balance Payment ─────────────────────────────────────────────
    @PatchMapping("/{id}/pay-balance")
    public ResponseEntity<?> payBalance(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");
            if (user.getRole() != User.Role.admin) throw new RuntimeException("Admin access required");

            Reservation existing = reservationService.getReservationById(id);
            if (existing.getStatus() == Reservation.ReservationStatus.cancelled)
                throw new RuntimeException("Cannot update payment for a cancelled reservation");

            java.math.BigDecimal amount = new java.math.BigDecimal(body.get("amount").toString());
            if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0)
                throw new RuntimeException("Payment amount must be greater than zero");

            // Cap at total cost
            java.math.BigDecimal currentAdvance = existing.getAdvancePayment() != null
                ? existing.getAdvancePayment() : java.math.BigDecimal.ZERO;
            java.math.BigDecimal newAdvance = currentAdvance.add(amount);
            if (newAdvance.compareTo(existing.getTotalCost()) > 0) {
                newAdvance = existing.getTotalCost(); // cap at full payment
            }
            existing.setAdvancePayment(newAdvance);
            reservationService.saveReservation(existing);

            java.math.BigDecimal balance = existing.getTotalCost().subtract(newAdvance);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Balance payment of LKR " + amount + " recorded successfully");
            resp.put("advancePayment", newAdvance);
            resp.put("totalCost", existing.getTotalCost());
            resp.put("balance", balance);
            resp.put("fullyPaid", balance.compareTo(java.math.BigDecimal.ZERO) <= 0);
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", false);
            resp.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(resp);
        }
    }

    // ── Cancel via PUT (used by both admin and customer frontends) ───────────
    @PutMapping("/cancel/{id}")
    public ResponseEntity<?> cancelReservationPut(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        return doCancelReservation(id, sessionId);
    }

    // ── Cancel via DELETE (legacy alias) ─────────────────────────────────────
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteReservation(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        return doCancelReservation(id, sessionId);
    }

    private ResponseEntity<?> doCancelReservation(Integer id, String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Please login first");

            Reservation existing = reservationService.getReservationById(id);

            // Guard: already cancelled
            if (existing.getStatus() == Reservation.ReservationStatus.cancelled) {
                Map<String, Object> resp = new HashMap<>();
                resp.put("success", false);
                resp.put("message", "Reservation is already cancelled");
                return ResponseEntity.badRequest().body(resp);
            }

            // Customers can only cancel their own reservations
            if (user.getRole() == User.Role.customer &&
                !existing.getUserId().equals(user.getUserId())) {
                throw new RuntimeException("Access denied");
            }

            reservationService.cancelReservation(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation #" + id + " cancelled successfully");
            response.put("reservationId", id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
