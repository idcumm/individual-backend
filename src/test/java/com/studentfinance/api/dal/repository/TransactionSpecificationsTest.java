package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.studentfinance.api.dal.repository.TransactionSpecifications.*;
import static org.junit.jupiter.api.Assertions.*;

// Specifications only build SQL, so they are tested against a real database (H2) through the repository.
// Integration tests (@DataJpaTest + H2)
@DataJpaTest
class TransactionSpecificationsTest {
    // Attributes
    @Autowired
    private TransactionRepository repository;

    // Method newTransaction()
    private Transaction newTransaction() {
        return new Transaction(
                null,
                new BigDecimal("12.50"),
                TransactionType.EXPENSE, "Food",
                LocalDateTime.of(2026, 9, 23, 12, 30),
                "Supermarket",
                "Weekly shopping"
        );
    }

    // Tests
    @Test
    void filtersByType() {
        Transaction transaction = newTransaction();
        repository.save(transaction);

        Transaction income = newTransaction();
        income.setType(TransactionType.INCOME);
        repository.save(income);

        List<Transaction> result = repository.findAll(hasType(TransactionType.INCOME));

        assertEquals(1, result.size());
        assertEquals(TransactionType.INCOME, result.getFirst().getType());
    }

    @Test
    void filtersByCategory() {
        Transaction transaction1 = newTransaction();
        repository.save(transaction1);

        Transaction transaction2 = newTransaction();
        transaction2.setCategory("Salary");
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(hasCategory("Food"));

        assertEquals(1, result.size());
        assertEquals("Food", result.getFirst().getCategory());
    }

    @Test
    void filtersByFromDate() {
        Transaction transaction1 = newTransaction();
        repository.save(transaction1);

        Transaction transaction2 = newTransaction();
        transaction2.setDate(LocalDateTime.of(2026, 9, 24, 0, 0));
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(from(LocalDate.of(2026, 9, 24)));

        assertEquals(1, result.size());
        assertEquals(LocalDateTime.of(2026, 9, 24, 0, 0), result.getFirst().getDate());
    }

    @Test
    void filtersByToDate() {
        Transaction transaction1 = newTransaction();
        transaction1.setDate(LocalDateTime.of(2026, 9, 23, 23, 59));
        repository.save(transaction1);

        Transaction transaction2 = newTransaction();
        transaction2.setDate(LocalDateTime.of(2026, 9, 24, 0, 0));
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(to(LocalDate.of(2026, 9, 23)));

        assertEquals(1, result.size());
        assertEquals(LocalDateTime.of(2026, 9, 23, 23, 59), result.getFirst().getDate());

    }

    @Test
    void filtersBySearchTitle() {
        repository.save(newTransaction());

        Transaction transaction2 = newTransaction();
        transaction2.setTitle("Cinema");
        transaction2.setDescription("Movie night");
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(search("super"));

        assertEquals(1, result.size());
        assertEquals("Supermarket", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchDescription() {
        repository.save(newTransaction());

        Transaction transaction2 = newTransaction();
        transaction2.setTitle("Cinema");
        transaction2.setDescription("Movie night");
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(search("movie"));

        assertEquals(1, result.size());
        assertEquals("Cinema", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchCaseUnsensitive() {
        repository.save(newTransaction());

        Transaction transaction2 = newTransaction();
        transaction2.setTitle("Pizza");
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(search("pIZ"));

        assertEquals(1, result.size());
        assertEquals("Pizza", result.getFirst().getTitle());
    }

    @Test
    void filtersBySearchNullDescription() {
        repository.save(newTransaction());

        Transaction transaction2 = newTransaction();
        transaction2.setTitle("Pizza");
        transaction2.setDescription(null);
        repository.save(transaction2);

        List<Transaction> result = repository.findAll(search("pizza"));

        assertEquals(1, result.size());
        assertEquals("Pizza", result.getFirst().getTitle());
    }

    @Test
    void filtersByMoreThanOneFilter() {
        repository.save(newTransaction());

        Transaction income = newTransaction();
        income.setType(TransactionType.INCOME);
        repository.save(income);

        Transaction otherCategory = newTransaction();
        otherCategory.setCategory("Transport");
        repository.save(otherCategory);

        List<Transaction> result = repository.findAll(
                Specification.allOf(hasType(TransactionType.EXPENSE), hasCategory("Food")));

        assertEquals(1, result.size());
        assertEquals(TransactionType.EXPENSE, result.getFirst().getType());
        assertEquals("Food", result.getFirst().getCategory());
    }
}
