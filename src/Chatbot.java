import java.util.*;

/**
 * Rule-Based Chatbot - Provides automated responses to customer queries
 * Implements simple conditional logic for common e-commerce questions
 */
public class Chatbot {
    
    /**
     * Process user query and return appropriate response
     */
    public static String processQuery(String userQuery, int userId) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return "I didn't understand that. Please ask me about: orders, products, cart, account, or help.";
        }
        
        String query = userQuery.toLowerCase().trim();
        
        // Order-related queries
        if (query.contains("where") && query.contains("order")) {
            return handleOrderQuery(userId);
        }
        if (query.contains("track") && query.contains("order")) {
            return "You can view your order status in the 'My Orders' section of your account. Your orders are tracked in real-time!";
        }
        if (query.contains("order status")) {
            return "To check your order status, go to Dashboard > My Orders and select any order to see detailed tracking information.";
        }
        
        // Product-related queries
        if (query.contains("show") && query.contains("product")) {
            return "You can browse all products on our Products page. Use the search bar to find specific items or filter by category!";
        }
        if (query.contains("search product") || query.contains("find product")) {
            return "Use the search box on the Products page to find items by name. You can also filter by category: Electronics, Clothing, Books, Home & Garden, or Sports & Outdoors.";
        }
        if (query.contains("product detail")) {
            return "Click on any product to see full details including description, price, seller information, and customer reviews.";
        }
        
        // Cart-related queries
        if (query.contains("cart") && (query.contains("add") || query.contains("how"))) {
            return "To add items to your cart: 1) Browse products, 2) Click 'Add to Cart', 3) Choose quantity, 4) Click confirm. Your cart items are automatically saved!";
        }
        if (query.contains("remove") && query.contains("cart")) {
            return "To remove items from cart: Go to Shopping Cart > Click the remove button next to the item > Confirm deletion.";
        }
        if (query.contains("cart total") || query.contains("calculate")) {
            return "Your cart total is automatically calculated and displayed at the bottom of the Shopping Cart page. It includes all item quantities and prices.";
        }
        
        // Checkout and Payment
        if (query.contains("checkout") || query.contains("payment")) {
            return "To checkout: 1) View your Shopping Cart, 2) Enter shipping address, 3) Click 'Place Order', 4) Your order is confirmed instantly!";
        }
        if (query.contains("shipping")) {
            return "Shipping addresses must include complete details (street, city, postal code). We ship within 2-5 business days of order confirmation.";
        }
        
        // Account-related queries
        if (query.contains("account") || query.contains("profile")) {
            return "You can manage your account in the Dashboard. Update your profile, change password, and view your preferences there.";
        }
        if (query.contains("register") || query.contains("sign up")) {
            return "To register: Click 'Sign Up', enter your details, choose role (Customer or Seller), and submit. You'll get instant access!";
        }
        if (query.contains("login") || query.contains("sign in")) {
            return "To login: Click 'Login', enter your username and password, and click 'Sign In'. Your session will be saved for future visits.";
        }
        if (query.contains("seller")) {
            return "Sellers can add products, manage inventory, update prices, and view sales in the Seller Dashboard. Register as a Seller to get started!";
        }
        
        // General help
        if (query.contains("help") || query.contains("support")) {
            return getHelpMenu();
        }
        if (query.contains("hello") || query.contains("hi")) {
            return "Hello! I'm your shopping assistant. I can help you with orders, products, cart, account, and more. What would you like to know?";
        }
        if (query.contains("thank")) {
            return "You're welcome! Is there anything else I can help you with?";
        }
        
        // Seller-specific queries
        if (query.contains("add product") || query.contains("sell")) {
            return "To add a product: Go to Seller Dashboard > 'Add Product', enter product details (name, price, category, description), set stock quantity, and publish!";
        }
        if (query.contains("update product")) {
            return "To update a product: Go to Seller Dashboard > Select product > Click 'Edit' > Modify details > Save changes. Changes take effect immediately.";
        }
        if (query.contains("delete product") || query.contains("remove product")) {
            return "To delete a product: Go to Seller Dashboard > Select product > Click 'Delete' > Confirm. The product will be removed from the marketplace.";
        }
        if (query.contains("seller dashboard")) {
            return "The Seller Dashboard shows your products, sales, inventory, and earnings. You can manage all your seller activities from there.";
        }
        
        // Discount and offers
        if (query.contains("discount") || query.contains("promo")) {
            return "Check our Promotions page for current offers and discounts. Prices shown in the cart already include all applicable discounts.";
        }
        if (query.contains("return") || query.contains("refund")) {
            return "Our return and refund policy allows returns within 30 days of delivery. Contact customer support for more information.";
        }
        
        // Default fallback
        return getFallbackResponse(query);
    }
    
    /**
     * Handle order-related queries
     */
    private static String handleOrderQuery(int userId) {
        if (userId <= 0) {
            return "To check your orders, please log in first. Once logged in, visit Dashboard > My Orders to see all your orders and track their status.";
        }
        
        // In a real scenario, you'd query the database here
        return "To find your order: Go to Dashboard > 'My Orders' > Select any order to see tracking details, items, and shipping address. Orders are updated in real-time!";
    }
    
    /**
     * Get help menu
     */
    private static String getHelpMenu() {
        return "I can help you with:\n" +
               "• PRODUCTS: 'Show products' or 'Search products'\n" +
               "• CART: 'How to add to cart' or 'Remove from cart'\n" +
               "• ORDERS: 'Where is my order' or 'Track order'\n" +
               "• ACCOUNT: 'Login help' or 'Register'\n" +
               "• SELLER: 'Add product' or 'Update product'\n" +
               "• CHECKOUT: 'How to checkout' or 'Shipping info'\n" +
               "Just ask any question or type 'hello' to start!";
    }
    
    /**
     * Fallback response for unrecognized queries
     */
    private static String getFallbackResponse(String query) {
        // Attempt to find relevant keyword matches
        String[] keywords = {"product", "order", "cart", "account", "help", "checkout", "shipping"};
        
        for (String keyword : keywords) {
            if (query.contains(keyword)) {
                if (keyword.equals("product")) {
                    return "I can help with product searches! Use 'Show products' or 'Search by name' or 'Filter by category'.";
                }
                if (keyword.equals("order")) {
                    return "Need help with orders? Try asking 'Where is my order?' or 'How to place an order?'";
                }
                if (keyword.equals("cart")) {
                    return "For cart help, try 'How to add to cart?' or 'How to checkout?'";
                }
                if (keyword.equals("account")) {
                    return "For account help, try 'How to login?' or 'How to register?'";
                }
                if (keyword.equals("checkout")) {
                    return "To checkout: View your cart > Enter shipping address > Click 'Place Order'. Simple as that!";
                }
            }
        }
        
        return "Sorry, I didn't quite understand that. Try asking me about: products, orders, cart, checkout, or account. Type 'help' for more options!";
    }
    
    /**
     * Get suggested questions
     */
    public static List<String> getSuggestedQuestions() {
        return Arrays.asList(
            "Where is my order?",
            "Show me all products",
            "How to add items to cart?",
            "How to checkout?",
            "How to register?",
            "How to update my profile?",
            "How to become a seller?",
            "How to add a product?",
            "What's the return policy?"
        );
    }
}
