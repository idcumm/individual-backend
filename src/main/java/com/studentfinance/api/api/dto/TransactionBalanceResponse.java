package com.studentfinance.api.api.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class TransactionBalanceResponse {
    private BigDecimal income;
    private BigDecimal expense;

}
