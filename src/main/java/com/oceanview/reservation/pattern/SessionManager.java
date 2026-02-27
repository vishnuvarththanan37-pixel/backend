package com.oceanview.reservation.pattern;

import com.oceanview.reservation.model.User;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton Pattern Implementation
 * Manages user sessions and authentication state
 */
public class SessionManager {
    private static SessionManager instance;
    private Map<String, User> activeSessions;
    private Map<String, Integer> failedLoginAttempts;

    private SessionManager() {
        activeSessions = new ConcurrentHashMap<>();
        failedLoginAttempts = new ConcurrentHashMap<>();
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void createSession(String sessionId, User user) {
        activeSessions.put(sessionId, user);
        // Reset failed attempts on successful login
        failedLoginAttempts.remove(user.getEmail());
    }

    public User getSession(String sessionId) {
        return activeSessions.get(sessionId);
    }

    public void removeSession(String sessionId) {
        activeSessions.remove(sessionId);
    }

    public void incrementFailedAttempts(String email) {
        failedLoginAttempts.put(email, failedLoginAttempts.getOrDefault(email, 0) + 1);
    }

    public int getFailedAttempts(String email) {
        return failedLoginAttempts.getOrDefault(email, 0);
    }

    public void resetFailedAttempts(String email) {
        failedLoginAttempts.remove(email);
    }

    public boolean isAccountLocked(String email) {
        return getFailedAttempts(email) >= 3;
    }

    public void clearAllSessions() {
        activeSessions.clear();
        failedLoginAttempts.clear();
    }
}

