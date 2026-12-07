package com.studentfinance.api.bll.service;

import com.studentfinance.api.api.dto.TransactionBalanceResponse;
import com.studentfinance.api.api.dto.TransactionFilter;
import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import com.studentfinance.api.dal.repository.TransactionRepository;
import com.studentfinance.api.dal.repository.TransactionTypeTotal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Tests the service alone: the repository is a mock (a fake), so no database is used
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    // Attributes
    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionService service;

    // Method newTotal()
    private TransactionTypeTotal newTotal(TransactionType type, BigDecimal total) {
        TransactionTypeTotal row = mock(TransactionTypeTotal.class);
        when(row.getType()).thenReturn(type);
        when(row.getTotal()).thenReturn(total);
        return row;
    }

    // Unit Tests
    @Test
    void getTransactionsReturnsThemSortedByDateDescending() {
        TransactionFilter filter = new TransactionFilter(null, null, null, null, null);
        List<Transaction> transactions = List.of(new Transaction(), new Transaction());
        when(repository.findAll(any(Specification.class), eq(Sort.by(Sort.Direction.DESC, "date")))).thenReturn(transactions);

        assertEquals(transactions, service.getTransactions(filter));
    }

    @Test
    void addTransactionSavesItAndReturnsTheSavedOne() {
        Transaction transaction = new Transaction();
        Transaction saved = new Transaction();
        when(repository.save(transaction)).thenReturn(saved);

        assertSame(saved, service.addTransaction(transaction));
    }

    @Test
    void deleteTransactionDeletesWhenItExists() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteTransaction(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteTransactionDoesNothingWhenItDoesNotExist() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.deleteTransaction(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void editTransactionEditsWhenItExists() {
        Transaction transaction = new Transaction();
        Transaction saved = new Transaction();

        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(transaction)).thenReturn(saved);

        assertSame(saved, service.editTransaction(1L, transaction));
        assertEquals(1L, transaction.getId());
    }

    @Test
    void editTransactionDoesNothingWhenItDoesNotExist() {
        Transaction transaction = new Transaction();

        when(repository.existsById(99L)).thenReturn(false);

        assertNull(service.editTransaction(99L, transaction));
        verify(repository, never()).save(any());
    }

    @Test
    void totalBalanceIsZeroWhenThereAreNoTransactions() {
        when(repository.totalsByType()).thenReturn(List.of());

        TransactionBalanceResponse balance = service.totalBalance();

        assertEquals(BigDecimal.ZERO, balance.getIncome());
        assertEquals(BigDecimal.ZERO, balance.getExpense());
    }

    @Test
    void totalBalancePutsEachTotalInItsField() {
        // Rows are created before when(...): stubbing them inside thenReturn(...) breaks Mockito
        TransactionTypeTotal income = newTotal(TransactionType.INCOME, new BigDecimal("15.00"));
        TransactionTypeTotal expense = newTotal(TransactionType.EXPENSE, new BigDecimal("17.50"));
        when(repository.totalsByType()).thenReturn(List.of(income, expense));

        TransactionBalanceResponse balance = service.totalBalance();

        assertEquals(new BigDecimal("15.00"), balance.getIncome());
        assertEquals(new BigDecimal("17.50"), balance.getExpense());
    }
}
