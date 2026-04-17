package com.inventory.config;

import com.inventory.model.*;
import com.inventory.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DataSeeder
 * Runs on startup to pre-populate the H2 database with demo data.
 * CommandLineRunner is a Spring Boot hook that runs after the context loads.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockTransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        log.info("Seeding demo data...");

        // ── Categories ──────────────────────────────
        Category electronics = categoryRepository.save(Category.builder()
                .name("Electronics").description("Electronic devices and components").build());
        Category grocery = categoryRepository.save(Category.builder()
                .name("Grocery").description("Food and beverage items").build());
        Category stationery = categoryRepository.save(Category.builder()
                .name("Stationery").description("Office and writing supplies").build());

        // ── Suppliers ───────────────────────────────
        Supplier techSource = supplierRepository.save(Supplier.builder()
                .name("TechSource India").contactEmail("orders@techsource.in")
                .phone("+91-98765-43210").address("Bengaluru, Karnataka").build());
        Supplier freshFarm = supplierRepository.save(Supplier.builder()
                .name("FreshFarm Co.").contactEmail("supply@freshfarm.in")
                .phone("+91-90000-11111").address("Pune, Maharashtra").build());
        Supplier officePro = supplierRepository.save(Supplier.builder()
                .name("OfficePro Supplies").contactEmail("sales@officepro.in")
                .phone("+91-80000-22222").address("Indore, MP").build());

        // ── Products ────────────────────────────────
        // Normal stock
        Product laptop = productRepository.save(Product.builder()
                .name("Laptop — Dell Inspiron 15").sku("SKU-LAPTOP-001")
                .description("Intel i5, 8GB RAM, 512GB SSD").price(new BigDecimal("55999.00"))
                .quantity(12).minimumThreshold(3)
                .category(electronics).supplier(techSource)
                .warehouseLocation(WarehouseLocation.builder().aisle("A").shelf("1").bin("BIN-01").build())
                .build());

        Product phone = productRepository.save(Product.builder()
                .name("Smartphone — Redmi Note 13").sku("SKU-PHONE-002")
                .description("6.67\" AMOLED, 128GB storage").price(new BigDecimal("17499.00"))
                .quantity(25).minimumThreshold(5)
                .category(electronics).supplier(techSource)
                .warehouseLocation(WarehouseLocation.builder().aisle("A").shelf("2").bin("BIN-02").build())
                .build());

        // LOW STOCK products (to trigger alerts)
        Product apples = productRepository.save(Product.builder()
                .name("Apples — Shimla (1kg)").sku("SKU-APPLE-003")
                .description("Fresh Shimla apples, per kg").price(new BigDecimal("120.00"))
                .quantity(2).minimumThreshold(10)   // only 2 left, threshold = 10 → ALERT
                .category(grocery).supplier(freshFarm)
                .warehouseLocation(WarehouseLocation.builder().aisle("C").shelf("1").bin("BIN-10").build())
                .build());

        Product pen = productRepository.save(Product.builder()
                .name("Ball Pen — Reynolds Blue").sku("SKU-PEN-004")
                .description("Pack of 10 blue ball pens").price(new BigDecimal("45.00"))
                .quantity(3).minimumThreshold(20)   // only 3 left, threshold = 20 → ALERT
                .category(stationery).supplier(officePro)
                .warehouseLocation(WarehouseLocation.builder().aisle("B").shelf("3").bin("BIN-07").build())
                .build());

        Product headphones = productRepository.save(Product.builder()
                .name("Headphones — Sony WH-1000XM5").sku("SKU-HP-005")
                .description("Noise-cancelling wireless headphones").price(new BigDecimal("28990.00"))
                .quantity(7).minimumThreshold(2)
                .category(electronics).supplier(techSource)
                .warehouseLocation(WarehouseLocation.builder().aisle("A").shelf("3").bin("BIN-03").build())
                .build());

        Product notebook = productRepository.save(Product.builder()
                .name("Notebook — A4 Ruled 200pg").sku("SKU-NB-006")
                .description("200-page ruled notebook").price(new BigDecimal("75.00"))
                .quantity(50).minimumThreshold(10)
                .category(stationery).supplier(officePro)
                .warehouseLocation(WarehouseLocation.builder().aisle("B").shelf("1").bin("BIN-05").build())
                .build());

        // ── Seed Transaction History ─────────────────
        seedTransaction(laptop, 20, 0, 20, StockTransaction.TransactionType.STOCK_IN, "Initial stock from TechSource");
        seedTransaction(laptop, -8, 20, 12, StockTransaction.TransactionType.STOCK_OUT, "Sold — bulk order");

        seedTransaction(apples, 30, 0, 30, StockTransaction.TransactionType.STOCK_IN, "Initial delivery from FreshFarm");
        seedTransaction(apples, -28, 30, 2, StockTransaction.TransactionType.STOCK_OUT, "Weekend sale");

        seedTransaction(pen, 50, 0, 50, StockTransaction.TransactionType.STOCK_IN, "New batch from OfficePro");
        seedTransaction(pen, -47, 50, 3, StockTransaction.TransactionType.STOCK_OUT, "Office distribution");

        seedTransaction(phone, 25, 0, 25, StockTransaction.TransactionType.STOCK_IN, "Initial stock");

        log.info("Demo data seeded successfully. {} products created.", productRepository.count());
    }

    private void seedTransaction(Product product, int change, int before, int after,
                                  StockTransaction.TransactionType type, String notes) {
        transactionRepository.save(StockTransaction.builder()
                .product(product)
                .type(type)
                .quantityChanged(change)
                .quantityBefore(before)
                .quantityAfter(after)
                .notes(notes)
                .transactionDate(LocalDateTime.now().minusDays((long)(Math.random() * 14)))
                .build());
    }
}
