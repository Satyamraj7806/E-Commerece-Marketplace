import java.sql.*;
import java.util.*;

/**
 * Product Service - Handles product CRUD operations and search functionality
 */
public class ProductService {
    
    /**
     * Add new product (Seller only)
     */
    public static Map<String, Object> addProduct(int sellerId, int categoryId, String productName, 
                                                    String description, double price, int stockQuantity) {
        Map<String, Object> response = new HashMap<>();
        
        // Validation
        if (productName == null || productName.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Product name is required");
            return response;
        }
        
        if (price <= 0) {
            response.put("success", false);
            response.put("message", "Price must be greater than 0");
            return response;
        }
        
        if (stockQuantity < 0) {
            response.put("success", false);
            response.put("message", "Stock quantity cannot be negative");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, sellerId);
            stmt.setInt(2, categoryId);
            stmt.setString(3, productName);
            stmt.setString(4, description);
            stmt.setDouble(5, price);
            stmt.setInt(6, stockQuantity);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int productId = generatedKeys.getInt(1);
                    response.put("success", true);
                    response.put("message", "Product added successfully");
                    response.put("product_id", productId);
                }
            } else {
                response.put("success", false);
                response.put("message", "Failed to add product");
            }
            
            DBConnection.closeStatement(stmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Update product details (Seller only)
     */
    public static Map<String, Object> updateProduct(int productId, int sellerId, String productName, 
                                                      String description, double price, int stockQuantity) {
        Map<String, Object> response = new HashMap<>();
        
        if (price <= 0) {
            response.put("success", false);
            response.put("message", "Price must be greater than 0");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Verify seller owns the product
            String verifyQuery = "SELECT product_id FROM products WHERE product_id = ? AND seller_id = ?";
            PreparedStatement verifyStmt = conn.prepareStatement(verifyQuery);
            verifyStmt.setInt(1, productId);
            verifyStmt.setInt(2, sellerId);
            ResultSet verifyRs = verifyStmt.executeQuery();
            
            if (!verifyRs.next()) {
                response.put("success", false);
                response.put("message", "You don't have permission to update this product");
                DBConnection.closeResultSet(verifyRs);
                DBConnection.closeStatement(verifyStmt);
                return response;
            }
            
            DBConnection.closeResultSet(verifyRs);
            DBConnection.closeStatement(verifyStmt);
            
            // Update product
            String updateQuery = "UPDATE products SET product_name = ?, description = ?, price = ?, stock_quantity = ? WHERE product_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setString(1, productName);
            updateStmt.setString(2, description);
            updateStmt.setDouble(3, price);
            updateStmt.setInt(4, stockQuantity);
            updateStmt.setInt(5, productId);
            
            int affectedRows = updateStmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Product updated successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to update product");
            }
            
            DBConnection.closeStatement(updateStmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Delete product (Seller only)
     */
    public static Map<String, Object> deleteProduct(int productId, int sellerId) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Verify seller owns the product
            String verifyQuery = "SELECT product_id FROM products WHERE product_id = ? AND seller_id = ?";
            PreparedStatement verifyStmt = conn.prepareStatement(verifyQuery);
            verifyStmt.setInt(1, productId);
            verifyStmt.setInt(2, sellerId);
            ResultSet verifyRs = verifyStmt.executeQuery();
            
            if (!verifyRs.next()) {
                response.put("success", false);
                response.put("message", "You don't have permission to delete this product");
                DBConnection.closeResultSet(verifyRs);
                DBConnection.closeStatement(verifyStmt);
                return response;
            }
            
            DBConnection.closeResultSet(verifyRs);
            DBConnection.closeStatement(verifyStmt);
            
            // Delete product
            String deleteQuery = "DELETE FROM products WHERE product_id = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
            deleteStmt.setInt(1, productId);
            
            int affectedRows = deleteStmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Product deleted successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete product");
            }
            
            DBConnection.closeStatement(deleteStmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Get all available products with pagination
     */
    public static Map<String, Object> getAllProducts(int page, int pageSize) {
        Map<String, Object> response = new HashMap<>();
        response.put("products", new ArrayList<Map<String, Object>>());
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            int offset = (page - 1) * pageSize;
            String query = "SELECT p.product_id, p.product_name, p.description, p.price, p.stock_quantity, " +
                          "p.is_available, c.category_name, u.full_name as seller_name " +
                          "FROM products p " +
                          "JOIN categories c ON p.category_id = c.category_id " +
                          "JOIN users u ON p.seller_id = u.user_id " +
                          "WHERE p.is_available = TRUE AND p.stock_quantity > 0 " +
                          "ORDER BY p.created_at DESC LIMIT ? OFFSET ?";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, pageSize);
            stmt.setInt(2, offset);
            
            ResultSet rs = stmt.executeQuery();
            List<Map<String, Object>> products = new ArrayList<>();
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("product_id", rs.getInt("product_id"));
                product.put("product_name", rs.getString("product_name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getDouble("price"));
                product.put("stock_quantity", rs.getInt("stock_quantity"));
                product.put("category_name", rs.getString("category_name"));
                product.put("seller_name", rs.getString("seller_name"));
                products.add(product);
            }
            
            response.put("success", true);
            response.put("products", products);
            response.put("count", products.size());
            
            DBConnection.closeResultSet(rs);
            DBConnection.closeStatement(stmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Search products by name and category
     */
    public static Map<String, Object> searchProducts(String searchTerm, String category) {
        Map<String, Object> response = new HashMap<>();
        response.put("products", new ArrayList<Map<String, Object>>());
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            StringBuilder query = new StringBuilder(
                "SELECT p.product_id, p.product_name, p.description, p.price, p.stock_quantity, " +
                "c.category_name, u.full_name as seller_name " +
                "FROM products p " +
                "JOIN categories c ON p.category_id = c.category_id " +
                "JOIN users u ON p.seller_id = u.user_id " +
                "WHERE p.is_available = TRUE AND p.stock_quantity > 0"
            );
            
            List<Object> params = new ArrayList<>();
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                query.append(" AND (p.product_name LIKE ? OR p.description LIKE ?)");
                params.add("%" + searchTerm + "%");
                params.add("%" + searchTerm + "%");
            }
            
            if (category != null && !category.trim().isEmpty()) {
                query.append(" AND c.category_name = ?");
                params.add(category);
            }
            
            query.append(" ORDER BY p.created_at DESC");
            
            PreparedStatement stmt = conn.prepareStatement(query.toString());
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            List<Map<String, Object>> products = new ArrayList<>();
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("product_id", rs.getInt("product_id"));
                product.put("product_name", rs.getString("product_name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getDouble("price"));
                product.put("stock_quantity", rs.getInt("stock_quantity"));
                product.put("category_name", rs.getString("category_name"));
                product.put("seller_name", rs.getString("seller_name"));
                products.add(product);
            }
            
            response.put("success", true);
            response.put("products", products);
            response.put("count", products.size());
            
            DBConnection.closeResultSet(rs);
            DBConnection.closeStatement(stmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Get seller's products
     */
    public static Map<String, Object> getSellerProducts(int sellerId) {
        Map<String, Object> response = new HashMap<>();
        response.put("products", new ArrayList<Map<String, Object>>());
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT p.product_id, p.product_name, p.description, p.price, p.stock_quantity, " +
                          "p.is_available, c.category_name " +
                          "FROM products p " +
                          "JOIN categories c ON p.category_id = c.category_id " +
                          "WHERE p.seller_id = ? " +
                          "ORDER BY p.created_at DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, sellerId);
            
            ResultSet rs = stmt.executeQuery();
            List<Map<String, Object>> products = new ArrayList<>();
            
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("product_id", rs.getInt("product_id"));
                product.put("product_name", rs.getString("product_name"));
                product.put("description", rs.getString("description"));
                product.put("price", rs.getDouble("price"));
                product.put("stock_quantity", rs.getInt("stock_quantity"));
                product.put("is_available", rs.getBoolean("is_available"));
                product.put("category_name", rs.getString("category_name"));
                products.add(product);
            }
            
            response.put("success", true);
            response.put("products", products);
            
            DBConnection.closeResultSet(rs);
            DBConnection.closeStatement(stmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Get single product details
     */
    public static Map<String, Object> getProductById(int productId) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT p.product_id, p.product_name, p.description, p.price, p.stock_quantity, " +
                          "c.category_name, u.full_name as seller_name, u.user_id as seller_id " +
                          "FROM products p " +
                          "JOIN categories c ON p.category_id = c.category_id " +
                          "JOIN users u ON p.seller_id = u.user_id " +
                          "WHERE p.product_id = ?";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, productId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                response.put("success", true);
                response.put("product_id", rs.getInt("product_id"));
                response.put("product_name", rs.getString("product_name"));
                response.put("description", rs.getString("description"));
                response.put("price", rs.getDouble("price"));
                response.put("stock_quantity", rs.getInt("stock_quantity"));
                response.put("category_name", rs.getString("category_name"));
                response.put("seller_name", rs.getString("seller_name"));
                response.put("seller_id", rs.getInt("seller_id"));
            } else {
                response.put("success", false);
                response.put("message", "Product not found");
            }
            
            DBConnection.closeResultSet(rs);
            DBConnection.closeStatement(stmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
}
