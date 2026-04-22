#  E-Commerce Marketplace System

> A **Complete, Production-Ready** E-Commerce Platform with Java Backend, MySQL Database, and Modern Web UI

---

##  Table of Contents
- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Quick Start](#quick-start)
- [API Documentation](#api-documentation)
- [Database Schema](#database-schema)
- [Project Structure](#project-structure)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)

---

## Overview

This is a **fully-functional E-commerce Marketplace** demonstrating:
-  **Advanced DBMS Concepts**: Normalization, relationships, transactions
-  **3-Tier Architecture**: Clean separation of concerns
-  **Core Java + JDBC**: No frameworks, pure Java implementation
-  **Role-Based Access**: Customers and Sellers with different features
-  **Rule-Based AI Chatbot**: Intelligent customer support
-  **Production-Ready Code**: Proper error handling, validation, security

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript |
| **Backend** | Java 11+, JDBC |
| **Database** | MySQL 5.7+ |
| **Server** | Java HttpServer (JDK built-in) |
| **JSON** | org.json library |

---

##  Key Features

### 👥 User Management
- User registration with role selection (Customer/Seller)
- Secure login/logout system
- Profile management
- Role-based access control

### 🛒 Product Management
**For Sellers:**
- Add/Update/Delete products
- Manage inventory and pricing
- View seller dashboard
- Track product sales

**For Customers:**
- Browse all products
- Search by name or keyword
- Filter by category
- View product details
- Add to cart

### 🛍 Shopping Features
- Add items to shopping cart
- Update quantities
- Remove items
- View cart total
- Session-based cart persistence

### 📦 Order Management
- Place orders from cart
- View order history
- Track order status (PENDING → DELIVERED)
- Order details with items and seller info
- Automatic stock deduction

### 💬 AI-Powered Chatbot
- Natural language query processing
- Predefined responses for common questions
- Role-aware assistance
- Integration with backend services

### 🔍 Advanced Search
- Full-text search on product names
- Category filtering
- SQL-optimized queries
- Pagination support

---

##  Quick Start

### Prerequisites
```bash
# Install Java 11+
java -version

# Install MySQL
mysql --version
```

### Installation Steps

**1. Clone/Setup Project**
```bash
cd /path/to/ecommerce-project
```

**2. Setup Database**
```bash
# Create database and tables
mysql -u root -p < database_schema.sql

# Verify
mysql -u root -p ecommerce_db -e "SHOW TABLES;"
```

**3. Configure Database Connection**
Edit `src/DBConnection.java`:
```java
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_password";
```

**4. Download Libraries**
Place in `lib/` folder:
- `mysql-connector-java-8.0.33.jar` - MySQL JDBC driver
- `json-20210307.jar` - JSON library

**5. Compile & Run**
```bash
chmod +x build.sh run.sh
./build.sh      # Compile
./run.sh        # Start application
```

**6. Access Application**
Open browser: `http://localhost:8080/`

---

##  Demo Credentials

### Customer Account
```
Username: john_customer
Password: pass123
Email: john@example.com
```

### Seller Account
```
Username: seller_amit
Password: seller123
Email: amit@seller.com
```

---

## API Endpoints

### Authentication
```
POST   /api/register          Create new account
POST   /api/login             User login
GET    /api/profile           Get user profile
PUT    /api/profile           Update profile
```

### Products
```
GET    /api/products          List all products (paginated)
GET    /api/products/search   Search products (q=term&category=cat)
GET    /api/seller/products   Get seller's products
POST   /api/seller/products   Add new product [Seller]
```

### Shopping Cart
```
GET    /api/cart              Get user's cart
POST   /api/cart/add          Add item to cart
POST   /api/cart/remove       Remove item
POST   /api/cart/update       Update quantity
```

### Orders
```
POST   /api/orders/place      Place order from cart
GET    /api/orders/history    Get order history
GET    /api/orders?id=123     Get order details
```

### Chatbot
```
POST   /api/chatbot           Query the chatbot
```

---

## 🗄 Database Schema

### Entity Relationship Diagram
```
Users (1) ──→ (N) Products
Users (1) ──→ (N) Orders
Users (1) ──→ (N) ShoppingCart
Orders (1) ──→ (N) OrderItems
Products (1) ──→ (N) OrderItems
Categories (1) ──→ (N) Products
```

### Main Tables

#### users
```sql
- user_id (PK, Auto-increment)
- username (UNIQUE)
- email (UNIQUE)
- password_hash
- full_name
- user_role (ENUM: CUSTOMER, SELLER)
- phone_number
- address
- is_active (Boolean)
- created_at, updated_at (Timestamps)
```

#### products
```sql
- product_id (PK)
- seller_id (FK)
- category_id (FK)
- product_name
- description
- price (DECIMAL, > 0)
- stock_quantity (INT, >= 0)
- is_available (Boolean)
- created_at, updated_at
```

#### orders
```sql
- order_id (PK)
- user_id (FK)
- total_amount (DECIMAL)
- order_status (ENUM: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
- shipping_address (TEXT)
- created_at, updated_at
```

#### order_items
```sql
- order_item_id (PK)
- order_id (FK)
- product_id (FK)
- seller_id (FK)
- quantity (INT)
- unit_price (DECIMAL)
- item_total (DECIMAL)
```

### Database Features
-  **Normalization**: 3NF applied
-  **Constraints**: NOT NULL, UNIQUE, CHECK, FOREIGN KEY
-  **Indexes**: On frequently searched columns
-  **Relationships**: 1:N and M:N properly modeled
-  **Transactions**: ACID-compliant order processing

---

##  Project Structure

```
ecommerce-project/
│
├── src/                              # Java Source Code
│   ├── DBConnection.java             # Database connectivity
│   ├── UserService.java              # User registration/login
│   ├── ProductService.java           # Product CRUD operations
│   ├── CartService.java              # Shopping cart logic
│   ├── OrderService.java             # Order processing
│   ├── Chatbot.java                  # AI chatbot engine
│   ├── WebController.java            # HTTP routing
│   └── Main.java                     # Application entry point
│
├── resources/
│   ├── templates/
│   │   └── index.html                # Main UI page
│   └── static/
│       ├── style.css                 # Responsive styling
│       └── script.js                 # Frontend logic
│
├── bin/                              # Compiled classes (auto-generated)
├── lib/                              # Third-party libraries
│   ├── mysql-connector-java-8.0.33.jar
│   └── json-20210307.jar
│
├── database_schema.sql               # Database setup script
├── build.sh                          # Build script
├── run.sh                            # Run script
├── DOCUMENTATION.md                  # Full documentation
└── README.md                         # This file
```

---


**Happy Shopping! **
