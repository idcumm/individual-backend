package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.studentfinance.api.dal.repository.ExpenseSpecifications.*;
import static org.junit.jupiter.api.Assertions.*;

// Specifications only build SQL, so they are tested against a real database (H2) through the repository.
// Integration tests (@DataJpaTest + H2)
@DataJpaTest
class ExpenseSpecificationsTest {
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
    void filtersByType() {
        Expense expense = newExpense();
        repository.save(expense);

        Expense income = newExpense();
        income.setType(ExpenseType.INCOME);
        repository.save(income);

        List<Expense> result = repository.findAll(hasType(ExpenseType.INCOME));

        assertEquals(1, result.size());
        assertEquals(ExpenseType.INCOME, result.getFirst().getType());
    }

    @Test
    void filtersByCategory() {
        Expense expense1 = newExpense();
        repository.save(expense1);

        Expense expense2 = newExpense();
        expense2.setCategory("Salary");
        repository.save(expense2);

        List<Expense> result = repository.findAll(hasCategory("Food"));

        assertEquals(1, result.size());
        assertEquals("Food", result.getFirst().getCategory());
    }

    @Test
    void filtersByFromDate() {
        Expense expense1 = newExpense();
        repository.save(expense1);

        Expense expense2 = newExpense();
        expense2.setDate(LocalDateTime.of(2026, 9, 24, 0, 0));
        repository.save(expense2);

        List<Expense> result = repository.findAll(from(LocalDate.of(2026, 9, 24)));

        assertEquals(1, result.size());
        assertEquals(LocalDateTime.of(2026, 9, 24, 0, 0), result.getFirst().getDate());
    }

    @Test
    void filtersByToDate() {
        Expense expense1 = newExpense();
        expense1.setDate(LocalDateTime.of(2026, 9, 23, 23, 59));
        repository.save(expense1);

        Expense expense2 = newExpense();
        expense2.setDate(LocalDateTime.of(2026, 9, 24, 0, 0));
        repository.save(expense2);

        List<Expense> result = repository.findAll(to(LocalDate.of(2026, 9, 23)));

        assertEquals(1, result.size());
        assertEquals(LocalDateTime.of(2026, 9, 23, 23, 59), result.getFirst().getDate());

    }

    @Test
    void filtersBySearchTitle() {
        repository.save(newExpense());

        Expense expense2 = newExpense();
        expense2.setTitle("Cinema");
        expense2.setDescription("Movie night");
        repository.save(expense2);

        List<Expense> result = repository.findAll(search("super"));

        assertEquals(1, result.size());
        assertEquals("Supermarket", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchDescription() {
        repository.save(newExpense());

        Expense expense2 = newExpense();
        expense2.setTitle("Cinema");
        expense2.setDescription("Movie night");
        repository.save(expense2);

        List<Expense> result = repository.findAll(search("movie"));

        assertEquals(1, result.size());
        assertEquals("Cinema", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchCaseUnsensitive() {
        repository.save(newExpense());

        Expense expense2 = newExpense();
        expense2.setTitle("Pizza");
        repository.save(expense2);

        List<Expense> result = repository.findAll(search("pIZ"));

        assertEquals(1, result.size());
        assertEquals("Pizza", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchNullDescription() {
        repository.save(newExpense());

        Expense expense2 = newExpense();
        expense2.setTitle("Pizza");
        expense2.setDescription(null);
        repository.save(expense2);

        List<Expense> result = repository.findAll(search("pizza"));

        assertEquals(1, result.size());
        assertEquals("Pizza", result.getFirst().getTitle());
    }

    @Test
    void filtersByMoreThanOneFilter() {
        repository.save(newExpense());

        Expense income = newExpense();
        income.setType(ExpenseType.INCOME);
        repository.save(income);

        Expense otherCategory = newExpense();
        otherCategory.setCategory("Transport");
        repository.save(otherCategory);

        List<Expense> result = repository.findAll(
                Specification.allOf(hasType(ExpenseType.EXPENSE), hasCategory("Food")));

        assertEquals(1, result.size());
        assertEquals(ExpenseType.EXPENSE, result.getFirst().getType());
        assertEquals("Food", result.getFirst().getCategory());
    }
}
