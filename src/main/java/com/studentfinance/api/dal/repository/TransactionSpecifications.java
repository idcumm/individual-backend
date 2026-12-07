package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Transaction;
import com.studentfinance.api.dal.model.TransactionType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class TransactionSpecifications {
    public static Specification<Transaction> hasType(TransactionType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    public static Specification<Transaction> hasCategory(String category) {
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<Transaction> from(LocalDate from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), from.atStartOfDay());
    }

    public static Specification<Transaction> to(LocalDate to) {
        return (root, query, cb) -> cb.lessThan(root.get("date"), to.plusDays(1).atStartOfDay());
    }

    public static Specification<Transaction> search(String q) {
        return (root, query, cb) -> {
            String text = q.toLowerCase();
            return cb.or(
                    cb.greaterThan(cb.locate(cb.lower(root.get("title")), text), 0),
                    cb.greaterThan(cb.locate(cb.lower(root.get("description")), text), 0)
            );
        };
    }
}
