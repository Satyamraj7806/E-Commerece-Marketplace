import com.sun.net.httpserver.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/**
 * Web Controller - Routes HTTP requests to appropriate services
 * Handles API endpoints for all e-commerce operations
 */
public class WebController {
    private static final int PORT = 8080;
    private HttpServer server;
    private static Map<String, Map<String, Object>> sessions = new HashMap<>();
    
    public WebController() {
        try {
            server = HttpServer.create(new java.net.InetSocketAddress(PORT), 0);
            setupRoutes();
            server.setExecutor(java.util.concurrent.Executors.newFixedThreadPool(20));
            System.out.println("Server started on port " + PORT);
        } catch (IOException e) {
            System.err.println("Error creating HTTP server: " + e.getMessage());
        }
    }

    public void stop() {
    System.out.println("Server stopped");
    }
    
    public void start() {
        server.start();
    }
    
    private void setupRoutes() {
        // User Authentication
        server.createContext("/api/register", this::handleRegister);
        server.createContext("/api/login", this::handleLogin);
        server.createContext("/api/profile", this::handleProfile);
        
        // Products
        server.createContext("/api/products", this::handleProducts);
        server.createContext("/api/products/search", this::handleSearchProducts);
        server.createContext("/api/seller/products", this::handleSellerProducts);
        
        // Shopping Cart
        server.createContext("/api/cart", this::handleCart);
        server.createContext("/api/cart/add", this::handleAddToCart);
        server.createContext("/api/cart/remove", this::handleRemoveFromCart);
        server.createContext("/api/cart/update", this::handleUpdateCart);
        
        // Orders
        server.createContext("/api/orders", this::handleOrders);
        server.createContext("/api/orders/place", this::handlePlaceOrder);
        server.createContext("/api/orders/history", this::handleOrderHistory);
        
        // Chatbot
        server.createContext("/api/chatbot", this::handleChatbot);
        
        // Static files
        server.createContext("/", this::handleStaticFiles);
    }
    
    /**
     * User Registration
     */
    private void handleRegister(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            String username = json.getString("username");
            String email = json.getString("email");
            String password = json.getString("password");
            String fullName = json.getString("full_name");
            String userRole = json.optString("user_role", "CUSTOMER");
            String phone = json.optString("phone", "");
            String address = json.optString("address", "");
            
            Map<String, Object> result = UserService.registerUser(username, email, password, fullName, userRole, phone, address);
            
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, "Invalid request: " + e.getMessage());
        }
    }
    
    /**
     * User Login
     */
    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            String username = json.getString("username");
            String password = json.getString("password");
            
            Map<String, Object> result = UserService.loginUser(username, password);
            
            if ((boolean) result.get("success")) {
                String sessionId = UUID.randomUUID().toString();
                sessions.put(sessionId, result);
                result.put("session_id", sessionId);
            }
            
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, "Invalid request: " + e.getMessage());
        }
    }
    
    /**
     * User Profile
     */
    private void handleProfile(HttpExchange exchange) throws IOException {
        try {
            String sessionId = getSessionId(exchange);
            
            if ("GET".equals(exchange.getRequestMethod())) {
                int userId = getUserIdFromSession(sessionId);
                Map<String, Object> profile = UserService.getUserById(userId);
                sendResponse(exchange, 200, new JSONObject(profile).toString());
            } else if ("PUT".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                JSONObject json = new JSONObject(body);
                
                int userId = getUserIdFromSession(sessionId);
                Map<String, Object> result = UserService.updateUserProfile(userId, 
                    json.getString("full_name"), 
                    json.getString("phone"), 
                    json.getString("address"));
                    
                sendResponse(exchange, 200, new JSONObject(result).toString());
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Products Listing
     */
    private void handleProducts(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String query = exchange.getRequestURI().getQuery();
            int page = 1, pageSize = 12;
            
            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    if (param.startsWith("page=")) page = Integer.parseInt(param.substring(5));
                    if (param.startsWith("limit=")) pageSize = Integer.parseInt(param.substring(6));
                }
            }
            
            Map<String, Object> result = ProductService.getAllProducts(page, pageSize);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }
    
    /**
     * Search Products
     */
    private void handleSearchProducts(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String query = exchange.getRequestURI().getQuery();
            String searchTerm = "";
            String category = "";
            
            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    if (param.startsWith("q=")) searchTerm = java.net.URLDecoder.decode(param.substring(2), "UTF-8");
                    if (param.startsWith("category=")) category = java.net.URLDecoder.decode(param.substring(9), "UTF-8");
                }
            }
            
            Map<String, Object> result = ProductService.searchProducts(searchTerm, category);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 500, e.getMessage());
        }
    }
    
    /**
     * Seller Products Management
     */
    private void handleSellerProducts(HttpExchange exchange) throws IOException {
        try {
            String sessionId = getSessionId(exchange);
            int sellerId = getUserIdFromSession(sessionId);
            
            if ("GET".equals(exchange.getRequestMethod())) {
                Map<String, Object> result = ProductService.getSellerProducts(sellerId);
                sendResponse(exchange, 200, new JSONObject(result).toString());
            } else if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                JSONObject json = new JSONObject(body);
                
                Map<String, Object> result = ProductService.addProduct(sellerId,
                    json.getInt("category_id"),
                    json.getString("product_name"),
                    json.getString("description"),
                    json.getDouble("price"),
                    json.getInt("stock_quantity"));
                    
                sendResponse(exchange, 200, new JSONObject(result).toString());
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Shopping Cart
     */
    private void handleCart(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            int userId = getUserIdFromSession(sessionId);
            
            Map<String, Object> result = CartService.getCart(userId);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Add to Cart
     */
    private void handleAddToCart(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            int userId = getUserIdFromSession(sessionId);
            int productId = json.getInt("product_id");
            int quantity = json.getInt("quantity");
            
            Map<String, Object> result = CartService.addToCart(userId, productId, quantity);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Remove from Cart
     */
    private void handleRemoveFromCart(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            int userId = getUserIdFromSession(sessionId);
            int productId = json.getInt("product_id");
            
            Map<String, Object> result = CartService.removeFromCart(userId, productId);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Update Cart
     */
    private void handleUpdateCart(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            int userId = getUserIdFromSession(sessionId);
            int productId = json.getInt("product_id");
            int quantity = json.getInt("quantity");
            
            Map<String, Object> result = CartService.updateCartQuantity(userId, productId, quantity);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Orders
     */
    private void handleOrders(HttpExchange exchange) throws IOException {
        try {
            String sessionId = getSessionId(exchange);
            int userId = getUserIdFromSession(sessionId);
            
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                Integer orderId = null;
                
                if (query != null && query.startsWith("id=")) {
                    orderId = Integer.parseInt(query.substring(3));
                }
                
                Map<String, Object> result = orderId != null ? 
                    OrderService.getOrderDetails(orderId, userId) : 
                    OrderService.getOrderHistory(userId);
                    
                sendResponse(exchange, 200, new JSONObject(result).toString());
            } else {
                sendError(exchange, 405, "Method not allowed");
            }
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Place Order
     */
    private void handlePlaceOrder(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            int userId = getUserIdFromSession(sessionId);
            String shippingAddress = json.getString("shipping_address");
            
            Map<String, Object> result = OrderService.placeOrder(userId, shippingAddress);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Order History
     */
    private void handleOrderHistory(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String sessionId = getSessionId(exchange);
            int userId = getUserIdFromSession(sessionId);
            
            Map<String, Object> result = OrderService.getOrderHistory(userId);
            sendResponse(exchange, 200, new JSONObject(result).toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Chatbot
     */
    private void handleChatbot(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }
        
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JSONObject json = new JSONObject(body);
            
            String userQuery = json.getString("query");
            String sessionId = json.optString("session_id", "");
            int userId = sessionId.isEmpty() ? 0 : getUserIdFromSession(sessionId);
            
            String response = Chatbot.processQuery(userQuery, userId);
            
            JSONObject result = new JSONObject();
            result.put("success", true);
            result.put("response", response);
            
            sendResponse(exchange, 200, result.toString());
        } catch (Exception e) {
            sendError(exchange, 400, e.getMessage());
        }
    }
    
    /**
     * Static Files
     */
    private void handleStaticFiles(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path)) path = "/index.html";
        
        File file = new File("../resources" + path);
        
        if (file.exists() && file.isFile()) {
            String contentType = getContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());
            
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    exchange.getResponseBody().write(buffer, 0, bytesRead);
                }
            }
            exchange.getResponseBody().close();
        } else {
            sendError(exchange, 404, "File not found");
        }
    }
    
    /**
     * Helper Methods
     */
    
    private String getSessionId(HttpExchange exchange) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return "";
    }
    
    private int getUserIdFromSession(String sessionId) {
        Map<String, Object> session = sessions.get(sessionId);
        if (session != null) {
            Object userId = session.get("user_id");
            if (userId != null) {
                return ((Number) userId).intValue();
            }
        }
        return 0;
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);
        exchange.getResponseBody().write(response.getBytes(StandardCharsets.UTF_8));
        exchange.getResponseBody().close();
    }
    
    private void sendError(HttpExchange exchange, int statusCode, String error) throws IOException {
        JSONObject response = new JSONObject();
        response.put("success", false);
        response.put("message", error);
        
        String responseStr = response.toString();
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, responseStr.getBytes(StandardCharsets.UTF_8).length);
        exchange.getResponseBody().write(responseStr.getBytes(StandardCharsets.UTF_8));
        exchange.getResponseBody().close();
    }
    
    private String getContentType(String filePath) {
        if (filePath.endsWith(".html")) return "text/html; charset=UTF-8";
        if (filePath.endsWith(".css")) return "text/css";
        if (filePath.endsWith(".js")) return "application/javascript";
        if (filePath.endsWith(".json")) return "application/json";
        if (filePath.endsWith(".png")) return "image/png";
        if (filePath.endsWith(".jpg")) return "image/jpeg";
        return "text/plain";
    }
}
