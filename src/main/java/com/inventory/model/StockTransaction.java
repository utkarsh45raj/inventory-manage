package com.inventory.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * StockTransaction Entity
 * Records every stock change — audit trail / transaction history.
 * CV talking point: shows understanding of audit logging patterns.
 */
@Entity
@Table(name = "stock_transactions")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private Integer quantityChanged;    // e.g. +10 or -5

    @Column(nullable = false)
    private Integer quantityBefore;

    @Column(nullable = false)
    private Integer quantityAfter;

    private String notes;               // e.g. "Restocked from supplier", "Sold to customer"

    @Column(updatable = false)
    @Builder.Default
    private LocalDateTime transactionDate = LocalDateTime.now();

    // -----------------------------------------------
    // Enum for Transaction Type
    // -----------------------------------------------
    public enum TransactionType {
        STOCK_IN,       // Stock added (e.g. received from supplier)
        STOCK_OUT,      // Stock removed (e.g. sold, returned to supplier)
        ADJUSTMENT      // Manual correction
    }
}
