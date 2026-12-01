package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Uses a real database (H2, in memory) to check that Expense is saved and read correctly.
// @DataJpaTest undoes the changes after each test, so tests do not affect each other.
// Integration tests (@DataJpaTest + H2)
@DataJpaTest
class ExpenseRepositoryTest {
    // Attributes
    @Autowired
    private ExpenseRepository repository;

    // Method newExpense()
    private Expense newExpense() {
        return new Expense(
                null,
                new BigDecimal("12.50"),
                ExpenseType.EXPENSE, "Food",
                LocalDateTime.of(2026, 9, 23, 12, 30),
                "Supermarket",
                "Weekly shopping"
        );
    }

    // Tests
    @Test
    void saveGivesTheExpenseAnId() {
        Expense saved = repository.save(newExpense());

        assertNotNull(saved.getId());
    }

    @Test
    void savedExpenseCanBeReadBack() {
        Long id = repository.saveAndFlush(newExpense()).getId();

        Expense found = repository.findById(id).orElseThrow();

        assertEquals(new BigDecimal("12.50"), found.getAmount());
        assertEquals(ExpenseType.EXPENSE, found.getType());
        assertEquals("Food", found.getCategory());
        assertEquals(LocalDateTime.of(2026, 9, 23, 12, 30), found.getDate());
        assertEquals("Supermarket", found.getTitle());
        assertEquals("Weekly shopping", found.getDescription());
    }

    @Test
    void deletedExpenseNoLongerExists() {
        Long id = repository.save(newExpense()).getId();

        repository.deleteById(id);

        assertFalse(repository.existsById(id));
    }

    @Test
    void totalsAreEmptyWhenThereAreNoTransactions() {
        List<ExpenseTypeTotal> balance = repository.totalsByType();
        assertTrue(balance.isEmpty());
    }

    @Test
    void tableHasIncomesAndNoExpenses() {
        Expense income1 = newExpense();
        income1.setType(ExpenseType.INCOME);
        repository.save(income1);

        Expense income2 = newExpense();
        income2.setType(ExpenseType.INCOME);
        income2.setAmount(BigDecimal.valueOf(2.5));
        repository.save(income2);

        List<ExpenseTypeTotal> balance = repository.totalsByType();

        assertEquals(1, balance.size());
        assertEquals(ExpenseType.INCOME, balance.getFirst().getType());
        assertEquals(0, BigDecimal.valueOf(15).compareTo(balance.getFirst().getTotal()));
    }

    @Test
    void tableHasIncomesAndExpenses() {
        Expense income1 = newExpense();
        income1.setType(ExpenseType.INCOME);
        repository.save(income1);

        Expense income2 = newExpense();
        income2.setType(ExpenseType.INCOME);
        income2.setAmount(BigDecimal.valueOf(2.5));
        repository.save(income2);

        Expense expense = newExpense();
        expense.setAmount(BigDecimal.valueOf(17.5));
        repository.save(expense);

        List<ExpenseTypeTotal> balance = repository.totalsByType();

        assertEquals(2, balance.size());

        for (ExpenseTypeTotal typeTotal : balance) {
            if (typeTotal.getType() == ExpenseType.INCOME) {
                assertEquals(0, BigDecimal.valueOf(15).compareTo(typeTotal.getTotal()));
            } else {
                assertEquals(0, BigDecimal.valueOf(17.5).compareTo(typeTotal.getTotal()));
            }
        }

    }
}
