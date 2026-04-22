import java.sql.*;
import java.util.*;
import java.io.*;
import java.net.InetSocketAddress;
import com.sun.net.httpserver.*;
import java.nio.charset.StandardCharsets;

/**
 * E-Commerce Marketplace Main Entry Point
 * Initializes database and starts the web server
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("\n===============================================");
        System.out.println("  E-COMMERCE MARKETPLACE SYSTEM");
        System.out.println("  Starting Application...");
        System.out.println("===============================================\n");
        
        // Test database connection
        System.out.println("[1/3] Testing Database Connection...");
        if (!DBConnection.testConnection()) {
            System.err.println("ERROR: Cannot connect to database!");
            System.err.println("Make sure MySQL is running and database is created.");
            System.err.println("Run: mysql -u root < database_schema.sql");
            System.exit(1);
        }
        System.out.println("✓ Database connection successful!\n");
        
        // Display Database Schema Info
        System.out.println("[2/3] Database Schema Configured");
        System.out.println("  Tables: Users | Products | Orders | Order_Items | Categories | Shopping_Cart");
        System.out.println("  Status: Ready\n");
        
        // Start the web server
        System.out.println("[3/3] Starting Web Server...");
        WebController controller = new WebController();
        controller.start();
        
        System.out.println("\n===============================================");
        System.out.println("  ✓ APPLICATION STARTED SUCCESSFULLY");
        System.out.println("===============================================");
        System.out.println("\n  Access the application at:");
        System.out.println("  → http://localhost:8080/\n");
        System.out.println("  API Endpoints Available:");
        System.out.println("  → User: /api/register, /api/login, /api/profile");
        System.out.println("  → Products: /api/products, /api/products/search");
        System.out.println("  → Seller: /api/seller/products");
        System.out.println("  → Cart: /api/cart, /api/cart/add, /api/cart/remove");
        System.out.println("  → Orders: /api/orders, /api/orders/place");
        System.out.println("  → Chatbot: /api/chatbot\n");
        System.out.println("  Sample Login Credentials (from seed data):");
        System.out.println("  → Customer: john_customer / pass123");
        System.out.println("  → Seller: seller_amit / seller123");
        System.out.println("\n===============================================\n");
        System.out.println("   - GET  http://localhost:8080/api/products  (API - All Products)");
        System.out.println("   - POST http://localhost:8080/api/products  (API - Add Product)");
        System.out.println("   - POST http://localhost:8080/api/orders    (API - Create Order)");
        System.out.println("   - GET  http://localhost:8080/api/orders/{sessionId} (API - Session Orders)");
        System.out.println();
        System.out.println("⚙️  Database Status: " + (DBConnection.isDatabaseAvailable() ? "✅ Connected" : "⚠️  Not Connected (Using Mock Data)"));
        System.out.println();
        System.out.println("Press Ctrl+C to stop the server");
        
        // Keep the application running
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            System.err.println("Application interrupted: " + e.getMessage());
            controller.stop();
        }
    }
}
