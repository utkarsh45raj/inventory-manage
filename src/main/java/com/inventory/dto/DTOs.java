package com.inventory.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

// ===================================================
// Product DTOs
// ===================================================

/**
 * Used for creating or updating a product.
 * DTOs keep your API layer clean and separate from JPA entities.
 */

public class DTOs {
    public static Class<ProductRequestDTO> productRequest() { return ProductRequestDTO.class; }
    public static Class<StockAdjustmentDTO> stockAdjustment() { return StockAdjustmentDTO.class; }
}
