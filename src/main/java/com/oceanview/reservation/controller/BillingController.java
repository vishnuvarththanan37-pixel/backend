package com.oceanview.reservation.controller;

import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.service.AuthService;
import com.oceanview.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/billing")
@CrossOrigin(origins = "*")
public class BillingController {
    @Autowired
    private ReservationService reservationService;

    @Autowired
    private AuthService authService;

    @GetMapping("/{reservationId}")
    public ResponseEntity<?> generateBill(
            @PathVariable Integer reservationId,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            User user = authService.getCurrentUser(sessionId);
            if (user == null) {
                throw new RuntimeException("Please login first");
            }

            Reservation reservation = reservationService.getReservationById(reservationId);
            
            // Customers can only view their own bills
            if (user.getRole() == User.Role.customer && 
                !reservation.getUserId().equals(user.getUserId())) {
                throw new RuntimeException("Access denied");
            }

            // Calculate cost if not already calculated
            if (reservation.getTotalCost() == null || reservation.getTotalCost().doubleValue() == 0) {
                reservation.setTotalCost(reservationService.calculateTotalCost(
                    reservation.getRoomType(),
                    reservation.getCheckIn(),
                    reservation.getCheckOut(),
                    reservation.getRoomId()
                ));
            }

            // Calculate breakdown
            long diffInMillis = reservation.getCheckOut().getTime() - reservation.getCheckIn().getTime();
            long nights = diffInMillis / (1000 * 60 * 60 * 24);
            
            Map<String, Object> bill = new HashMap<>();
            bill.put("reservationId", reservation.getReservationId());
            bill.put("guestName", reservation.getGuestName());
            bill.put("roomType", reservation.getRoomType());
            bill.put("checkIn", reservation.getCheckIn());
            bill.put("checkOut", reservation.getCheckOut());
            bill.put("nights", nights);
            bill.put("totalCost", reservation.getTotalCost());
            bill.put("status", reservation.getStatus());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bill", bill);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

