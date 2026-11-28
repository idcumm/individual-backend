package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.ExpenseType;
import java.math.BigDecimal;

public interface ExpenseTypeTotal {
    ExpenseType getType();
    BigDecimal getTotal();
}
