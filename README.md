# Inventory Management System

A production-ready REST API built with **Java 17 + Spring Boot 3**, demonstrating clean architecture, JPA relationships, and core backend patterns for internship readiness.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| ORM | Spring Data JPA + Hibernate |
| Database | H2 (dev) / MySQL (prod) |
| Boilerplate | Lombok |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Testing | JUnit 5 + Mockito |

---

## Architecture

```
Controller → Service → Repository → Database
```

- **Controller** — handles HTTP requests, delegates to Service
- **Service** — all business logic lives here (`@Transactional`)
- **Repository** — Spring Data JPA, zero boilerplate SQL
- **Model** — JPA entities with full relationship mapping
- **Exception** — `@RestControllerAdvice` for global error responses
- **Config** — `DataSeeder` for demo data, `OpenApiConfig` for Swagger

---

## Entity Relationships

```
Category  ──< Product >── Supplier
                │
                └──── WarehouseLocation   (One-to-One)
                │
                └──── StockTransaction[]  (One-to-Many)
```

| Pattern | Relationship |
|---------|-------------|
| Many-to-One | Many Products → One Category |
| Many-to-One | Many Products → One Supplier |
| One-to-One | One Product ↔ One WarehouseLocation |
| One-to-Many | One Product → Many StockTransactions |

---

## Key Features

### 1. Product Catalog — Full CRUD
- `GET /api/products` — list all
- `POST /api/products` — create with validation
- `PUT /api/products/{id}` — update
- `DELETE /api/products/{id}` — delete

### 2. Stock Alerts
- `GET /api/products/low-stock` — returns products where `quantity < minimumThreshold`
- Business rule lives in `Product.isLowStock()` and `ProductRepository.findLowStockProducts()` (custom JPQL)

### 3. Supplier Mapping
- Each product links to a Supplier via `@ManyToOne`
- `GET /api/suppliers` — know who to call when stock is low

### 4. Transaction History
- Every stock change is recorded automatically
- `GET /api/products/{id}/transactions` — full audit trail per product
- `GET /api/products/transactions` — global history

### 5. Dashboard Summary
- `GET /api/products/dashboard/summary` — total products, low stock count, alerts

---

## Running Locally

```bash
# Clone and run
./mvnw spring-boot:run

# Swagger UI
http://localhost:8080/swagger-ui.html

# H2 Console (in-memory DB browser)
http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:inventorydb  |  User: sa  |  Password: (empty)
```

---

## Sample API Calls

```bash
# Get all products
GET http://localhost:8080/api/products

# Get low stock alerts
GET http://localhost:8080/api/products/low-stock

# Add stock to product ID 1
POST http://localhost:8080/api/products/1/stock/adjust
{
  "quantity": 10,
  "type": "STOCK_IN",
  "notes": "Restocked from supplier"
}

# Remove stock
POST http://localhost:8080/api/products/1/stock/adjust
{
  "quantity": -5,
  "type": "STOCK_OUT",
  "notes": "Sold to customer"
}
```

---

## Interview Talking Points

| Topic | How This Project Shows It |
|-------|--------------------------|
| OOP | Entity inheritance, encapsulation, `isLowStock()` business method |
| Spring DI | `@RequiredArgsConstructor` constructor injection throughout |
| JPA Relationships | ManyToOne, OneToOne, cascades, lazy/eager loading |
| Transaction Management | `@Transactional` on all write operations in Service |
| Exception Handling | `@RestControllerAdvice` + custom exceptions |
| Clean Architecture | Controller → Service → Repository separation |
| DTO Pattern | `ProductRequestDTO` separates API contract from JPA entity |
| Custom JPQL | `findLowStockProducts()` query in repository |
| Testing | Unit tests with Mockito, no Spring context needed |

---

## Switching to MySQL (Production)

1. Comment out H2 dependency in `pom.xml`, uncomment MySQL
2. In `application.properties`, comment H2 block, uncomment MySQL block
3. Update credentials and run — Hibernate auto-creates tables via `ddl-auto=update`
