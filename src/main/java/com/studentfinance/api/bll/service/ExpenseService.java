package com.studentfinance.api.bll.service;

import com.studentfinance.api.api.dto.ExpenseBalanceResponse;
import com.studentfinance.api.api.dto.ExpenseFilter;
import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import com.studentfinance.api.dal.repository.ExpenseRepository;
import com.studentfinance.api.dal.repository.ExpenseSpecifications;
import com.studentfinance.api.dal.repository.ExpenseTypeTotal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service // Spring creates one instance (bean)
@RequiredArgsConstructor
public class ExpenseService {
    // Attributes
    private final ExpenseRepository repository;

    // Method getExpenses()
    public List<Expense> getExpenses(ExpenseFilter filter) {
        List<Specification<Expense>> specs = new ArrayList<>();

        if (filter.from() != null) {specs.add(ExpenseSpecifications.from(filter.from()));}
        if (filter.to() != null) {specs.add(ExpenseSpecifications.to(filter.to()));}
        if (filter.type() != null) {specs.add(ExpenseSpecifications.hasType(filter.type()));}
        if (filter.category() != null && !filter.category().isBlank()) {specs.add(ExpenseSpecifications.hasCategory(filter.category()));}
        if (filter.q() != null && !filter.q().isBlank()) {specs.add(ExpenseSpecifications.search(filter.q()));}

        return repository.findAll(Specification.allOf(specs), Sort.by(Sort.Direction.DESC, "date")); // newest first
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