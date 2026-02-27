package com.oceanview.reservation.service;

import com.oceanview.reservation.dao.UserDAO;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.pattern.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    @Autowired
    private UserDAO userDAO;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private SessionManager sessionManager = SessionManager.getInstance();

    @Transactional
    public User register(User user) {
        if (userDAO.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userDAO.save(user);
    }

    public String login(String email, String password) {
        Optional<User> userOpt = userDAO.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            sessionManager.incrementFailedAttempts(email);
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOpt.get();

        if (user.getAccountLocked() || sessionManager.isAccountLocked(email)) {
            throw new RuntimeException("Account is locked due to multiple failed login attempts");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            sessionManager.incrementFailedAttempts(email);
            int attempts = sessionManager.getFailedAttempts(email);
            if (attempts >= 3) {
                user.setAccountLocked(true);
                userDAO.save(user);
                throw new RuntimeException("Account locked due to 3 failed login attempts");
            }
            throw new RuntimeException("Invalid email or password. Attempts remaining: " + (3 - attempts));
        }

        sessionManager.resetFailedAttempts(email);
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        userDAO.save(user);

        String sessionId = UUID.randomUUID().toString();
        sessionManager.createSession(sessionId, user);

        return sessionId;
    }

    public void logout(String sessionId) {
        sessionManager.removeSession(sessionId);
    }

    public User getCurrentUser(String sessionId) {
        return sessionManager.getSession(sessionId);
    }

    public boolean isAdmin(String sessionId) {
        User user = sessionManager.getSession(sessionId);
        return user != null && user.getRole() == User.Role.admin;
    }

    // ── Admin user management ─────────────────────────────────────────────────

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public User getUserById(Integer id) {
        return userDAO.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    @Transactional
    public User updateUser(Integer id, Map<String, String> fields) {
        User user = getUserById(id);
        if (fields.containsKey("name") && fields.get("name") != null)
            user.setName(fields.get("name"));
        if (fields.containsKey("email") && fields.get("email") != null) {
            String newEmail = fields.get("email");
            // Only check uniqueness if email actually changed
            if (!newEmail.equals(user.getEmail()) && userDAO.existsByEmail(newEmail))
                throw new RuntimeException("Email already in use");
            user.setEmail(newEmail);
        }
        if (fields.containsKey("contactNumber") && fields.get("contactNumber") != null)
            user.setContactNumber(fields.get("contactNumber"));
        if (fields.containsKey("address") && fields.get("address") != null)
            user.setAddress(fields.get("address"));
        if (fields.containsKey("role") && fields.get("role") != null) {
            try {
                user.setRole(User.Role.valueOf(fields.get("role")));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid role: " + fields.get("role"));
            }
        }
        return userDAO.save(user);
    }

    @Transactional
    public User setAccountLocked(Integer id, boolean locked) {
        User user = getUserById(id);
        user.setAccountLocked(locked);
        if (!locked) {
            user.setFailedLoginAttempts(0);
            sessionManager.resetFailedAttempts(user.getEmail());
        }
        return userDAO.save(user);
    }

    @Transactional
    public User resetFailedAttempts(Integer id) {
        User user = getUserById(id);
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        sessionManager.resetFailedAttempts(user.getEmail());
        return userDAO.save(user);
    }

    @Transactional
    public void deleteUser(Integer id) {
        if (!userDAO.existsById(id)) throw new RuntimeException("User not found: " + id);
        userDAO.deleteById(id);
    }
}
