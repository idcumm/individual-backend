package com.studentfinance.api.api.dto;

import com.studentfinance.api.dal.model.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TransactionResponse {
    // Attributes
    private Long id;
    private BigDecimal amount;
    private TransactionType type;
    private String category;
    private LocalDateTime date;
    private String title;
    private String description;
}
