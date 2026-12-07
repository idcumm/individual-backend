package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Uses a real database (H2, in memory) to check that Transaction is saved and read correctly.
// @DataJpaTest undoes the changes after each test, so tests do not affect each other.
// Integration tests (@DataJpaTest + H2)
@DataJpaTest
class TransactionRepositoryTest {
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
    void saveGivesTheTransactionAnId() {
        Transaction saved = repository.save(newTransaction());

        assertNotNull(saved.getId());
    }

    @Test
    void savedTransactionCanBeReadBack() {
        Long id = repository.saveAndFlush(newTransaction()).getId();

        Transaction found = repository.findById(id).orElseThrow();

        assertEquals(new BigDecimal("12.50"), found.getAmount());
        assertEquals(TransactionType.EXPENSE, found.getType());
        assertEquals("Food", found.getCategory());
        assertEquals(LocalDateTime.of(2026, 9, 23, 12, 30), found.getDate());
        assertEquals("Supermarket", found.getTitle());
        assertEquals("Weekly shopping", found.getDescription());
    }

    @Test
    void deletedTransactionNoLongerExists() {
        Long id = repository.save(newTransaction()).getId();

        repository.deleteById(id);

        assertFalse(repository.existsById(id));
    }

    @Test
    void totalsAreEmptyWhenThereAreNoTransactions() {
        List<TransactionTypeTotal> balance = repository.totalsByType();
        assertTrue(balance.isEmpty());
    }

    @Test
    void tableHasIncomesAndNoExpenses() {
        Transaction income1 = newTransaction();
        income1.setType(TransactionType.INCOME);
        repository.save(income1);

        Transaction income2 = newTransaction();
        income2.setType(TransactionType.INCOME);
        income2.setAmount(BigDecimal.valueOf(2.5));
        repository.save(income2);

        List<TransactionTypeTotal> balance = repository.totalsByType();

        assertEquals(1, balance.size());
        assertEquals(TransactionType.INCOME, balance.getFirst().getType());
        assertEquals(0, BigDecimal.valueOf(15).compareTo(balance.getFirst().getTotal()));
    }

    @Test
    void tableHasIncomesAndExpenses() {
        Transaction income1 = newTransaction();
        income1.setType(TransactionType.INCOME);
        repository.save(income1);

        Transaction income2 = newTransaction();
        income2.setType(TransactionType.INCOME);
        income2.setAmount(BigDecimal.valueOf(2.5));
        repository.save(income2);

        Transaction expense = newTransaction();
        expense.setAmount(BigDecimal.valueOf(17.5));
        repository.save(expense);

        List<TransactionTypeTotal> balance = repository.totalsByType();

        assertEquals(2, balance.size());

        for (TransactionTypeTotal typeTotal : balance) {
            if (typeTotal.getType() == TransactionType.INCOME) {
                assertEquals(0, BigDecimal.valueOf(15).compareTo(typeTotal.getTotal()));
            } else {
                assertEquals(0, BigDecimal.valueOf(17.5).compareTo(typeTotal.getTotal()));
            }
        }

    }
}
