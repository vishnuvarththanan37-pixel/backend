package com.oceanview.reservation.controller;

import com.oceanview.reservation.model.Expense;
import com.oceanview.reservation.service.AuthService;
import com.oceanview.reservation.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private AuthService authService;

    // ── Add Expense to Reservation ──────────────────────────────────────────────
    @PostMapping("/reservation/{reservationId}")
    public ResponseEntity<?> addExpense(
            @PathVariable Integer reservationId,
            @Valid @RequestBody Expense expense,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            // Check authentication (admin only for now)
            com.oceanview.reservation.model.User user = authService.getCurrentUser(sessionId);
            if (user == null || user.getRole() != com.oceanview.reservation.model.User.Role.admin) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unauthorized. Admin access required.");
                return ResponseEntity.status(403).body(response);
            }

            Expense saved = expenseService.addExpense(reservationId, expense);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Expense added successfully");
            response.put("expense", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Get Expenses for Reservation ────────────────────────────────────────────
    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<?> getExpenses(
            @PathVariable Integer reservationId,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            com.oceanview.reservation.model.User user = authService.getCurrentUser(sessionId);
            if (user == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Please login first");
                return ResponseEntity.status(403).body(response);
            }

            List<Expense> expenses = expenseService.getExpensesByReservationId(reservationId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("expenses", expenses);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ── Delete Expense ──────────────────────────────────────────────────────────
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Integer expenseId,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            com.oceanview.reservation.model.User user = authService.getCurrentUser(sessionId);
            if (user == null || user.getRole() != com.oceanview.reservation.model.User.Role.admin) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Unauthorized. Admin access required.");
                return ResponseEntity.status(403).body(response);
            }

            expenseService.deleteExpense(expenseId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Expense deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

