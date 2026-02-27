package com.oceanview.reservation.service;

import com.oceanview.reservation.dao.ExpenseDAO;
import com.oceanview.reservation.dao.ReservationDAO;
import com.oceanview.reservation.model.Expense;
import com.oceanview.reservation.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ExpenseService {
    @Autowired
    private ExpenseDAO expenseDAO;

    @Autowired
    private ReservationDAO reservationDAO;

    @Autowired
    private ReservationService reservationService;

    @Transactional
    public Expense addExpense(Integer reservationId, Expense expense) {
        Reservation reservation = reservationDAO.findById(reservationId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));

        if (reservation.getStatus() == Reservation.ReservationStatus.cancelled) {
            throw new RuntimeException("Cannot add expenses to a cancelled reservation");
        }

        expense.setReservationId(reservationId);
        Expense saved = expenseDAO.save(expense);

        // Recalculate total cost including expenses
        recalculateReservationTotal(reservationId);

        return saved;
    }

    public List<Expense> getExpensesByReservationId(Integer reservationId) {
        return expenseDAO.findByReservationId(reservationId);
    }

    @Transactional
    public void deleteExpense(Integer expenseId) {
        Expense expense = expenseDAO.findById(expenseId)
            .orElseThrow(() -> new RuntimeException("Expense not found"));
        
        Integer reservationId = expense.getReservationId();
        expenseDAO.deleteById(expenseId);

        // Recalculate total cost
        recalculateReservationTotal(reservationId);
    }

    @Transactional
    private void recalculateReservationTotal(Integer reservationId) {
        Reservation reservation = reservationDAO.findById(reservationId)
            .orElseThrow(() -> new RuntimeException("Reservation not found"));

        // Calculate room costs from ReservationRoom table
        BigDecimal roomCost = reservationService.calculateRoomsTotalCost(reservationId);
        
        // Calculate expenses total
        List<Expense> expenses = expenseDAO.findByReservationId(reservationId);
        BigDecimal expensesTotal = expenses.stream()
            .map(Expense::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total = room costs + expenses
        BigDecimal newTotal = roomCost.add(expensesTotal);
        reservation.setTotalCost(newTotal);

        // Ensure advance payment doesn't exceed new total
        if (reservation.getAdvancePayment().compareTo(newTotal) > 0) {
            reservation.setAdvancePayment(newTotal);
        }

        reservationDAO.save(reservation);
    }
}

