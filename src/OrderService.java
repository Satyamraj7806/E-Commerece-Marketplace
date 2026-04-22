import java.sql.*;
import java.util.*;

/**
 * Order Service - Manages order creation, retrieval, and order history
 */
public class OrderService {
    
    /**
     * Place order from cart
     */
    public static Map<String, Object> placeOrder(int userId, String shippingAddress) {
        Map<String, Object> response = new HashMap<>();
        
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Shipping address is required");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // Get cart items
            String cartQuery = "SELECT sc.product_id, sc.quantity, p.price, p.seller_id " +
                              "FROM shopping_cart sc " +
                              "JOIN products p ON sc.product_id = p.product_id " +
                              "WHERE sc.user_id = ?";
            
            PreparedStatement cartStmt = conn.prepareStatement(cartQuery);
            cartStmt.setInt(1, userId);
            ResultSet cartRs = cartStmt.executeQuery();
            
            List<Map<String, Object>> cartItems = new ArrayList<>();
            double totalAmount = 0.0;
            
            while (cartRs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("product_id", cartRs.getInt("product_id"));
                item.put("quantity", cartRs.getInt("quantity"));
                item.put("price", cartRs.getDouble("price"));
                item.put("seller_id", cartRs.getInt("seller_id"));
                
                double itemTotal = cartRs.getInt("quantity") * cartRs.getDouble("price");
                item.put("item_total", itemTotal);
                
                cartItems.add(item);
                totalAmount += itemTotal;
            }
            
            if (cartItems.isEmpty()) {
                response.put("success", false);
                response.put("message", "Cart is empty");
                conn.rollback();
                conn.setAutoCommit(true);
                DBConnection.closeResultSet(cartRs);
                DBConnection.closeStatement(cartStmt);
                DBConnection.closeConnection(conn);
                return response;
            }
            
            DBConnection.closeResultSet(cartRs);
            DBConnection.closeStatement(cartStmt);
            
            // Create order
            String orderQuery = "INSERT INTO orders (user_id, total_amount, shipping_address, order_status) VALUES (?, ?, ?, 'PENDING')";
            PreparedStatement orderStmt = conn.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, userId);
            orderStmt.setDouble(2, totalAmount);
            orderStmt.setString(3, shippingAddress);
            
            int affectedRows = orderStmt.executeUpdate();
            
            if (affectedRows == 0) {
                response.put("success", false);
                response.put("message", "Failed to create order");
                conn.rollback();
                conn.setAutoCommit(true);
                DBConnection.closeStatement(orderStmt);
                DBConnection.closeConnection(conn);
                return response;
            }
            
            ResultSet generatedKeys = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            }
            
            DBConnection.closeStatement(orderStmt);
            
            // Add order items
            String orderItemQuery = "INSERT INTO order_items (order_id, product_id, seller_id, quantity, unit_price, item_total) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement orderItemStmt = conn.prepareStatement(orderItemQuery);
            
            for (Map<String, Object> item : cartItems) {
                int productId = (int) item.get("product_id");
                int quantity = (int) item.get("quantity");
                double price = (double) item.get("price");
                int sellerId = (int) item.get("seller_id");
                double itemTotal = (double) item.get("item_total");
                
                orderItemStmt.setInt(1, orderId);
                orderItemStmt.setInt(2, productId);
                orderItemStmt.setInt(3, sellerId);
                orderItemStmt.setInt(4, quantity);
                orderItemStmt.setDouble(5, price);
                orderItemStmt.setDouble(6, itemTotal);
                
                orderItemStmt.executeUpdate();
                
                // Update product stock
                String updateStockQuery = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
                PreparedStatement updateStockStmt = conn.prepareStatement(updateStockQuery);
                updateStockStmt.setInt(1, quantity);
                updateStockStmt.setInt(2, productId);
                updateStockStmt.executeUpdate();
                DBConnection.closeStatement(updateStockStmt);
            }
            
            DBConnection.closeStatement(orderItemStmt);
            
            // Clear cart
            String clearCartQuery = "DELETE FROM shopping_cart WHERE user_id = ?";
            PreparedStatement clearCartStmt = conn.prepareStatement(clearCartQuery);
            clearCartStmt.setInt(1, userId);
            clearCartStmt.executeUpdate();
            DBConnection.closeStatement(clearCartStmt);
            
            conn.commit();
            conn.setAutoCommit(true);
            
            response.put("success", true);
            response.put("message", "Order placed successfully");
            response.put("order_id", orderId);
            response.put("total_amount", totalAmount);
            
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                }
            } catch (SQLException rollbackEx) {
                System.err.println("Rollback failed: " + rollbackEx.getMessage());
            }
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Get user's order history
     */
    public static Map<String, Object> getOrderHistory(int userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("orders", new ArrayList<Map<String, Object>>());
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT order_id, total_amount, order_status, shipping_address, created_at " +
                          "FROM orders " +
                          "WHERE user_id = ? " +
                          "ORDER BY created_at DESC";
            
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            List<Map<String, Object>> orders = new ArrayList<>();
            
            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                order.put("order_id", rs.getInt("order_id"));
                order.put("total_amount", rs.getDouble("total_amount"));
                order.put("order_status", rs.getString("order_status"));
                order.put("shipping_address", rs.getString("shipping_address"));
                order.put("created_at", rs.getTimestamp("created_at").toString());
                
                orders.add(order);
            }
            
            response.put("success", true);
            response.put("orders", orders);
            response.put("count", orders.size());
            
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
     * Get order details with items
     */
    public static Map<String, Object> getOrderDetails(int orderId, int userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("order_items", new ArrayList<Map<String, Object>>());
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Get order details
            String orderQuery = "SELECT order_id, user_id, total_amount, order_status, shipping_address, created_at " +
                               "FROM orders " +
                               "WHERE order_id = ? AND user_id = ?";
            
            PreparedStatement orderStmt = conn.prepareStatement(orderQuery);
            orderStmt.setInt(1, orderId);
            orderStmt.setInt(2, userId);
            
            ResultSet orderRs = orderStmt.executeQuery();
            
            if (!orderRs.next()) {
                response.put("success", false);
                response.put("message", "Order not found");
                DBConnection.closeResultSet(orderRs);
                DBConnection.closeStatement(orderStmt);
                DBConnection.closeConnection(conn);
                return response;
            }
            
            response.put("order_id", orderRs.getInt("order_id"));
            response.put("total_amount", orderRs.getDouble("total_amount"));
            response.put("order_status", orderRs.getString("order_status"));
            response.put("shipping_address", orderRs.getString("shipping_address"));
            response.put("created_at", orderRs.getTimestamp("created_at").toString());
            
            DBConnection.closeResultSet(orderRs);
            DBConnection.closeStatement(orderStmt);
            
            // Get order items
            String itemsQuery = "SELECT oi.product_id, p.product_name, oi.quantity, oi.unit_price, oi.item_total, u.full_name as seller_name " +
                               "FROM order_items oi " +
                               "JOIN products p ON oi.product_id = p.product_id " +
                               "JOIN users u ON oi.seller_id = u.user_id " +
                               "WHERE oi.order_id = ?";
            
            PreparedStatement itemsStmt = conn.prepareStatement(itemsQuery);
            itemsStmt.setInt(1, orderId);
            
            ResultSet itemsRs = itemsStmt.executeQuery();
            List<Map<String, Object>> orderItems = new ArrayList<>();
            
            while (itemsRs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("product_id", itemsRs.getInt("product_id"));
                item.put("product_name", itemsRs.getString("product_name"));
                item.put("quantity", itemsRs.getInt("quantity"));
                item.put("unit_price", itemsRs.getDouble("unit_price"));
                item.put("item_total", itemsRs.getDouble("item_total"));
                item.put("seller_name", itemsRs.getString("seller_name"));
                
                orderItems.add(item);
            }
            
            response.put("success", true);
            response.put("order_items", orderItems);
            
            DBConnection.closeResultSet(itemsRs);
            DBConnection.closeStatement(itemsStmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * Update order status (Admin/Seller only)
     */
    public static Map<String, Object> updateOrderStatus(int orderId, String newStatus) {
        Map<String, Object> response = new HashMap<>();
        
        List<String> validStatuses = Arrays.asList("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(newStatus)) {
            response.put("success", false);
            response.put("message", "Invalid order status");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "UPDATE orders SET order_status = ? WHERE order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Order status updated");
            } else {
                response.put("success", false);
                response.put("message", "Order not found");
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
}
