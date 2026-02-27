package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * DAO Pattern Implementation
 * Data Access Object for User entity
 */
@Repository
public interface UserDAO extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);

    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = :attempts WHERE u.email = :email")
    void updateFailedLoginAttempts(@Param("email") String email, @Param("attempts") Integer attempts);

    @Modifying
    @Query("UPDATE User u SET u.accountLocked = :locked WHERE u.email = :email")
    void updateAccountLocked(@Param("email") String email, @Param("locked") Boolean locked);
}

