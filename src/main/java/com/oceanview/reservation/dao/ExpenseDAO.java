package com.oceanview.reservation.dao;

import com.oceanview.reservation.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseDAO extends JpaRepository<Expense, Integer> {
    List<Expense> findByReservationId(Integer reservationId);
    
    void deleteByReservationId(Integer reservationId);
}

