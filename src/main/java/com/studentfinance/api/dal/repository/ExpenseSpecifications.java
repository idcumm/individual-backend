package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Expense;
import com.studentfinance.api.dal.model.ExpenseType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class ExpenseSpecifications {
    public static Specification<Expense> hasType(ExpenseType type) {
        return (root, query, cb) -> cb.equal(root.get("type"), type);
    }

    public static Specification<Expense> hasCategory(String category) {
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<Expense> from(LocalDate from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), from.atStartOfDay());
    }

    public static Specification<Expense> to(LocalDate to) {
        return (root, query, cb) -> cb.lessThan(root.get("date"), to.plusDays(1).atStartOfDay());
    }

    public static Specification<Expense> search(String q) {
        return (root, query, cb) -> {
            String text = q.toLowerCase();
            return cb.or(
                    cb.greaterThan(cb.locate(cb.lower(root.get("title")), text), 0),
                    cb.greaterThan(cb.locate(cb.lower(root.get("description")), text), 0)
            );
        };
    }
}
