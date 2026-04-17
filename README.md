# 📦 Inventory Management System

A full-stack Inventory Management System built using **Spring Boot, JPA, and H2 Database**, with a simple and responsive frontend using **HTML, CSS, and JavaScript**.

---

## 🚀 Features

* 📊 Add, view, and delete products
* 🧾 Product details: Name, SKU, Price, Quantity
* ⚡ Real-time updates without page reload
* 🧠 Backend validation using DTOs
* 🗄️ In-memory database (H2) for fast development
* 🔗 RESTful APIs
* 🎨 Clean admin dashboard UI

---

## 🛠️ Tech Stack

### Backend

* Java 17
* Spring Boot
* Spring Data JPA
* Hibernate
* H2 Database

### Frontend

* HTML
* CSS
* JavaScript (Fetch API)

### Tools

* Maven
* Eclipse IDE
* Git & GitHub

---

## 📁 Project Structure

```
inventory-management
│
├── src/main/java/com/inventory
│   ├── controller
│   ├── service
│   ├── repository
│   ├── model
│   ├── dto
│   ├── config
│   └── exception
│
├── src/main/resources
│   ├── static
│   │   ├── index.html
│   │   ├── script.js
│   │   └── style.css
│   └── application.properties
│
├── pom.xml
└── README.md
```

---

## ⚙️ Setup & Run Locally

### 1️⃣ Clone the repository

```
git clone https://github.com/your-username/inventory-management.git
cd inventory-management
```

### 2️⃣ Run the application

```
mvn spring-boot:run
```

### 3️⃣ Open in browser

```
http://localhost:8080/index.html
```

---

## 🔌 API Endpoints

| Method | Endpoint             | Description      |
| ------ | -------------------- | ---------------- |
| GET    | `/api/products`      | Get all products |
| POST   | `/api/products`      | Add new product  |
| DELETE | `/api/products/{id}` | Delete product   |

---

## 🧪 Sample Request (POST)

```
POST /api/products
```

```json
{
  "name": "Laptop",
  "sku": "SKU-001",
  "price": 50000,
  "quantity": 10
}
```

---

## 📌 Notes

* Uses **H2 in-memory database**, so data resets after restart
* For production, switch to MySQL or PostgreSQL
* Ensure backend is running before using frontend

---

## 🌐 Deployment

* Backend deployed on Render
* Frontend served via Spring Boot static resources

---

## 📈 Future Improvements

* 🔐 Authentication & Authorization
* 📊 Dashboard analytics (charts)
* 🛒 Category & Supplier management
* 🗄️ MySQL/PostgreSQL integration
* ✏️ Edit/Update product feature

---

## 👨‍💻 Author

**Utkarsh Raj**

* Java Backend & Full Stack Developer

---
