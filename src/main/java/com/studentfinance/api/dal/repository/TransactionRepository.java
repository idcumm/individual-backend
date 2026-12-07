package com.studentfinance.api.dal.repository;

import com.studentfinance.api.dal.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// Implements methods like findAll(), save(transaction), existsById(id), deleteById(id)...
public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    @Query("select e.type as type, sum(e.amount) as total from Transaction e group by e.type")
    List<TransactionTypeTotal> totalsByType();
}
