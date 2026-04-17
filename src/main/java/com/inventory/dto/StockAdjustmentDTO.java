package com.inventory.dto;

import com.inventory.model.StockTransaction;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockAdjustmentDTO {

    @NotNull(message = "Quantity is required")
    private Integer quantity;  // Positive for stock-in, negative for stock-out

    @NotNull(message = "Transaction type is required")
    private StockTransaction.TransactionType type;

    private String notes;
}
