package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.RoomTypeConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomTypeConfigDAO extends JpaRepository<RoomTypeConfig, Integer> {
    Optional<RoomTypeConfig> findByTypeName(String typeName);
    boolean existsByTypeName(String typeName);
}

