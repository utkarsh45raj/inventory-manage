package com.inventory.service;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.StockAdjustmentDTO;
import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.model.Product;
import com.inventory.model.StockTransaction;
import com.inventory.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for ProductService
 *
 * CV/Interview talking point:
 * - @ExtendWith(MockitoExtension.class) = pure unit tests, no Spring context needed (fast!)
 * - @Mock creates mock dependencies; @InjectMocks injects them into the service
 * - Tests verify business rules, not framework behavior
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private SupplierRepository supplierRepository;
    @Mock private StockTransactionRepository transactionRepository;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .sku("SKU-TEST-001")
                .price(new BigDecimal("99.99"))
                .quantity(10)
                .minimumThreshold(5)
                .build();
    }

    @Test
    @DisplayName("Should return product when valid ID is provided")
    void getProductById_found() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        Product result = productService.getProductById(1L);

        assertThat(result.getSku()).isEqualTo("SKU-TEST-001");
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product not found")
    void getProductById_notFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Should throw DuplicateSkuException when SKU already exists")
    void createProduct_duplicateSku() {
        when(productRepository.existsBySku("SKU-TEST-001")).thenReturn(true);

        ProductRequestDTO dto = ProductRequestDTO.builder()
                .name("Another Product").sku("SKU-TEST-001")
                .price(new BigDecimal("50.00")).quantity(5).build();

        assertThatThrownBy(() -> productService.createProduct(dto))
                .isInstanceOf(DuplicateSkuException.class)
                .hasMessageContaining("SKU-TEST-001");
    }

    @Test
    @DisplayName("isLowStock() returns true when quantity < minimumThreshold")
    void stockAlert_triggersWhenBelowThreshold() {
        sampleProduct.setQuantity(2);   // below threshold of 5
        assertThat(sampleProduct.isLowStock()).isTrue();
    }

    @Test
    @DisplayName("isLowStock() returns false when quantity >= minimumThreshold")
    void stockAlert_doesNotTriggerWhenSufficient() {
        sampleProduct.setQuantity(5);   // equal to threshold
        assertThat(sampleProduct.isLowStock()).isFalse();
    }

    @Test
    @DisplayName("adjustStock should update quantity and log transaction")
    void adjustStock_addsStockCorrectly() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
        when(transactionRepository.save(any(StockTransaction.class))).thenReturn(null);

        StockAdjustmentDTO dto = StockAdjustmentDTO.builder()
                .quantity(5).type(StockTransaction.TransactionType.STOCK_IN)
                .notes("Restocked").build();

        Product result = productService.adjustStock(1L, dto);

        assertThat(result.getQuantity()).isEqualTo(15); // 10 + 5
        verify(transactionRepository, times(1)).save(any(StockTransaction.class));
    }

    @Test
    @DisplayName("adjustStock should throw when removing more than available")
    void adjustStock_insufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        StockAdjustmentDTO dto = StockAdjustmentDTO.builder()
                .quantity(-50).type(StockTransaction.TransactionType.STOCK_OUT)
                .notes("Remove too much").build();

        assertThatThrownBy(() -> productService.adjustStock(1L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    @DisplayName("getLowStockProducts returns only products below threshold")
    void getLowStockProducts_returnsCorrectList() {
        Product lowProduct = Product.builder().id(2L).name("Low Item")
                .quantity(1).minimumThreshold(5).build();
        when(productRepository.findLowStockProducts()).thenReturn(List.of(lowProduct));

        List<Product> result = productService.getLowStockProducts();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isLowStock()).isTrue();
    }
}
