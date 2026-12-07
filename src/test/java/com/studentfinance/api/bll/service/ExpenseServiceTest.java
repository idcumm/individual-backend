package com.studentfinance.api.bll.service;

import com.studentfinance.api.api.dto.ExpenseBalanceResponse;
import com.studentfinance.api.api.dto.ExpenseFilter;
import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import com.studentfinance.api.dal.repository.ExpenseRepository;
import com.studentfinance.api.dal.repository.ExpenseTypeTotal;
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
class ExpenseServiceTest {
    // Attributes
    @Mock
    private ExpenseRepository repository;

    @InjectMocks
    private ExpenseService service;

    // Method newTotal()
    private ExpenseTypeTotal newTotal(ExpenseType type, BigDecimal total) {
        ExpenseTypeTotal row = mock(ExpenseTypeTotal.class);
        when(row.getType()).thenReturn(type);
        when(row.getTotal()).thenReturn(total);
        return row;
    }

    // Unit Tests
    @Test
    void getExpensesReturnsThemSortedByDateDescending() {
        ExpenseFilter filter = new ExpenseFilter(null, null, null, null, null);
        List<Expense> expenses = List.of(new Expense(), new Expense());
        when(repository.findAll(any(Specification.class), eq(Sort.by(Sort.Direction.DESC, "date")))).thenReturn(expenses);

        assertEquals(expenses, service.getExpenses(filter));
    }

    @Test
    void addExpenseSavesItAndReturnsTheSavedOne() {
        Expense expense = new Expense();
        Expense saved = new Expense();
        when(repository.save(expense)).thenReturn(saved);

        assertSame(saved, service.addExpense(expense));
    }

    @Test
    void deleteExpenseDeletesWhenItExists() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteExpense(1L));
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteExpenseDoesNothingWhenItDoesNotExist() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.deleteExpense(99L));
        verify(repository, never()).deleteById(99L);
    }

    @Test
    void editExpenseEditsWhenItExists() {
        Expense expense = new Expense();
        Expense saved = new Expense();

        when(repository.existsById(1L)).thenReturn(true);
        when(repository.save(expense)).thenReturn(saved);

        assertSame(saved, service.editExpense(1L, expense));
        assertEquals(1L, expense.getId());
    }

    @Test
    void editExpenseDoesNothingWhenItDoesNotExist() {
        Expense expense = new Expense();

        when(repository.existsById(99L)).thenReturn(false);

        assertNull(service.editExpense(99L, expense));
        verify(repository, never()).save(any());
    }

    @Test
    void totalBalanceIsZeroWhenThereAreNoTransactions() {
        when(repository.totalsByType()).thenReturn(List.of());

        ExpenseBalanceResponse balance = service.totalBalance();

        assertEquals(BigDecimal.ZERO, balance.getIncome());
        assertEquals(BigDecimal.ZERO, balance.getExpense());
    }

    @Test
    void totalBalancePutsEachTotalInItsField() {
        // Rows are created before when(...): stubbing them inside thenReturn(...) breaks Mockito
        ExpenseTypeTotal income = newTotal(ExpenseType.INCOME, new BigDecimal("15.00"));
        ExpenseTypeTotal expense = newTotal(ExpenseType.EXPENSE, new BigDecimal("17.50"));
        when(repository.totalsByType()).thenReturn(List.of(income, expense));

        ExpenseBalanceResponse balance = service.totalBalance();

        assertEquals(new BigDecimal("15.00"), balance.getIncome());
        assertEquals(new BigDecimal("17.50"), balance.getExpense());
    }
}
