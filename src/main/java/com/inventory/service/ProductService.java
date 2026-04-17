package com.inventory.service;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.StockAdjustmentDTO;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.exception.DuplicateSkuException;
import com.inventory.model.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ProductService — Business Logic Layer
 *
 * Interview talking points:
 * - @Transactional ensures atomicity: if anything fails, DB rolls back
 * - @RequiredArgsConstructor = Lombok constructor injection (preferred over @Autowired)
 * - Service layer is the right place for business rules (not controllers!)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final StockTransactionRepository transactionRepository;

    // -----------------------------------------------
    // READ
    // -----------------------------------------------

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public Product getProductBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
    }

    /**
     * Stock Alert: Returns only products that are below their minimum threshold.
     * Core business rule — great to explain in interviews!
     */
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    // -----------------------------------------------
    // CREATE
    // -----------------------------------------------

    @Transactional
    public Product createProduct(ProductRequestDTO dto) {
        // Business rule: SKU must be unique
        if (productRepository.existsBySku(dto.getSku())) {
            throw new DuplicateSkuException("A product with SKU '" + dto.getSku() + "' already exists.");
        }

        Product product = Product.builder()
                .name(dto.getName())
                .sku(dto.getSku())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .minimumThreshold(dto.getMinimumThreshold() != null ? dto.getMinimumThreshold() : 5)
                .build();

        // Resolve Category (Many-to-One)
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + dto.getCategoryId()));
            product.setCategory(category);
        }

        // Resolve Supplier (Many-to-One)
        if (dto.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + dto.getSupplierId()));
            product.setSupplier(supplier);
        }

        // Build WarehouseLocation (One-to-One)
        if (dto.getWarehouseAisle() != null) {
            WarehouseLocation location = WarehouseLocation.builder()
                    .aisle(dto.getWarehouseAisle())
                    .shelf(dto.getWarehouseShelf())
                    .bin(dto.getWarehouseBin())
                    .build();
            product.setWarehouseLocation(location);
        }

        Product saved = productRepository.save(product);
        log.info("Created product: {} (SKU: {})", saved.getName(), saved.getSku());

        // Log the initial stock as a transaction
        if (saved.getQuantity() > 0) {
            logTransaction(saved, saved.getQuantity(), 0, saved.getQuantity(),
                    StockTransaction.TransactionType.STOCK_IN, "Initial stock entry");
        }

        return saved;
    }

    // -----------------------------------------------
    // UPDATE
    // -----------------------------------------------

    @Transactional
    public Product updateProduct(Long id, ProductRequestDTO dto) {
        Product product = getProductById(id);

        // If SKU changed, verify new SKU isn't taken
        if (!product.getSku().equals(dto.getSku()) && productRepository.existsBySku(dto.getSku())) {
            throw new DuplicateSkuException("SKU '" + dto.getSku() + "' is already in use.");
        }

        product.setName(dto.getName());
        product.setSku(dto.getSku());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setMinimumThreshold(dto.getMinimumThreshold());

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }

        if (dto.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
            product.setSupplier(supplier);
        }

        return productRepository.save(product);
    }

    // -----------------------------------------------
    // DELETE
    // -----------------------------------------------

    @Transactional
    
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // 🔥 Delete related transactions safely
        transactionRepository.findByProductIdOrderByTransactionDateDesc(id)
                .forEach(transactionRepository::delete);

        // Break relationships
        product.setCategory(null);
        product.setSupplier(null);
        product.setWarehouseLocation(null);

        productRepository.delete(product);
    }

    // -----------------------------------------------
    // STOCK MANAGEMENT
    // -----------------------------------------------

    /**
     * Adjusts stock quantity and records a transaction.
     * This is the core of the transaction history feature.
     *
     * @param productId  the product to adjust
     * @param dto        contains quantity change, type, and notes
     */
    @Transactional
    public Product adjustStock(Long productId, StockAdjustmentDTO dto) {
        Product product = getProductById(productId);

        int before = product.getQuantity();
        int change = dto.getQuantity();
        int after = before + change;

        if (after < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Current: " + before + ", Requested removal: " + Math.abs(change));
        }

        product.setQuantity(after);
        Product saved = productRepository.save(product);

        // Record the transaction
        logTransaction(saved, change, before, after, dto.getType(), dto.getNotes());

        // Log a warning if now low stock
        if (saved.isLowStock()) {
            log.warn("LOW STOCK ALERT: {} (SKU: {}) — only {} units left (threshold: {})",
                    saved.getName(), saved.getSku(), after, saved.getMinimumThreshold());
        }

        return saved;
    }

    public List<StockTransaction> getTransactionHistory(Long productId) {
        return transactionRepository.findByProductIdOrderByTransactionDateDesc(productId);
    }

    public List<StockTransaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc();
    }

    // -----------------------------------------------
    // Private Helper
    // -----------------------------------------------

    private void logTransaction(Product product, int quantityChanged, int before,
                                 int after, StockTransaction.TransactionType type, String notes) {
        StockTransaction tx = StockTransaction.builder()
                .product(product)
                .type(type)
                .quantityChanged(quantityChanged)
                .quantityBefore(before)
                .quantityAfter(after)
                .notes(notes)
                .build();
        transactionRepository.save(tx);
    }
}
