package com.studentfinance.api.api.mapper;

import com.studentfinance.api.api.dto.TransactionRequest;
import com.studentfinance.api.api.dto.TransactionResponse;
import com.studentfinance.api.dal.model.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {
    // Method toTransaction()
    public Transaction toTransaction(TransactionRequest request) {
        return new Transaction(
                null,
                request.getAmount(),
                request.getType(),
                request.getCategory(),
                request.getDate(),
                request.getTitle(),
                request.getDescription());
    }

    // Method toResponse()
    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getDate(),
                transaction.getTitle(),
                transaction.getDescription());
    }
}
