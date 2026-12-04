package com.studentfinance.api.api.dto;

import com.studentfinance.api.dal.model.ExpenseType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record ExpenseFilter(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            ExpenseType type,
                            String category,
                            String q
) {}