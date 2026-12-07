package com.studentfinance.api.api.controller;

import com.studentfinance.api.api.dto.TransactionBalanceResponse;
import com.studentfinance.api.api.dto.TransactionFilter;
import com.studentfinance.api.api.mapper.TransactionMapper;
import com.studentfinance.api.bll.service.TransactionService;
import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Sends fake HTTP requests to the controller and checks the status code and the JSON.
// Integration tests (@WebMvcTest + MockMvc)
@WebMvcTest(TransactionController.class)
@Import(TransactionMapper.class)
class TransactionControllerTest {
    // Attributes
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService service;

    private final Transaction transaction = new Transaction(
            1L,
            new BigDecimal("12.50"),
            TransactionType.EXPENSE,
            "Food",
            LocalDateTime.of(2026, 9, 23, 14, 30),
            "Supermarket",
            "Weekly shopping"
    );

    // Tests
    @Test
    void getReturnsTheTransactionsAsJson() throws Exception {
        TransactionFilter filter = new TransactionFilter(null, null, null, null, null);
        when(service.getTransactions(filter)).thenReturn(List.of(transaction));

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].amount").value(12.5))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"))
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[0].date").value("2026-09-23T14:30:00"))
                .andExpect(jsonPath("$[0].title").value("Supermarket"))
                .andExpect(jsonPath("$[0].description").value("Weekly shopping"));
    }

    // The filters themselves are tested in TransactionSpecificationsTest; here i only check that the query params reach the service
    @Test
    void getPassesTheQueryParamsToTheServiceAsAFilter() throws Exception {
        mockMvc.perform(get("/transactions")
                        .param("from", "2026-09-01")
                        .param("to", "2026-09-30")
                        .param("type", "INCOME")
                        .param("category", "Food")
                        .param("q", "super"))
                .andExpect(status().isOk());

        ArgumentCaptor<TransactionFilter> captor = ArgumentCaptor.forClass(TransactionFilter.class);
        verify(service).getTransactions(captor.capture());
        TransactionFilter filter = captor.getValue();
        assertEquals(LocalDate.of(2026, 9, 1), filter.from());
        assertEquals(LocalDate.of(2026, 9, 30), filter.to());
        assertEquals(TransactionType.INCOME, filter.type());
        assertEquals("Food", filter.category());
        assertEquals("super", filter.q());
    }

    @Test
    void getReturns400AndSearchesNothingWhenTheDateIsInvalid() throws Exception {
        mockMvc.perform(get("/transactions").param("from", "2026-13-01"))
                .andExpect(status().isBadRequest());

        verify(service, never()).getTransactions(any());
    }

    @Test
    void getReturns400AndSearchesNothingWhenTheTypeDoesNotExist() throws Exception {
        mockMvc.perform(get("/transactions").param("type", "NOEXISTE"))
                .andExpect(status().isBadRequest());

        verify(service, never()).getTransactions(any());
    }

    @Test
    void postReturns201AndTheCreatedTransaction() throws Exception {
        when(service.addTransaction(any())).thenReturn(transaction);

        String body = """
                {"amount": 12.50,
                "type": "EXPENSE",
                "category": "Food",
                "date": "2026-09-23T14:30:00",
                "description": "Supermarket"}
                """;

        mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("Food"));
    }

    // Each validation rule is tested in TransactionRequestTest; here i only check that the controller applies them
    @Test
    void postReturns400AndSavesNothingWhenTheBodyIsInvalid() throws Exception {
        String bodyWithoutAmount = """
                {"type": "EXPENSE", "category": "Food", "date": "2026-09-23T14:30:00"}
                """;

        mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON).content(bodyWithoutAmount))
                .andExpect(status().isBadRequest());

        verify(service, never()).addTransaction(any());
    }

    @Test
    void deleteReturns204WhenTheTransactionExists() throws Exception {
        when(service.deleteTransaction(1L)).thenReturn(true);

        mockMvc.perform(delete("/transactions/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteReturns404WhenTheTransactionDoesNotExist() throws Exception {
        when(service.deleteTransaction(99L)).thenReturn(false);

        mockMvc.perform(delete("/transactions/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putReturns200WhenTheTransactionIsEdited() throws Exception {
        String body = """
                {"amount": 12.50,
                "type": "EXPENSE",
                "category": "Food",
                "date": "2026-09-23T14:30:00",
                "description": "Supermarket"}
                """;

        when(service.editTransaction(eq(1L), any())).thenReturn(transaction);

        mockMvc.perform(put("/transactions/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.category").value("Food"));
    }

    @Test
    void putReturns404WhenTheTransactionDoesNotExist() throws Exception {
        String body = """
                {"amount": 12.50,
                "type": "EXPENSE",
                "category": "Food",
                "date": "2026-09-23T14:30:00",
                "description": "Supermarket"}
                """;

        when(service.editTransaction(eq(99L), any())).thenReturn(null);

        mockMvc.perform(put("/transactions/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void putReturns400AndSavesNothingWhenTheBodyIsInvalid() throws Exception {
        String bodyWithoutAmount = """
                {"type": "EXPENSE",
                "category": "Food",
                "date": "2026-09-23T14:30:00"}
                """;

        mockMvc.perform(put("/transactions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyWithoutAmount))
                .andExpect(status().isBadRequest());

        verify(service, never()).editTransaction(any(), any());
    }

    @Test
    void getBalanceReturns200AndTheTotalsAsJson() throws Exception {
        when(service.totalBalance())
                .thenReturn(new TransactionBalanceResponse(new BigDecimal("15.50"), new BigDecimal("17.25")));

        mockMvc.perform(get("/transactions/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.income").value(15.5))
                .andExpect(jsonPath("$.expense").value(17.25));
    }
}
