# FoodieHub Database Schema

## 1. Overview

FoodieHub uses a relational MySQL database named `foodiehub` to store customer information, food items, shopping carts, orders, payments, coupons, and reviews.

| Property | Details |
|---|---|
| Database | `foodiehub` |
| Database Engine | InnoDB |
| Character Set | `utf8mb4` |
| Collation | `utf8mb4_unicode_ci` |
| Total Tables | 12 |
| SQL Source | `database/foodiehub.sql` |

---

## 2. Database Tables and Columns

### 2.1 `customers`

Stores customer account information and authentication details.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `full_name` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE |
| `phone` | VARCHAR(20) | NOT NULL |
| `password_hash` | VARCHAR(255) | NOT NULL |
| `is_active` | TINYINT(1) | NOT NULL, DEFAULT 1 |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP, ON UPDATE CURRENT_TIMESTAMP |

**Indexes:**
- `idx_customers_email`
- `idx_customers_active`

### 2.2 `admins`

Stores administrator account information and role details.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `full_name` | VARCHAR(100) | NOT NULL |
| `username` | VARCHAR(60) | NOT NULL, UNIQUE |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE |
| `password_hash` | VARCHAR(255) | NOT NULL |
| `role` | VARCHAR(30) | NOT NULL, DEFAULT 'ADMIN' |
| `is_active` | TINYINT(1) | NOT NULL, DEFAULT 1 |
| `created_at` | TIMESTAMP | Timestamp field |
| `updated_at` | TIMESTAMP | Timestamp field |

### 2.3 `addresses`

Stores customer delivery addresses.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `customer_id` | INT | NOT NULL, FK → `customers.id`, ON DELETE CASCADE |
| `label` | VARCHAR(50) | DEFAULT 'Home' |
| `recipient_name` | VARCHAR(100) | NOT NULL |
| `phone` | VARCHAR(20) | NOT NULL |
| `street_address` | VARCHAR(255) | NOT NULL |
| `landmark` | VARCHAR(150) | NULL |
| `city` | VARCHAR(80) | NOT NULL |
| `state` | VARCHAR(80) | NOT NULL |
| `postal_code` | VARCHAR(20) | NOT NULL |
| `is_default` | TINYINT(1) | DEFAULT 0 |
| `created_at` | TIMESTAMP | Timestamp field |

**Foreign Key:**

- `customer_id` references `customers(id)` with `ON DELETE CASCADE`.

### 2.4 `categories`

Stores food categories displayed in the customer storefront.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `name` | VARCHAR(80) | NOT NULL, UNIQUE |
| `slug` | VARCHAR(100) | NOT NULL, UNIQUE |
| `description` | VARCHAR(255) | NULL |
| `image_url` | VARCHAR(255) | NULL |
| `display_order` | INT | DEFAULT 0 |
| `is_active` | TINYINT(1) | DEFAULT 1 |
| `created_at` | TIMESTAMP | Timestamp field |

**Indexes:**
- `idx_categories_active_order`

### 2.5 `food_items`

Stores food item information, pricing, availability, classification, and ratings.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `category_id` | INT | NOT NULL, FK → `categories.id`, ON DELETE RESTRICT |
| `name` | VARCHAR(140) | NOT NULL |
| `slug` | VARCHAR(160) | NOT NULL, UNIQUE |
| `description` | TEXT | NOT NULL |
| `price` | DECIMAL(10,2) | NOT NULL |
| `original_price` | DECIMAL(10,2) | NULL |
| `image_url` | VARCHAR(255) | NOT NULL |
| `is_veg` | TINYINT(1) | DEFAULT 1 |
| `is_available` | TINYINT(1) | DEFAULT 1 |
| `is_featured` | TINYINT(1) | DEFAULT 0 |
| `is_bestseller` | TINYINT(1) | DEFAULT 0 |
| `prep_time_mins` | INT | DEFAULT 20 |
| `calories` | INT | NULL |
| `rating_avg` | DECIMAL(3,2) | DEFAULT 4.50 |
| `review_count` | INT | DEFAULT 0 |
| `order_count` | INT | DEFAULT 0 |
| `created_at` | TIMESTAMP | Timestamp field |
| `updated_at` | TIMESTAMP | Timestamp field |

**Foreign Key:**

- `category_id` references `categories(id)` with `ON DELETE RESTRICT`.

**Indexes:**
- `idx_food_category`
- `idx_food_available_veg`
- `idx_food_featured`
- `idx_food_price`
- `idx_food_popularity`

### 2.6 `carts`

Stores the shopping cart associated with each customer.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `customer_id` | INT | NOT NULL, UNIQUE, FK → `customers.id`, ON DELETE CASCADE |
| `coupon_code` | VARCHAR(40) | NULL |
| `created_at` | TIMESTAMP | Timestamp field |
| `updated_at` | TIMESTAMP | Timestamp field |

**Constraints:**

- `customer_id` is UNIQUE, enforcing at most one cart per customer.
- `customer_id` references `customers(id)` with `ON DELETE CASCADE`.

### 2.7 `cart_items`

Stores individual food items added to customer shopping carts.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `cart_id` | INT | NOT NULL, FK → `carts.id`, ON DELETE CASCADE |
| `food_item_id` | INT | NOT NULL, FK → `food_items.id`, ON DELETE CASCADE |
| `quantity` | INT | NOT NULL, DEFAULT 1 |
| `created_at` | TIMESTAMP | Timestamp field |
| `updated_at` | TIMESTAMP | Timestamp field |

**Foreign Keys:**

- `cart_id` references `carts(id)` with `ON DELETE CASCADE`.
- `food_item_id` references `food_items(id)` with `ON DELETE CASCADE`.

**Unique Constraint:**

- (`cart_id`, `food_item_id`)

Prevents the same food item from appearing as multiple separate entries in the same cart.

### 2.8 `coupons`

Stores discount coupon information and usage limits.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `code` | VARCHAR(40) | NOT NULL, UNIQUE |
| `description` | VARCHAR(200) | NOT NULL |
| `discount_type` | ENUM('PERCENTAGE','FLAT') | DEFAULT 'PERCENTAGE' |
| `discount_value` | DECIMAL(10,2) | NOT NULL |
| `min_order_amount` | DECIMAL(10,2) | DEFAULT 0.00 |
| `max_discount_amount` | DECIMAL(10,2) | NULL |
| `valid_from` | DATETIME | NOT NULL |
| `valid_until` | DATETIME | NOT NULL |
| `usage_limit` | INT | DEFAULT 1000 |
| `used_count` | INT | DEFAULT 0 |
| `is_active` | TINYINT(1) | DEFAULT 1 |
| `created_at` | TIMESTAMP | Timestamp field |

**Indexes:**
- `idx_coupons_code_active`

### 2.9 `orders`

Stores customer order information, delivery details, pricing, payment information, and order status.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `order_number` | VARCHAR(30) | NOT NULL, UNIQUE |
| `customer_id` | INT | NOT NULL, FK → `customers.id`, ON DELETE RESTRICT |
| `address_id` | INT | NULL, FK → `addresses.id`, ON DELETE SET NULL |
| `delivery_recipient` | VARCHAR(100) | NOT NULL |
| `delivery_phone` | VARCHAR(20) | NOT NULL |
| `delivery_address_snapshot` | TEXT | NOT NULL |
| `subtotal` | DECIMAL(10,2) | Pricing field |
| `discount_amount` | DECIMAL(10,2) | Pricing field |
| `delivery_fee` | DECIMAL(10,2) | Pricing field |
| `tax_amount` | DECIMAL(10,2) | Pricing field |
| `total_amount` | DECIMAL(10,2) | Pricing field |
| `coupon_code` | VARCHAR(40) | NULL |
| `payment_method` | ENUM('COD','SIMULATED_ONLINE') | Payment method |
| `payment_status` | ENUM('PENDING','SIMULATED_PAID','REFUNDED') | Payment status |
| `order_status` | ENUM('PLACED','ACCEPTED','PREPARING','OUT_FOR_DELIVERY','DELIVERED','CANCELLED') | Order status |
| `special_instructions` | VARCHAR(300) | NULL |
| `cancellation_reason` | VARCHAR(255) | NULL |
| `created_at` | TIMESTAMP | Timestamp field |
| `updated_at` | TIMESTAMP | Timestamp field |

**Foreign Keys:**

- `customer_id` references `customers(id)` with `ON DELETE RESTRICT`.
- `address_id` references `addresses(id)` with `ON DELETE SET NULL`.

**Indexes:**
- `idx_orders_customer_created`
- `idx_orders_status`
- `idx_orders_number`

### 2.10 `order_items`

Stores individual food items belonging to an order, including snapshots of product details at purchase time.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `order_id` | INT | NOT NULL, FK → `orders.id`, ON DELETE CASCADE |
| `food_item_id` | INT | NULL, FK → `food_items.id`, ON DELETE SET NULL |
| `food_name_snapshot` | VARCHAR(140) | NOT NULL |
| `unit_price` | DECIMAL(10,2) | NOT NULL |
| `quantity` | INT | NOT NULL |
| `line_total` | DECIMAL(10,2) | NOT NULL |
| `is_veg_snapshot` | TINYINT(1) | DEFAULT 1 |

**Foreign Keys:**

- `order_id` references `orders(id)` with `ON DELETE CASCADE`.
- `food_item_id` references `food_items(id)` with `ON DELETE SET NULL`.

**Indexes:**
- `idx_order_items_order`

### 2.11 `favorites`

Stores food items saved by customers in their wishlists.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `customer_id` | INT | NOT NULL, FK → `customers.id`, ON DELETE CASCADE |
| `food_item_id` | INT | NOT NULL, FK → `food_items.id`, ON DELETE CASCADE |
| `created_at` | TIMESTAMP | Timestamp field |

**Foreign Keys:**

- `customer_id` references `customers(id)` with `ON DELETE CASCADE`.
- `food_item_id` references `food_items(id)` with `ON DELETE CASCADE`.

**Unique Constraint:**

- (`customer_id`, `food_item_id`)

Prevents customers from saving the same food item more than once.

### 2.12 `reviews`

Stores customer reviews and ratings for food items.

| Column | Data Type | Constraints / Default |
|---|---|---|
| `id` | INT | Primary Key, AUTO_INCREMENT |
| `customer_id` | INT | NOT NULL, FK → `customers.id`, ON DELETE CASCADE |
| `food_item_id` | INT | NOT NULL, FK → `food_items.id`, ON DELETE CASCADE |
| `rating` | INT | NOT NULL, CHECK (`rating` BETWEEN 1 AND 5) |
| `comment` | VARCHAR(500) | NOT NULL |
| `created_at` | TIMESTAMP | Timestamp field |

**Foreign Keys:**

- `customer_id` references `customers(id)` with `ON DELETE CASCADE`.
- `food_item_id` references `food_items(id)` with `ON DELETE CASCADE`.

**Indexes:**
- `idx_reviews_food`

---

## 3. Foreign-Key Relationships

The following table summarizes the foreign-key relationships defined in the database.

| Child Table | Child Column | Parent Table | Parent Column | ON DELETE |
|---|---|---|---|---|
| `addresses` | `customer_id` | `customers` | `id` | CASCADE |
| `food_items` | `category_id` | `categories` | `id` | RESTRICT |
| `carts` | `customer_id` | `customers` | `id` | CASCADE |
| `cart_items` | `cart_id` | `carts` | `id` | CASCADE |
| `cart_items` | `food_item_id` | `food_items` | `id` | CASCADE |
| `orders` | `customer_id` | `customers` | `id` | RESTRICT |
| `orders` | `address_id` | `addresses` | `id` | SET NULL |
| `order_items` | `order_id` | `orders` | `id` | CASCADE |
| `order_items` | `food_item_id` | `food_items` | `id` | SET NULL |
| `favorites` | `customer_id` | `customers` | `id` | CASCADE |
| `favorites` | `food_item_id` | `food_items` | `id` | CASCADE |
| `reviews` | `customer_id` | `customers` | `id` | CASCADE |
| `reviews` | `food_item_id` | `food_items` | `id` | CASCADE |

---

## 4. Seed Data

The supplied SQL initialization script inserts the following sample records:

| Table | Seed Records |
|---|---:|
| `admins` | 1 |
| `customers` | 2 |
| `addresses` | 3 |
| `categories` | 6 |
| `food_items` | 14 |
| `coupons` | 3 |
| `reviews` | 8 |
| `orders` | 3 |
| `order_items` | 6 |
| `favorites` | 3 |

The seed data provides sample accounts and application records for development and demonstration.

---

## 5. Important Database Safety Warning

The SQL file `database/foodiehub.sql` is a **full reset-and-seed script**, not a non-destructive database migration.

It disables foreign-key checks and drops the 12 application tables before recreating them.

**Do not execute this script against a database containing data that must be preserved.**

The SQL script also includes demo account credentials. These credentials are intended for development and demonstration only. Change them before any shared or public deployment.

---

## 6. Schema Observations for the V1 Audit

The following observations describe the supplied database design:

1. **Coupon relationships:** The `coupons` table has no declared foreign-key relationship to `carts` or `orders`. Coupon codes are stored as text in those tables.

2. **Administrator independence:** The `admins` table is independent of the `customers` table.

3. **One cart per customer:** The UNIQUE constraint on `carts.customer_id` enforces at most one cart per customer.

4. **Duplicate prevention:** The unique constraints on `cart_items` and `favorites` prevent duplicate parent-child pairs.

5. **Order snapshots:** Snapshot columns in `orders` and `order_items` preserve delivery and product details at the time of ordering.

6. **Application-side validation:** The schema does not declare CHECK constraints for positive quantities, non-negative prices, or coupon date ranges. Application-side validation should therefore be reviewed during the V1 code audit.

---

## 7. Related Documentation

| Document | Description |
|---|---|
| [ER Diagram](ER_DIAGRAM.md) | Visual representation of database entities and relationships |
| [SQL Source](../../database/foodiehub.sql) | Database creation and seed-data script |
| [Architecture](../architecture/ARCHITECTURE.md) | Application architecture and component organization |

---

**Database:** `foodiehub`  
**Project:** FoodieHub V1  
**Database Engine:** MySQL 8.4 / InnoDB
