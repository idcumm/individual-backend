package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Implements methods like findAll(), save(expense), existsById(id), deleteById(id)...
public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {
    @Query("select e.type as type, sum(e.amount) as total from Expense e group by e.type")
    List<ExpenseTypeTotal> totalsByType();
}
