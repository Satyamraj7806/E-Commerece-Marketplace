-- ============================================
-- SAMPLE DATA INSERTION SCRIPT
-- ============================================

-- Insert Categories
INSERT INTO categories (category_name, description) VALUES 
('Electronics', 'Computers, phones, and electronic gadgets'),
('Clothing', 'Mens, womens, and kids clothing'),
('Books', 'Digital and physical books'),
('Home & Garden', 'Home decor and gardening items'),
('Sports & Outdoors', 'Sports equipment and outdoor gear'),
('Food & Groceries', 'Fresh food and grocery items'),
('Beauty & Personal Care', 'Cosmetics and personal care products'),
('Toys & Games', 'Children toys and board games'),
('Automotive', 'Car accessories and automotive parts'),
('Furniture', 'Home furniture and office furniture');

-- Insert Test Users (Customers and Sellers)
INSERT INTO users (username, email, password_hash, full_name, user_role, phone_number, address, is_active) VALUES
('john_customer', 'john@example.com', 'password123', 'John Smith', 'CUSTOMER', '+91-9876543210', '123 Main St, Mumbai', TRUE),
('jane_customer', 'jane@example.com', 'password123', 'Jane Doe', 'CUSTOMER', '+91-9876543211', '456 Oak Ave, Delhi', TRUE),
('seller_electronics', 'seller1@example.com', 'password123', 'Tech Store', 'SELLER', '+91-9876543212', '789 Electronics Blvd, Bangalore', TRUE),
('seller_fashion', 'seller2@example.com', 'password123', 'Fashion Hub', 'SELLER', '+91-9876543213', '321 Fashion Plaza, Mumbai', TRUE),
('seller_books', 'seller3@example.com', 'password123', 'Book World', 'SELLER', '+91-9876543214', '654 Library Lane, Delhi', TRUE);

-- ============================================
-- ELECTRONICS PRODUCTS (seller_id = 3)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(3, 1, 'Gaming Laptop', 'High-performance gaming laptop with RTX 3080, 16GB RAM, 512GB SSD', 89999.00, 15, TRUE),
(3, 1, 'Wireless Earbuds Pro', 'Premium noise-cancelling wireless earbuds with 48h battery', 4999.00, 45, TRUE),
(3, 1, 'Mechanical Keyboard', 'RGB mechanical keyboard with Cherry MX switches', 6499.00, 30, TRUE),
(3, 1, 'Gaming Mouse', 'Ultra-precise gaming mouse with 16000 DPI', 2499.00, 50, TRUE),
(3, 1, 'Monitor 4K', '27-inch 4K UHD monitor with 144Hz refresh rate', 34999.00, 8, TRUE),
(3, 1, 'Graphics Card RTX 4070', 'NVIDIA RTX 4070 12GB GDDR6X Graphics Card', 59999.00, 5, TRUE),
(3, 1, 'Processor i9-13900K', 'Intel Core i9-13900K 13th Gen Processor', 79999.00, 3, TRUE),
(3, 1, 'SSD 1TB NVMe', 'Samsung 970 EVO Plus 1TB NVMe SSD', 9999.00, 25, TRUE),
(3, 1, 'Webcam 1080p HD', 'Full HD USB webcam with auto-focus and stereo mic', 2999.00, 40, TRUE),
(3, 1, 'USB-C Hub 7-in-1', 'Multi-port USB-C hub with HDMI, USB 3.0, SD card reader', 1999.00, 35, TRUE);

-- ============================================
-- CLOTHING PRODUCTS (seller_id = 4)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(4, 2, 'Casual Cotton T-Shirt', 'Comfortable 100% cotton casual t-shirt in multiple colors', 499.00, 100, TRUE),
(4, 2, 'Denim Jeans', 'Premium denim jeans with perfect fit and stretchable fabric', 1999.00, 75, TRUE),
(4, 2, 'Formal Shirt', 'Crisp formal shirt perfect for office and parties', 1499.00, 60, TRUE),
(4, 2, 'Athletic Shorts', 'Breathable athletic shorts ideal for sports and workout', 799.00, 80, TRUE),
(4, 2, 'Winter Jacket', 'Warm winter jacket with waterproof outer shell', 3999.00, 20, TRUE),
(4, 2, 'Summer Dress', 'Light and breezy summer dress in floral print', 1299.00, 45, TRUE),
(4, 2, 'Sports Hoodie', 'Cozy sports hoodie made from premium fleece', 1599.00, 50, TRUE),
(4, 2, 'Polo Shirt', 'Classic polo shirt in solid colors', 899.00, 70, TRUE),
(4, 2, 'Cargo Pants', 'Practical cargo pants with multiple pockets', 1699.00, 40, TRUE),
(4, 2, 'Blazer Jacket', 'Professional blazer jacket for formal occasions', 4999.00, 15, TRUE);

-- ============================================
-- BOOKS PRODUCTS (seller_id = 5)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(5, 3, 'The Great Gatsby', 'Classic novel by F. Scott Fitzgerald', 299.00, 50, TRUE),
(5, 3, 'Atomic Habits', 'Practical guide to building good habits', 349.00, 80, TRUE),
(5, 3, 'Sapiens', 'A brief history of humankind', 399.00, 60, TRUE),
(5, 3, 'Digital Marketing Handbook', 'Complete guide to digital marketing strategies', 599.00, 35, TRUE),
(5, 3, 'Python Programming', 'Learn Python programming from basics to advanced', 799.00, 45, TRUE),
(5, 3, 'Design Thinking', 'Innovation and design principles for business', 449.00, 40, TRUE),
(5, 3, 'The Lean Startup', 'Modern approach to business and entrepreneurship', 349.00, 55, TRUE),
(5, 3, 'Web Development Guide', 'Complete guide to modern web development', 699.00, 30, TRUE),
(5, 3, 'Data Science Essentials', 'Learn data science and machine learning', 899.00, 25, TRUE),
(5, 3, 'Business Strategy 101', 'Strategic planning and business growth', 449.00, 50, TRUE);

-- ============================================
-- HOME & GARDEN PRODUCTS (seller_id = 3)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(3, 4, 'Wall Clock Modern', 'Contemporary wall clock with minimalist design', 999.00, 30, TRUE),
(3, 4, 'LED Desk Lamp', 'Adjustable LED desk lamp with touch control', 1499.00, 25, TRUE),
(3, 4, 'Coffee Maker', 'Automatic coffee maker with thermal carafe', 2499.00, 15, TRUE),
(3, 4, 'Bedsheet Set', 'Premium 300 thread count cotton bedsheet set', 1299.00, 50, TRUE),
(3, 4, 'Curtains Blackout', 'Heavy-duty blackout curtains for bedroom', 1999.00, 20, TRUE),
(3, 4, 'Pillow Orthopedic', 'Memory foam orthopedic pillow for neck support', 1699.00, 35, TRUE),
(3, 4, 'Plant Pot Ceramic', 'Decorative ceramic plant pot with drainage', 699.00, 60, TRUE),
(3, 4, 'Table Lamp', 'Elegant table lamp with fabric shade', 1199.00, 28, TRUE),
(3, 4, 'Door Mat', 'Anti-slip entry door mat', 399.00, 80, TRUE),
(3, 4, 'Storage Shelf', 'Metal storage shelf for organizing items', 1899.00, 18, TRUE);

-- ============================================
-- SPORTS & OUTDOORS PRODUCTS (seller_id = 4)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(4, 5, 'Yoga Mat Premium', 'Non-slip premium yoga mat with carrying strap', 899.00, 50, TRUE),
(4, 5, 'Running Shoes', 'Professional running shoes with cushioning', 4999.00, 30, TRUE),
(4, 5, 'Dumbbell Set', 'Home gym dumbbell set 2-20kg', 3999.00, 12, TRUE),
(4, 5, 'Bicycle Adult', 'Mountain bicycle with 21-speed gears', 8999.00, 8, TRUE),
(4, 5, 'Swimming Goggles', 'Anti-fog swimming goggles with UV protection', 599.00, 70, TRUE),
(4, 5, 'Camping Tent', 'Waterproof camping tent for 4 persons', 4499.00, 10, TRUE),
(4, 5, 'Cricket Bat', 'Professional cricket bat made from English willow', 2999.00, 25, TRUE),
(4, 5, 'Football', 'Professional football ball for match play', 799.00, 40, TRUE),
(4, 5, 'Backpack Travel', '60L travel backpack with multiple compartments', 2499.00, 20, TRUE),
(4, 5, 'Water Bottle', 'Insulated stainless steel water bottle 1L', 699.00, 100, TRUE);

-- ============================================
-- FOOD & GROCERIES PRODUCTS (seller_id = 3)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(3, 6, 'Organic Tea Box', 'Premium organic green tea 50 bags', 499.00, 60, TRUE),
(3, 6, 'Honey Raw', 'Raw unprocessed honey 500ml', 399.00, 45, TRUE),
(3, 6, 'Coffee Beans', 'Premium arabica coffee beans 500g', 699.00, 35, TRUE),
(3, 6, 'Almonds Roasted', 'Roasted salted almonds 250g', 349.00, 70, TRUE),
(3, 6, 'Olive Oil Extra Virgin', 'Extra virgin olive oil 500ml', 799.00, 25, TRUE),
(3, 6, 'Pasta White', 'Whole wheat pasta 500g pack', 199.00, 100, TRUE),
(3, 6, 'Rice Basmati', 'Premium basmati rice 1kg', 299.00, 80, TRUE),
(3, 6, 'Spice Mix', 'Garam masala spice mix 100g', 149.00, 90, TRUE),
(3, 6, 'Chocolate Dark', 'Premium dark chocolate 70% cocoa 200g', 249.00, 75, TRUE),
(3, 6, 'Granola Cereal', 'Healthy granola with nuts and dried fruits', 349.00, 55, TRUE);

-- ============================================
-- BEAUTY & PERSONAL CARE PRODUCTS (seller_id = 4)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(4, 7, 'Face Cream Moisturizer', 'Hydrating face cream with vitamin E', 599.00, 50, TRUE),
(4, 7, 'Shampoo Natural', 'Natural shampoo with aloe vera', 299.00, 80, TRUE),
(4, 7, 'Toothbrush Electric', 'Electric toothbrush with sonic vibration', 1499.00, 20, TRUE),
(4, 7, 'Perfume Cologne', 'Long-lasting cologne fragrance 100ml', 1299.00, 30, TRUE),
(4, 7, 'Face Mask Sheet', 'Korean sheet mask for facial care pack of 10', 799.00, 45, TRUE),
(4, 7, 'Lipstick Set', 'Lipstick set with 6 vibrant colors', 649.00, 40, TRUE),
(4, 7, 'Body Lotion', 'Nourishing body lotion 500ml', 449.00, 60, TRUE),
(4, 7, 'Nail Polish', 'Long-lasting nail polish 15ml', 249.00, 100, TRUE),
(4, 7, 'Beard Oil', 'Premium beard oil with essential oils 50ml', 399.00, 35, TRUE),
(4, 7, 'Face Cleanser', 'Gentle face cleanser for all skin types', 349.00, 70, TRUE);

-- ============================================
-- TOYS & GAMES PRODUCTS (seller_id = 3)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(3, 8, 'LEGO Building Set', 'Large LEGO building set with 1000+ pieces', 1999.00, 15, TRUE),
(3, 8, 'Chess Set', 'Wooden chess set with hand-carved pieces', 1299.00, 20, TRUE),
(3, 8, 'Board Game Family', 'Fun family board game for all ages', 699.00, 30, TRUE),
(3, 8, 'Action Figures', 'Set of 5 collectible action figures', 899.00, 40, TRUE),
(3, 8, 'Puzzle 1000pc', '1000 piece jigsaw puzzle with scenic image', 499.00, 50, TRUE),
(3, 8, 'Toy Robot', 'Interactive toy robot with voice control', 2499.00, 10, TRUE),
(3, 8, 'Trading Cards Pack', 'Trading card game starter pack', 599.00, 60, TRUE),
(3, 8, 'Remote Control Car', 'High-speed remote control toy car', 1599.00, 18, TRUE),
(3, 8, 'Doll with Accessories', 'Fashion doll with clothing accessories', 799.00, 35, TRUE),
(3, 8, 'Educational Globe', 'Interactive globe with learning features', 1099.00, 25, TRUE);

-- ============================================
-- AUTOMOTIVE PRODUCTS (seller_id = 4)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(4, 9, 'Car Phone Mount', 'Magnetic car phone mount for dashboard', 299.00, 100, TRUE),
(4, 9, 'Car Air Freshener', 'Long-lasting car air freshener', 149.00, 150, TRUE),
(4, 9, 'Seat Covers', 'Premium seat covers for cars', 1999.00, 20, TRUE),
(4, 9, 'Car Vacuum Cleaner', 'Portable car vacuum cleaner', 2499.00, 15, TRUE),
(4, 9, 'Bike Helmet', 'Safety bike helmet with reflectors', 899.00, 40, TRUE),
(4, 9, 'Jump Starter Battery', 'Portable car battery jump starter', 3499.00, 12, TRUE),
(4, 9, 'Dashboard Camera', 'FHD dashboard camera for car security', 4999.00, 10, TRUE),
(4, 9, 'Car Floor Mats', 'Custom-fit car floor mats set of 4', 799.00, 30, TRUE),
(4, 9, 'Bike Lock Cable', 'Steel cable bike lock 1.2m length', 399.00, 80, TRUE),
(4, 9, 'Car Charger Fast', 'Fast charging dual USB car charger', 499.00, 70, TRUE);

-- ============================================
-- FURNITURE PRODUCTS (seller_id = 3)
-- ============================================
INSERT INTO products (seller_id, category_id, product_name, description, price, stock_quantity, is_available) VALUES
(3, 10, 'Office Chair Ergonomic', 'Ergonomic office chair with lumbar support', 4999.00, 12, TRUE),
(3, 10, 'Desk Wooden', 'Wooden study desk with spacious top', 6999.00, 8, TRUE),
(3, 10, 'Bookshelf', 'Wooden bookshelf with 5 compartments', 3499.00, 15, TRUE),
(3, 10, 'Sofa Set', '3-seater sofa set with cushions', 19999.00, 4, TRUE),
(3, 10, 'Dining Table', 'Dining table for 6 persons', 7999.00, 6, TRUE),
(3, 10, 'Bed Frame Queen', 'Queen size bed frame with storage', 8999.00, 5, TRUE),
(3, 10, 'Wardrobe Cabinet', 'Wooden wardrobe cabinet 4-door', 9999.00, 3, TRUE),
(3, 10, 'Coffee Table', 'Modern coffee table with glass top', 2499.00, 20, TRUE),
(3, 10, 'TV Stand', 'TV stand for 55 inch television', 1999.00, 15, TRUE),
(3, 10, 'Shoe Rack', 'Multi-tier shoe rack for 20+ shoes', 1299.00, 25, TRUE);

-- Display confirmation
SELECT CONCAT('Total Products: ', COUNT(*)) as confirmation FROM products;
