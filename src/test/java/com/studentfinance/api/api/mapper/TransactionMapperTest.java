package com.studentfinance.api.api.mapper;

import com.studentfinance.api.api.dto.TransactionRequest;
import com.studentfinance.api.api.dto.TransactionResponse;
import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// Checks that the mapper copies every field between the DTOs and the model
class TransactionMapperTest {
    // Attributes
    private final TransactionMapper mapper = new TransactionMapper();

    // Unit Tests
    @Test
    void toTransactionCopiesAllFieldsAndLeavesIdEmpty() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("12.50"));
        request.setType(TransactionType.EXPENSE);
        request.setCategory("Food");
        request.setDate(LocalDateTime.of(2026, 9, 23, 20, 19));
        request.setTitle("Supermarket");
        request.setDescription("Weekly shopping");

        Transaction transaction = mapper.toTransaction(request);

        assertNull(transaction.getId()); // the database sets the id later
        assertEquals(new BigDecimal("12.50"), transaction.getAmount());
        assertEquals(TransactionType.EXPENSE, transaction.getType());
        assertEquals("Food", transaction.getCategory());
        assertEquals(LocalDateTime.of(2026, 9, 23, 20, 19), transaction.getDate());
        assertEquals("Supermarket", transaction.getTitle());
        assertEquals("Weekly shopping", transaction.getDescription());
    }

    @Test
    void toResponseCopiesAllFields() {
        Transaction transaction = new Transaction(
                1L,
                new BigDecimal("12.50"),
                TransactionType.INCOME,
                "Salary",
                LocalDateTime.of(2026, 9, 23, 20, 19),
                "September",
                "Monthly pay");

        TransactionResponse response = mapper.toResponse(transaction);

        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("12.50"), response.getAmount());
        assertEquals(TransactionType.INCOME, response.getType());
        assertEquals("Salary", response.getCategory());
        assertEquals(LocalDateTime.of(2026, 9, 23, 20, 19), response.getDate());
        assertEquals("September", response.getTitle());
        assertEquals("Monthly pay", response.getDescription());
    }
}
