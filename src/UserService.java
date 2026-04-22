import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * User Service - Handles user registration, login, and profile management
 */
public class UserService {
    
    /**
     * Register a new user (Customer or Seller)
     */
    public static Map<String, Object> registerUser(String username, String email, String password, 
                                                     String fullName, String userRole, String phoneNumber, String address) {
        Map<String, Object> response = new HashMap<>();
        
        // Input validation
        if (username == null || username.trim().isEmpty() || 
            email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "All fields are required");
            return response;
        }
        
        if (!email.contains("@")) {
            response.put("success", false);
            response.put("message", "Invalid email format");
            return response;
        }
        
        if (password.length() < 6) {
            response.put("success", false);
            response.put("message", "Password must be at least 6 characters");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Check if user already exists
            String checkQuery = "SELECT user_id FROM users WHERE username = ? OR email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            checkStmt.setString(2, email);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                response.put("success", false);
                response.put("message", "Username or email already exists");
                DBConnection.closeResultSet(rs);
                DBConnection.closeStatement(checkStmt);
                return response;
            }
            DBConnection.closeResultSet(rs);
            DBConnection.closeStatement(checkStmt);
            
            // Insert new user
            String insertQuery = "INSERT INTO users (username, email, password_hash, full_name, user_role, phone_number, address) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, username);
            insertStmt.setString(2, email);
            insertStmt.setString(3, password); // In production, use bcrypt or SHA256
            insertStmt.setString(4, fullName);
            insertStmt.setString(5, userRole);
            insertStmt.setString(6, phoneNumber);
            insertStmt.setString(7, address);
            
            int affectedRows = insertStmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);
                    response.put("success", true);
                    response.put("message", "User registered successfully");
                    response.put("user_id", userId);
                }
            } else {
                response.put("success", false);
                response.put("message", "Failed to register user");
            }
            DBConnection.closeStatement(insertStmt);
            
        } catch (SQLException e) {
            response.put("success", false);
            response.put("message", "Database error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        return response;
    }
    
    /**
     * User login with credentials
     */
    public static Map<String, Object> loginUser(String username, String password) {
        Map<String, Object> response = new HashMap<>();
        
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Username and password are required");
            return response;
        }
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT user_id, full_name, email, user_role, is_active FROM users WHERE username = ? AND password_hash = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                boolean isActive = rs.getBoolean("is_active");
                if (!isActive) {
                    response.put("success", false);
                    response.put("message", "Your account is inactive");
                } else {
                    response.put("success", true);
                    response.put("message", "Login successful");
                    response.put("user_id", rs.getInt("user_id"));
                    response.put("full_name", rs.getString("full_name"));
                    response.put("email", rs.getString("email"));
                    response.put("user_role", rs.getString("user_role"));
                }
            } else {
                response.put("success", false);
                response.put("message", "Invalid username or password");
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
    
    /**
     * Get user details by ID
     */
    public static Map<String, Object> getUserById(int userId) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "SELECT user_id, username, email, full_name, user_role, phone_number, address, is_active, created_at FROM users WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                response.put("success", true);
                response.put("user_id", rs.getInt("user_id"));
                response.put("username", rs.getString("username"));
                response.put("email", rs.getString("email"));
                response.put("full_name", rs.getString("full_name"));
                response.put("user_role", rs.getString("user_role"));
                response.put("phone_number", rs.getString("phone_number"));
                response.put("address", rs.getString("address"));
                response.put("is_active", rs.getBoolean("is_active"));
            } else {
                response.put("success", false);
                response.put("message", "User not found");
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
    
    /**
     * Update user profile
     */
    public static Map<String, Object> updateUserProfile(int userId, String fullName, String phoneNumber, String address) {
        Map<String, Object> response = new HashMap<>();
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            String query = "UPDATE users SET full_name = ?, phone_number = ?, address = ? WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, fullName);
            stmt.setString(2, phoneNumber);
            stmt.setString(3, address);
            stmt.setInt(4, userId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                response.put("success", true);
                response.put("message", "Profile updated successfully");
            } else {
                response.put("success", false);
                response.put("message", "Failed to update profile");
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
