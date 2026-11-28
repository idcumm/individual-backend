package com.studentfinance.api.bll.service;

import com.studentfinance.api.api.dto.ExpenseBalanceResponse;
import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import com.studentfinance.api.dal.repository.ExpenseRepository;
import com.studentfinance.api.dal.repository.ExpenseTypeTotal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service // Spring creates one instance (bean)
@RequiredArgsConstructor
public class ExpenseService {
    // Attributes
    private final ExpenseRepository repository;

    // Method getAllExpenses()
    public List<Expense> getAllExpenses() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "date")); // newest first
    }

    // Method addExpense()
    public Expense addExpense(Expense expense) {
        return repository.save(expense);
    }

    // Method deleteExpense()
    public boolean deleteExpense(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    // Method editExpense()
    public Expense editExpense(Long id, Expense expense) {
        if (!repository.existsById(id)) return null;
        expense.setId(id);
        return repository.save(expense);
    }

    public ExpenseBalanceResponse totalBalance() {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (ExpenseTypeTotal row : repository.totalsByType()) {
            if (row.getType() == ExpenseType.INCOME) {
                income = row.getTotal();
            } else {
                expense = row.getTotal();
            }
        }

        return new ExpenseBalanceResponse(income, expense);
    }
}