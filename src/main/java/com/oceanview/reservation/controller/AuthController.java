package com.oceanview.reservation.controller;

import com.oceanview.reservation.model.User;
import com.oceanview.reservation.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody User user) {
        try {
            User registeredUser = authService.register(user);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Registration successful");
            response.put("user", registeredUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");
            
            String sessionId = authService.login(email, password);
            User user = authService.getCurrentUser(sessionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("sessionId", sessionId);
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            if (sessionId != null) {
                authService.logout(sessionId);
            }
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Logout successful");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUser(@RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            if (sessionId == null) throw new RuntimeException("No active session");
            User user = authService.getCurrentUser(sessionId);
            if (user == null) throw new RuntimeException("Session expired");
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // ── Admin: Get All Users ─────────────────────────────────────────────────
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            List<User> users = authService.getAllUsers();
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("users", users);
            resp.put("total", users.size());
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Admin: Get User by ID ────────────────────────────────────────────────
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserById(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            User user = authService.getUserById(id);
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("user", user);
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    // ── Admin: Update User (name, email, contact, address, role) ────────────
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            User updated = authService.updateUser(id, body);
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "User updated successfully");
            resp.put("user", updated);
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Admin: Lock / Unlock Account ─────────────────────────────────────────
    @PatchMapping("/users/{id}/lock")
    public ResponseEntity<?> lockUser(
            @PathVariable Integer id,
            @RequestBody Map<String, Boolean> body,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            boolean locked = Boolean.TRUE.equals(body.get("locked"));
            User user = authService.setAccountLocked(id, locked);
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Account " + (locked ? "locked" : "unlocked") + " successfully");
            resp.put("user", user);
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Admin: Reset Failed Login Attempts ───────────────────────────────────
    @PatchMapping("/users/{id}/reset-attempts")
    public ResponseEntity<?> resetAttempts(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            User user = authService.resetFailedAttempts(id);
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Failed login attempts reset");
            resp.put("user", user);
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Admin: Delete User ───────────────────────────────────────────────────
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Integer id,
            @RequestHeader(value = "Session-Id", required = false) String sessionId) {
        try {
            requireAdmin(sessionId);
            // Prevent deleting own account
            User me = authService.getCurrentUser(sessionId);
            if (me != null && me.getUserId().equals(id)) {
                return errorResponse("You cannot delete your own account", HttpStatus.BAD_REQUEST);
            }
            authService.deleteUser(id);
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "User #" + id + " deleted successfully");
            return ResponseEntity.ok(resp);
        } catch (SecurityException e) {
            return errorResponse(e.getMessage(), HttpStatus.FORBIDDEN);
        } catch (Exception e) {
            return errorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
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

