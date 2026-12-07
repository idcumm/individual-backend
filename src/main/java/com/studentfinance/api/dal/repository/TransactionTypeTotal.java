package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.TransactionType;
import java.math.BigDecimal;

public interface TransactionTypeTotal {
    TransactionType getType();
    BigDecimal getTotal();
}
