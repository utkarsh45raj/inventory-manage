package com.inventory.repository;

import com.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ProductRepository
 * Spring Data JPA handles all SQL automatically.
 * Custom JPQL queries demonstrate JPA knowledge for interviews.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findBySupplierId(Long supplierId);

    // Custom JPQL: find products where quantity is below minimumThreshold
    // This is the Stock Alert query — a key talking point for interviews
    @Query("SELECT p FROM Product p WHERE p.quantity < p.minimumThreshold")
    List<Product> findLowStockProducts();

    // Search by name (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);
}
