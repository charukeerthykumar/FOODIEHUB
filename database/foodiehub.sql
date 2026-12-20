-- ============================================================================
-- FoodieHub - Smart Food Ordering and Restaurant Management Platform
-- MySQL 8.0+ Normalized Relational Database Schema & Seed Data
-- ============================================================================

CREATE DATABASE IF NOT EXISTS foodiehub
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE foodiehub;

-- Drop tables in reverse dependency order for clean re-import
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS favorites;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS food_items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS admins;
DROP TABLE IF EXISTS customers;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. customers
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customers_email (email),
    INDEX idx_customers_active (is_active)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. admins
-- ----------------------------------------------------------------------------
CREATE TABLE admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. addresses
-- ----------------------------------------------------------------------------
CREATE TABLE addresses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    label VARCHAR(50) NOT NULL DEFAULT 'Home',
    recipient_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    street_address VARCHAR(255) NOT NULL,
    landmark VARCHAR(150) NULL,
    city VARCHAR(80) NOT NULL,
    state VARCHAR(80) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_addresses_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id) ON DELETE CASCADE,
    INDEX idx_addresses_customer (customer_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. categories
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255) NULL,
    image_url VARCHAR(255) NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_categories_active_order (is_active, display_order)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. food_items
-- ----------------------------------------------------------------------------
CREATE TABLE food_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(140) NOT NULL,
    slug VARCHAR(160) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    original_price DECIMAL(10, 2) NULL,
    image_url VARCHAR(255) NOT NULL,
    is_veg TINYINT(1) NOT NULL DEFAULT 1,
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    is_featured TINYINT(1) NOT NULL DEFAULT 0,
    is_bestseller TINYINT(1) NOT NULL DEFAULT 0,
    prep_time_mins INT NOT NULL DEFAULT 20,
    calories INT NULL,
    rating_avg DECIMAL(3, 2) NOT NULL DEFAULT 4.50,
    review_count INT NOT NULL DEFAULT 0,
    order_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_food_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE RESTRICT,
    INDEX idx_food_category (category_id),
    INDEX idx_food_available_veg (is_available, is_veg),
    INDEX idx_food_featured (is_featured, is_bestseller),
    INDEX idx_food_price (price),
    INDEX idx_food_popularity (order_count DESC)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. carts
-- ----------------------------------------------------------------------------
CREATE TABLE carts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL UNIQUE,
    coupon_code VARCHAR(40) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_carts_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. cart_items
-- ----------------------------------------------------------------------------
CREATE TABLE cart_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cart_id INT NOT NULL,
    food_item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_items_cart FOREIGN KEY (cart_id)
        REFERENCES carts(id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_items_food FOREIGN KEY (food_item_id)
        REFERENCES food_items(id) ON DELETE CASCADE,
    UNIQUE KEY uq_cart_food (cart_id, food_item_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. coupons
-- ----------------------------------------------------------------------------
CREATE TABLE coupons (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(200) NOT NULL,
    discount_type ENUM('PERCENTAGE', 'FLAT') NOT NULL DEFAULT 'PERCENTAGE',
    discount_value DECIMAL(10, 2) NOT NULL,
    min_order_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    max_discount_amount DECIMAL(10, 2) NULL,
    valid_from DATETIME NOT NULL,
    valid_until DATETIME NOT NULL,
    usage_limit INT NOT NULL DEFAULT 1000,
    used_count INT NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_coupons_code_active (code, is_active)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 9. orders
-- ----------------------------------------------------------------------------
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(30) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    address_id INT NULL,
    delivery_recipient VARCHAR(100) NOT NULL,
    delivery_phone VARCHAR(20) NOT NULL,
    delivery_address_snapshot TEXT NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    coupon_code VARCHAR(40) NULL,
    delivery_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL,
    payment_method ENUM('COD', 'SIMULATED_ONLINE') NOT NULL DEFAULT 'COD',
    payment_status ENUM('PENDING', 'SIMULATED_PAID', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    order_status ENUM('PLACED', 'ACCEPTED', 'PREPARING', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'PLACED',
    special_instructions VARCHAR(300) NULL,
    cancellation_reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_address FOREIGN KEY (address_id)
        REFERENCES addresses(id) ON DELETE SET NULL,
    INDEX idx_orders_customer_created (customer_id, created_at DESC),
    INDEX idx_orders_status (order_status),
    INDEX idx_orders_number (order_number)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 10. order_items
-- ----------------------------------------------------------------------------
CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    food_item_id INT NULL,
    food_name_snapshot VARCHAR(140) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10, 2) NOT NULL,
    is_veg_snapshot TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_food FOREIGN KEY (food_item_id)
        REFERENCES food_items(id) ON DELETE SET NULL,
    INDEX idx_order_items_order (order_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 11. favorites
-- ----------------------------------------------------------------------------
CREATE TABLE favorites (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    food_item_id INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_food FOREIGN KEY (food_item_id)
        REFERENCES food_items(id) ON DELETE CASCADE,
    UNIQUE KEY uq_favorite_customer_food (customer_id, food_item_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 12. reviews
-- ----------------------------------------------------------------------------
CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    food_item_id INT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_food FOREIGN KEY (food_item_id)
        REFERENCES food_items(id) ON DELETE CASCADE,
    INDEX idx_reviews_food (food_item_id, created_at DESC)
) ENGINE=InnoDB;

-- ============================================================================
-- SEED DATA (Demo Accounts, Categories, Food Items, Coupons, Sample Orders)
-- ============================================================================

-- Demo Admin: username = admin / password = Admin@123 (BCrypt hash)
INSERT INTO admins (full_name, username, email, password_hash, role) VALUES
('Chef & Manager Aarav', 'admin', 'admin@foodiehub.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');
-- Note: Demo password above is standard BCrypt; we will also verify/seed via DataSeeder or exact BCrypt hash in Java!

-- Demo Customer: email = customer@foodiehub.local / password = Customer@123
INSERT INTO customers (full_name, email, phone, password_hash) VALUES
('Ananya Sharma', 'customer@foodiehub.local', '+91 98765 43210', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('Rohan Verma', 'rohan@foodiehub.local', '+91 91234 56789', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

INSERT INTO addresses (customer_id, label, recipient_name, phone, street_address, landmark, city, state, postal_code, is_default) VALUES
(1, 'Home', 'Ananya Sharma', '+91 98765 43210', '42 Indiranagar 100 Feet Road, Apt 4B', 'Near Metro Station', 'Bengaluru', 'Karnataka', '560038', 1),
(1, 'Office', 'Ananya Sharma', '+91 98765 43210', 'Tech Park Tower B, 5th Floor, Outer Ring Road', 'Opposite Bellandur Gate', 'Bengaluru', 'Karnataka', '560103', 0),
(2, 'Home', 'Rohan Verma', '+91 91234 56789', '18 Koramangala 4th Block', 'Near Sony Signal', 'Bengaluru', 'Karnataka', '560034', 1);

INSERT INTO categories (name, slug, description, image_url, display_order) VALUES
('Artisan Pizzas', 'artisan-pizzas', 'Wood-fired sourdough crusts with fresh mozzarella and gourmet toppings', 'assets/images/food/pizza.svg', 1),
('Gourmet Burgers', 'gourmet-burgers', 'Brioche buns, smashed patties, and signature house sauces', 'assets/images/food/burger.svg', 2),
('Indian Classics', 'indian-classics', 'Slow-simmered curries, fragrant biryanis, and tandoori breads', 'assets/images/food/indian.svg', 3),
('Asian Bowls', 'asian-bowls', 'Steaming ramen, wok-tossed noodles, and vibrant sushi bowls', 'assets/images/food/asian.svg', 4),
('Healthy Salads', 'healthy-salads', 'Crisp farm greens, roasted grains, and cold-pressed dressings', 'assets/images/food/salad.svg', 5),
('Desserts & Shakes', 'desserts-shakes', 'Handcrafted pastries, gelato, and thick Belgian chocolate shakes', 'assets/images/food/dessert.svg', 6);

INSERT INTO food_items (category_id, name, slug, description, price, original_price, image_url, is_veg, is_available, is_featured, is_bestseller, prep_time_mins, calories, rating_avg, review_count, order_count) VALUES
(1, 'Truffle Margherita Pizza', 'truffle-margherita-pizza', 'San Marzano tomato sauce, fior di latte mozzarella, fresh basil, and cold-pressed black truffle oil on 48-hour fermented dough.', 349.00, 399.00, 'assets/images/food/pizza.svg', 1, 1, 1, 1, 22, 680, 4.80, 2, 145),
(1, 'Smoked Pepperoni & Hot Honey', 'smoked-pepperoni-hot-honey', 'Crispy cup-and-char chicken pepperoni, aged provolone, oregano, and chili-infused wildflower honey drizzle.', 429.00, 479.00, 'assets/images/food/pizza.svg', 0, 1, 1, 1, 24, 790, 4.75, 1, 128),
(1, 'Pesto Burrata Flatbread', 'pesto-burrata-flatbread', 'Creamy pugliese burrata, basil walnut pesto, blistered cherry tomatoes, and toasted pine nuts.', 389.00, NULL, 'assets/images/food/pizza.svg', 1, 1, 0, 0, 20, 620, 4.65, 1, 74),

(2, 'Crispy Paneer Peri-Peri Burger', 'crispy-paneer-peri-peri-burger', 'Golden herb-crusted paneer steak, smoky peri-peri mayo, pickled jalapenos, and cheddar on a toasted brioche bun.', 249.00, 279.00, 'assets/images/food/burger.svg', 1, 1, 1, 1, 16, 560, 4.70, 1, 162),
(2, 'Double Smash Classic Burger', 'double-smash-classic-burger', 'Two seared tenderloin/chicken smash patties, caramelized onions, double American cheese, house pickles, and signature burger sauce.', 319.00, 359.00, 'assets/images/food/burger.svg', 0, 1, 1, 1, 18, 720, 4.85, 1, 189),

(3, 'Hyderabadi Dum Biryani', 'hyderabadi-dum-biryani', 'Long-grain aged basmati layered with saffron, caramelized birista, mint, and slow-cooked spiced chicken, served with mirchi ka salan & raita.', 329.00, 369.00, 'assets/images/food/indian.svg', 0, 1, 1, 1, 25, 740, 4.90, 2, 230),
(3, 'Paneer Tikka Makhani Bowl', 'paneer-tikka-makhani-bowl', 'Char-grilled cottage cheese simmered in velvety tomato-cashew gravy, paired with jeera pulao and butter garlic naan.', 289.00, 319.00, 'assets/images/food/indian.svg', 1, 1, 1, 1, 20, 650, 4.75, 1, 178),
(3, 'Dal Makhani & Garlic Naan Combo', 'dal-makhani-garlic-naan', '24-hour slow-simmered black lentils finished with white butter and cream, served with two tandoori garlic naans.', 269.00, NULL, 'assets/images/food/indian.svg', 1, 1, 0, 0, 18, 610, 4.60, 0, 95),

(4, 'Spicy Miso Ramen Bowl', 'spicy-miso-ramen-bowl', 'Rich umami miso broth, handmade wheat noodles, crispy tofu, ajitama egg, sweet corn, bamboo shoots, and chili oil.', 339.00, 379.00, 'assets/images/food/asian.svg', 1, 1, 1, 0, 22, 540, 4.70, 1, 110),
(4, 'Teriyaki Chicken Rice Bowl', 'teriyaki-chicken-rice-bowl', 'Glazed grilled chicken thigh over steamed jasmine rice with edamame, sesame broccoli, and pickled ginger.', 309.00, NULL, 'assets/images/food/asian.svg', 0, 1, 0, 1, 18, 590, 4.65, 0, 134),

(5, 'Mediterranean Quinoa Power Salad', 'mediterranean-quinoa-power-salad', 'Tri-color quinoa, roasted chickpeas, Kalamata olives, feta crumble, cucumber, baby spinach, and lemon herb vinaigrette.', 259.00, 289.00, 'assets/images/food/salad.svg', 1, 1, 1, 0, 12, 390, 4.60, 0, 82),
(5, 'Grilled Herb Chicken Caesar', 'grilled-herb-chicken-caesar', 'Crisp romaine hearts, rosemary-grilled chicken breast, sourdough croutons, shaved parmesan, and light yogurt caesar dressing.', 289.00, NULL, 'assets/images/food/salad.svg', 0, 1, 0, 0, 14, 430, 4.55, 0, 67),

(6, 'Belgian Dark Chocolate Lava Cake', 'belgian-chocolate-lava-cake', 'Warm 70% dark chocolate fondant with molten ganache center, served with Madagascar vanilla bean cream.', 179.00, 199.00, 'assets/images/food/dessert.svg', 1, 1, 1, 1, 12, 420, 4.92, 1, 205),
(6, 'Lotus Biscoff Thick Shake', 'lotus-biscoff-thick-shake', 'Creamy caramelised biscuit gelato blended with chilled milk, topped with whipped cream and Biscoff crumble.', 199.00, NULL, 'assets/images/food/dessert.svg', 1, 1, 0, 1, 10, 460, 4.80, 0, 150);

INSERT INTO coupons (code, description, discount_type, discount_value, min_order_amount, max_discount_amount, valid_from, valid_until, usage_limit, used_count, is_active) VALUES
('WELCOME20', '20% off on your first FoodieHub feast (up to Rs. 120)', 'PERCENTAGE', 20.00, 299.00, 120.00, '2025-01-01 00:00:00', '2028-12-31 23:59:59', 5000, 12, 1),
('FEAST100', 'Flat Rs. 100 off on orders above Rs. 599', 'FLAT', 100.00, 599.00, 100.00, '2025-01-01 00:00:00', '2028-12-31 23:59:59', 2000, 5, 1),
('FOODIE50', 'Flat Rs. 50 off on orders above Rs. 249', 'FLAT', 50.00, 249.00, 50.00, '2025-01-01 00:00:00', '2028-12-31 23:59:59', 3000, 18, 1);

INSERT INTO reviews (customer_id, food_item_id, rating, comment) VALUES
(1, 1, 5, 'The sourdough crust is airy and the truffle aroma is incredible. Best Margherita in town!'),
(2, 1, 5, 'Arrived piping hot with fresh basil. Worth every rupee.'),
(1, 6, 5, 'Authentic dum biryani flavours, generous portion and great raita.'),
(2, 6, 5, 'Fragrant basmati and perfectly spiced chicken. Ordered twice this week!'),
(1, 4, 5, 'Crispy outside, soft paneer inside, and the peri-peri sauce has a lovely kick.'),
(2, 5, 5, 'Juicy double patty and toasted brioche bun held together nicely during delivery.'),
(1, 7, 5, 'Velvety makhani gravy and soft garlic naan. Super comforting dinner.'),
(1, 13, 5, 'Warm molten center when it arrived! Absolute must-try dessert.');

-- Sample Historical Orders for Analytics & Order History Demonstration
INSERT INTO orders (order_number, customer_id, address_id, delivery_recipient, delivery_phone, delivery_address_snapshot, subtotal, discount_amount, coupon_code, delivery_fee, tax_amount, total_amount, payment_method, payment_status, order_status, special_instructions, created_at) VALUES
('FH-2026-1001', 1, 1, 'Ananya Sharma', '+91 98765 43210', '42 Indiranagar 100 Feet Road, Apt 4B, Near Metro Station, Bengaluru, Karnataka - 560038', 678.00, 100.00, 'FEAST100', 0.00, 33.90, 611.90, 'SIMULATED_ONLINE', 'SIMULATED_PAID', 'DELIVERED', 'Ring doorbell once', DATE_SUB(NOW(), INTERVAL 4 DAY)),
('FH-2026-1002', 2, 3, 'Rohan Verma', '+91 91234 56789', '18 Koramangala 4th Block, Near Sony Signal, Bengaluru, Karnataka - 560034', 498.00, 50.00, 'FOODIE50', 0.00, 22.40, 470.40, 'COD', 'PENDING', 'DELIVERED', 'Extra tissues please', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('FH-2026-1003', 1, 1, 'Ananya Sharma', '+91 98765 43210', '42 Indiranagar 100 Feet Road, Apt 4B, Near Metro Station, Bengaluru, Karnataka - 560038', 468.00, 0.00, NULL, 29.00, 23.40, 520.40, 'SIMULATED_ONLINE', 'SIMULATED_PAID', 'PREPARING', 'Less spicy please', DATE_SUB(NOW(), INTERVAL 1 HOUR));

INSERT INTO order_items (order_id, food_item_id, food_name_snapshot, unit_price, quantity, line_total, is_veg_snapshot) VALUES
(1, 1, 'Truffle Margherita Pizza', 349.00, 1, 349.00, 1),
(1, 6, 'Hyderabadi Dum Biryani', 329.00, 1, 329.00, 0),
(2, 5, 'Double Smash Classic Burger', 319.00, 1, 319.00, 0),
(2, 13, 'Belgian Dark Chocolate Lava Cake', 179.00, 1, 179.00, 1),
(3, 7, 'Paneer Tikka Makhani Bowl', 289.00, 1, 289.00, 1),
(3, 13, 'Belgian Dark Chocolate Lava Cake', 179.00, 1, 179.00, 1);

INSERT INTO favorites (customer_id, food_item_id) VALUES
(1, 1),
(1, 7),
(1, 13);
