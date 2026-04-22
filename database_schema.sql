-- E-Commerce Marketplace Database Schema
-- Normalized to 3NF with proper relationships and constraints

-- Create Database
-- CLEAN RESET (VERY IMPORTANT)
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS shopping_cart;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS categories;

-- Create Database
CREATE DATABASE IF NOT EXISTS ecommerce;
USE ecommerce;

-- 1. Categories Table
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Users Table (Customers and Sellers)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    user_role ENUM('CUSTOMER', 'SELLER') NOT NULL DEFAULT 'CUSTOMER',
    phone_number VARCHAR(20),
    address TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_username (username),
    INDEX idx_role (user_role)
) ENGINE=InnoDB;

-- 3. Products Table
CREATE TABLE products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    seller_id INT NOT NULL,
    category_id INT 
    ,
    product_name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL,
    INDEX idx_seller_id (seller_id),
    INDEX idx_category_id (category_id),
    INDEX idx_product_name (product_name),
    FULLTEXT idx_product_search (product_name, description)
) ENGINE=InnoDB;

-- 4. Shopping Cart Table (Session-based with database persistence)
CREATE TABLE shopping_cart (
    cart_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_product (user_id, product_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB;

-- 5. Orders Table
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL CHECK (total_amount >= 0),
    order_status ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
    shipping_address TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_order_status (order_status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB;

-- 6. Order Items Table (Join table for M:N relationship between Orders and Products)
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    seller_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price > 0),
    item_total DECIMAL(12, 2) NOT NULL CHECK (item_total > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id),
    INDEX idx_seller_id (seller_id)
) ENGINE=InnoDB;

-- Insert Sample Categories
INSERT INTO categories (category_name, description) VALUES
('Electronics', 'Electronic devices and gadgets'),
('Clothing', 'Apparel and fashion items'),
('Books', 'Books and reading materials'),
('Home & Garden', 'Home and garden products'),
('Sports & Outdoors', 'Sports and outdoor equipment');

-- Insert Sample Users (Customers and Sellers)
-- Passwords are plain for demo (use bcrypt/SHA256 in production)
INSERT INTO users (username, email, password_hash, full_name, user_role, phone_number, address) VALUES
('john_customer', 'john@example.com', 'pass123', 'John Doe', 'CUSTOMER', '9876543210', '123 Main St, City'),
('jane_customer', 'jane@example.com', 'pass456', 'Jane Smith', 'CUSTOMER', '9876543211', '456 Oak Ave, City'),
('seller_amit', 'amit@seller.com', 'seller123', 'Amit Kumar', 'SELLER', '9876543212', '789 Market Rd, City'),
('seller_priya', 'priya@seller.com', 'seller456', 'Priya Singh', 'SELLER', '9876543213', '321 Trade St, City');

-- Insert Sample Products
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity) VALUES
(3, 1, 'Wireless Headphones', 'High-quality wireless headphones with noise cancellation', 2999.99, 50),
(3, 1, 'USB-C Cable', 'Durable USB-C charging cable - 2 meters', 499.99, 100),
(4, 2, 'Cotton T-Shirt', 'Comfortable cotton t-shirt available in multiple sizes', 599.99, 75),
(4, 2, 'Blue Denim Jeans', 'Classic blue denim jeans for casual wear', 1499.99, 40),
(3, 3, 'Java Programming Guide', 'Comprehensive guide to Java programming', 799.99, 30),
(4, 4, 'Indoor Plant Pot', 'Decorative ceramic pot for indoor plants', 399.99, 60);
