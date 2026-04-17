package com.inventory.repository;

import com.inventory.model.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    // All transactions for a specific product (most recent first)
    List<StockTransaction> findByProductIdOrderByTransactionDateDesc(Long productId);

    // All transactions, newest first
    List<StockTransaction> findAllByOrderByTransactionDateDesc();
}
