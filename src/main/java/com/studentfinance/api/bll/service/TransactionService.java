package com.studentfinance.api.bll.service;

import com.studentfinance.api.api.dto.TransactionBalanceResponse;
import com.studentfinance.api.api.dto.TransactionFilter;
import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import com.studentfinance.api.dal.repository.TransactionRepository;
import com.studentfinance.api.dal.repository.TransactionSpecifications;
import com.studentfinance.api.dal.repository.TransactionTypeTotal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service // Spring creates one instance (bean)
@RequiredArgsConstructor
public class TransactionService {
    // Attributes
    private final TransactionRepository repository;

    // Method getTransactions()
    public List<Transaction> getTransactions(TransactionFilter filter) {
        List<Specification<Transaction>> specs = new ArrayList<>();

        if (filter.from() != null) {specs.add(TransactionSpecifications.from(filter.from()));}
        if (filter.to() != null) {specs.add(TransactionSpecifications.to(filter.to()));}
        if (filter.type() != null) {specs.add(TransactionSpecifications.hasType(filter.type()));}
        if (filter.category() != null && !filter.category().isBlank()) {specs.add(TransactionSpecifications.hasCategory(filter.category()));}
        if (filter.q() != null && !filter.q().isBlank()) {specs.add(TransactionSpecifications.search(filter.q()));}

        return repository.findAll(Specification.allOf(specs), Sort.by(Sort.Direction.DESC, "date")); // newest first
    }

    // Method addTransaction()
    public Transaction addTransaction(Transaction transaction) {
        return repository.save(transaction);
    }

    // Method deleteTransaction()
    public boolean deleteTransaction(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    // Method editTransaction()
    public Transaction editTransaction(Long id, Transaction transaction) {
        if (!repository.existsById(id)) return null;
        transaction.setId(id);
        return repository.save(transaction);
    }

    public TransactionBalanceResponse totalBalance() {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (TransactionTypeTotal row : repository.totalsByType()) {
            if (row.getType() == TransactionType.INCOME) {
                income = row.getTotal();
            } else {
                expense = row.getTotal();
            }
        }

        return new TransactionBalanceResponse(income, expense);
    }
}