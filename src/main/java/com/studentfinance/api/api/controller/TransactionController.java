package com.studentfinance.api.api.controller;

import com.studentfinance.api.api.dto.TransactionBalanceResponse;
import com.studentfinance.api.api.dto.TransactionFilter;
import com.studentfinance.api.api.dto.TransactionRequest;
import com.studentfinance.api.api.dto.TransactionResponse;
import com.studentfinance.api.api.mapper.TransactionMapper;
import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.bll.service.TransactionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    // Attributes
    private final TransactionService service;
    private final TransactionMapper mapper;

    // Constructor
    public TransactionController(TransactionService service, TransactionMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    // Method getTransactions()
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getTransactions(TransactionFilter filter) {
        List<Transaction> transactions = service.getTransactions(filter);
        List<TransactionResponse> responses = new ArrayList<>();
        for (Transaction transaction : transactions) {
            TransactionResponse r = mapper.toResponse(transaction);
            responses.add(r);
        }
        return ResponseEntity.status(200).body(responses); // OK
    }

    // Method getBalance()
    @GetMapping("/balance")
    public ResponseEntity<TransactionBalanceResponse> getBalance() {
        TransactionBalanceResponse balance = service.totalBalance();
        return ResponseEntity.status(200).body(balance);
    }


    // Method addTransaction()
    @PostMapping
    public ResponseEntity<TransactionResponse> addTransaction(@Valid @RequestBody TransactionRequest request) {
        Transaction transaction = mapper.toTransaction(request);
        Transaction saved = service.addTransaction(transaction);
        return ResponseEntity.status(201).body(mapper.toResponse(saved)); // Created
    }

    // Method deleteTransaction()
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) { // @PathVariable gets the id from /{id}
        boolean deleted = service.deleteTransaction(id);
        if (deleted) return ResponseEntity.status(204).build(); // No Content
        return ResponseEntity.status(404).build(); // Not Found
    }

    // Method editTransaction()
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> editTransaction(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        Transaction transaction = mapper.toTransaction(request);
        Transaction edited = service.editTransaction(id, transaction);
        if (edited != null) return ResponseEntity.status(200).body(mapper.toResponse(edited)); // OK
        return ResponseEntity.status(404).build(); // Not Found
    }
}