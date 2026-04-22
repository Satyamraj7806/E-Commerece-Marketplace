import java.sql.*;
import java.util.*;

/**
 * Cart Service - Manages shopping cart operations
 */
public class CartService {
    
    /**
     * Add item to cart
     */
    public static Map<String, Object> addToCart(int userId, int productId, int quantity) {
        Map<String, Object> response = new HashMap<>();
        
        if (quantity <= 0) {
            response.put("success", false);
            response.put("message", "Quantity must be greater than 0");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Check if product exists and has sufficient stock
            String productCheckQuery = "SELECT stock_quantity FROM products WHERE product_id = ?";
            PreparedStatement productCheckStmt = conn.prepareStatement(productCheckQuery);
            productCheckStmt.setInt(1, productId);
            ResultSet productRs = productCheckStmt.executeQuery();
            
            if (!productRs.next()) {
                response.put("success", false);
                response.put("message", "Product not found");
                DBConnection.closeResultSet(productRs);
                DBConnection.closeStatement(productCheckStmt);
                return response;
            }
            
            int stockQuantity = productRs.getInt("stock_quantity");
            if (stockQuantity < quantity) {
                response.put("success", false);
                response.put("message", "Insufficient stock. Available: " + stockQuantity);
                DBConnection.closeResultSet(productRs);
                DBConnection.closeStatement(productCheckStmt);
                return response;
            }
            
            DBConnection.closeResultSet(productRs);
            DBConnection.closeStatement(productCheckStmt);
            
            // Check if item already in cart
            String checkCartQuery = "SELECT cart_id, quantity FROM shopping_cart WHERE user_id = ? AND product_id = ?";
            PreparedStatement checkCartStmt = conn.prepareStatement(checkCartQuery);
            checkCartStmt.setInt(1, userId);
            checkCartStmt.setInt(2, productId);
            ResultSet cartRs = checkCartStmt.executeQuery();
            
            if (cartRs.next()) {
                // Update quantity
                int currentQuantity = cartRs.getInt("quantity");
                int cartId = cartRs.getInt("cart_id");
                
                if (currentQuantity + quantity > stockQuantity) {
                    response.put("success", false);
                    response.put("message", "Cannot add more items. Insufficient stock");
                    DBConnection.closeResultSet(cartRs);
                    DBConnection.closeStatement(checkCartStmt);
                    return response;
                }
                
                String updateQuery = "UPDATE shopping_cart SET quantity = ? WHERE cart_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setInt(1, currentQuantity + quantity);
                updateStmt.setInt(2, cartId);
                updateStmt.executeUpdate();
                DBConnection.closeStatement(updateStmt);
                
                response.put("success", true);
                response.put("message", "Cart item quantity updated");
            } else {
                // Insert new item
                String insertQuery = "INSERT INTO shopping_cart (user_id, product_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, productId);
                insertStmt.setInt(3, quantity);
                insertStmt.executeUpdate();
                DBConnection.closeStatement(insertStmt);
                
                response.put("success", true);
                response.put("message", "Item added to cart");
            }
            
            DBConnection.closeResultSet(cartRs);
            DBConnection.closeStatement(checkCartStmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Remove item from cart
     */
    public static Map<String, Object> removeFromCart(int userId, int productId) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "DELETE FROM shopping_cart WHERE user_id = ? AND product_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Item removed from cart");
            } else {
                response.put("success", false);
                response.put("message", "Item not found in cart");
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
     * Update cart item quantity
     */
    public static Map<String, Object> updateCartQuantity(int userId, int productId, int newQuantity) {
        Map<String, Object> response = new HashMap<>();
        
        if (newQuantity <= 0) {
            response.put("success", false);
            response.put("message", "Quantity must be greater than 0");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Check stock
            String stockQuery = "SELECT stock_quantity FROM products WHERE product_id = ?";
            PreparedStatement stockStmt = conn.prepareStatement(stockQuery);
            stockStmt.setInt(1, productId);
            ResultSet stockRs = stockStmt.executeQuery();
            
            if (!stockRs.next() || stockRs.getInt("stock_quantity") < newQuantity) {
                response.put("success", false);
                response.put("message", "Insufficient stock");
                DBConnection.closeResultSet(stockRs);
                DBConnection.closeStatement(stockStmt);
                return response;
            }
            
            DBConnection.closeResultSet(stockRs);
            DBConnection.closeStatement(stockStmt);
            
            String query = "UPDATE shopping_cart SET quantity = ? WHERE user_id = ? AND product_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, userId);
            stmt.setInt(3, productId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Cart updated");
            } else {
                response.put("success", false);
                response.put("message", "Item not found in cart");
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
     * Get user's cart
     */
    public static Map<String, Object> getCart(int userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("cart_items", new ArrayList<Map<String, Object>>());
        response.put("total_price", 0.0);
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT sc.cart_id, sc.product_id, sc.quantity, p.product_name, p.price " +
                          "FROM shopping_cart sc " +
                          "JOIN products p ON sc.product_id = p.product_id " +
                          "WHERE sc.user_id = ? " +
                          "ORDER BY sc.added_at DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            List<Map<String, Object>> cartItems = new ArrayList<>();
            double totalPrice = 0.0;
            
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double itemTotal = quantity * price;
                
                item.put("cart_id", rs.getInt("cart_id"));
                item.put("product_id", rs.getInt("product_id"));
                item.put("product_name", rs.getString("product_name"));
                item.put("quantity", quantity);
                item.put("price", price);
                item.put("item_total", itemTotal);
                
                cartItems.add(item);
                totalPrice += itemTotal;
            }
            
            response.put("success", true);
            response.put("cart_items", cartItems);
            response.put("total_price", totalPrice);
            response.put("count", cartItems.size());
            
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
     * Clear user's cart
     */
    public static Map<String, Object> clearCart(int userId) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "DELETE FROM shopping_cart WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            
            response.put("success", true);
            response.put("message", "Cart cleared");
            response.put("items_removed", affectedRows);
            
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
