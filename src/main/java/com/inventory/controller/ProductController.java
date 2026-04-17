package com.inventory.controller;

import com.inventory.dto.ProductRequestDTO;
import com.inventory.dto.StockAdjustmentDTO;
import com.inventory.model.Product;
import com.inventory.model.StockTransaction;
import com.inventory.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ProductController — REST API Layer
 *
 * CV/Interview talking points:
 * - Controller only delegates to Service (no business logic here!)
 * - @Valid triggers bean validation from DTOs
 * - Proper HTTP status codes: 201 Created, 200 OK, 204 No Content
 * - Swagger annotations for professional API documentation
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog CRUD + stock management")
@CrossOrigin(origins = "*")  // Allow requests from the frontend
public class ProductController {

    private final ProductService productService;

    // -----------------------------------------------
    // CRUD Endpoints
    // -----------------------------------------------

    @GetMapping
    @Operation(summary = "Get all products")
    public ResponseEntity<List<Map<String, Object>>> getAllProducts() {

        List<Map<String, Object>> products = productService.getAllProducts()
                .stream()
                .map(p -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", p.getId());
                    map.put("name", p.getName());
                    map.put("sku", p.getSku());
                    map.put("price", p.getPrice());
                    map.put("quantity", p.getQuantity());
                    return map;
                })
                .toList();

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU")
    public ResponseEntity<Product> getProductBySku(@PathVariable String sku) {
        return ResponseEntity.ok(productService.getProductBySku(sku));
    }

    @PostMapping
    @Operation(summary = "Create a new product")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequestDTO dto) {
        Product created = productService.createProduct(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);  // 201
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
                                                  @Valid @RequestBody ProductRequestDTO dto) {
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // -----------------------------------------------
    // Search & Filter
    // -----------------------------------------------

    @GetMapping("/search")
    @Operation(summary = "Search products by name")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchProducts(name));
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<List<Product>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
    }

    // -----------------------------------------------
    // Stock Alert Endpoint
    // -----------------------------------------------

    @GetMapping("/low-stock")
    @Operation(summary = "Get all products below minimum stock threshold (Stock Alerts)")
    public ResponseEntity<List<Product>> getLowStockProducts() {
        return ResponseEntity.ok(productService.getLowStockProducts());
    }

    // -----------------------------------------------
    // Stock Management Endpoints
    // -----------------------------------------------

    @PostMapping("/{id}/stock/adjust")
    @Operation(summary = "Adjust stock (add or remove units)")
    public ResponseEntity<Product> adjustStock(@PathVariable Long id,
                                                @Valid @RequestBody StockAdjustmentDTO dto) {
        return ResponseEntity.ok(productService.adjustStock(id, dto));
    }

    @GetMapping("/{id}/transactions")
    @Operation(summary = "Get transaction history for a product")
    public ResponseEntity<List<StockTransaction>> getTransactionHistory(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getTransactionHistory(id));
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get all transaction history")
    public ResponseEntity<List<StockTransaction>> getAllTransactions() {
        return ResponseEntity.ok(productService.getAllTransactions());
    }

    // -----------------------------------------------
    // Dashboard Summary Endpoint
    // -----------------------------------------------

    @GetMapping("/dashboard/summary")
    @Operation(summary = "Dashboard stats: total products, low stock count, etc.")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        List<Product> all = productService.getAllProducts();
        List<Product> lowStock = productService.getLowStockProducts();

        return ResponseEntity.ok(Map.of(
                "totalProducts", all.size(),
                "lowStockCount", lowStock.size(),
                "totalTransactions", productService.getAllTransactions().size(),
                "lowStockProducts", lowStock
        ));
    }
}




