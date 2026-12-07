package com.studentfinance.api.api.dto;

import com.studentfinance.api.dal.model.TransactionType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record TransactionFilter(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            TransactionType type,
                            String category,
                            String q
) {}