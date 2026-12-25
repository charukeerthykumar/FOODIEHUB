# FoodieHub Database Schema

## Overview

- Database: `foodiehub`
- Engine: InnoDB
- Character set: `utf8mb4`
- Collation: `utf8mb4_unicode_ci`
- Tables: 12
- Source: `database/foodiehub.sql`

## Tables and columns

### `customers`
`id` INT PK AUTO_INCREMENT; `full_name` VARCHAR(100) NOT NULL; `email` VARCHAR(150) NOT NULL UNIQUE; `phone` VARCHAR(20) NOT NULL; `password_hash` VARCHAR(255) NOT NULL; `is_active` TINYINT(1) NOT NULL DEFAULT 1; `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP; `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP. Indexes: `idx_customers_email`, `idx_customers_active`.

### `admins`
`id` INT PK AUTO_INCREMENT; `full_name` VARCHAR(100) NOT NULL; `username` VARCHAR(60) NOT NULL UNIQUE; `email` VARCHAR(150) NOT NULL UNIQUE; `password_hash` VARCHAR(255) NOT NULL; `role` VARCHAR(30) NOT NULL DEFAULT 'ADMIN'; `is_active` TINYINT(1) NOT NULL DEFAULT 1; `created_at`, `updated_at` TIMESTAMP fields.

### `addresses`
`id` INT PK AUTO_INCREMENT; `customer_id` INT NOT NULL FK → `customers.id` ON DELETE CASCADE; `label` VARCHAR(50) DEFAULT 'Home'; `recipient_name` VARCHAR(100) NOT NULL; `phone` VARCHAR(20) NOT NULL; `street_address` VARCHAR(255) NOT NULL; `landmark` VARCHAR(150) NULL; `city` VARCHAR(80) NOT NULL; `state` VARCHAR(80) NOT NULL; `postal_code` VARCHAR(20) NOT NULL; `is_default` TINYINT(1) DEFAULT 0; `created_at` TIMESTAMP.

### `categories`
`id` INT PK AUTO_INCREMENT; `name` VARCHAR(80) NOT NULL UNIQUE; `slug` VARCHAR(100) NOT NULL UNIQUE; `description` VARCHAR(255) NULL; `image_url` VARCHAR(255) NULL; `display_order` INT DEFAULT 0; `is_active` TINYINT(1) DEFAULT 1; `created_at` TIMESTAMP. Index: `idx_categories_active_order`.

### `food_items`
`id` INT PK AUTO_INCREMENT; `category_id` INT NOT NULL FK → `categories.id` ON DELETE RESTRICT; `name` VARCHAR(140) NOT NULL; `slug` VARCHAR(160) NOT NULL UNIQUE; `description` TEXT NOT NULL; `price` DECIMAL(10,2) NOT NULL; `original_price` DECIMAL(10,2) NULL; `image_url` VARCHAR(255) NOT NULL; `is_veg`, `is_available` TINYINT(1) DEFAULT 1; `is_featured`, `is_bestseller` TINYINT(1) DEFAULT 0; `prep_time_mins` INT DEFAULT 20; `calories` INT NULL; `rating_avg` DECIMAL(3,2) DEFAULT 4.50; `review_count`, `order_count` INT DEFAULT 0; `created_at`, `updated_at` TIMESTAMP fields. Indexes: `idx_food_category`, `idx_food_available_veg`, `idx_food_featured`, `idx_food_price`, `idx_food_popularity`.

### `carts`
`id` INT PK AUTO_INCREMENT; `customer_id` INT NOT NULL UNIQUE FK → `customers.id` ON DELETE CASCADE; `coupon_code` VARCHAR(40) NULL; `created_at`, `updated_at` TIMESTAMP fields.

### `cart_items`
`id` INT PK AUTO_INCREMENT; `cart_id` INT NOT NULL FK → `carts.id` ON DELETE CASCADE; `food_item_id` INT NOT NULL FK → `food_items.id` ON DELETE CASCADE; `quantity` INT NOT NULL DEFAULT 1; `created_at`, `updated_at` TIMESTAMP fields. Unique key: (`cart_id`, `food_item_id`).

### `coupons`
`id` INT PK AUTO_INCREMENT; `code` VARCHAR(40) NOT NULL UNIQUE; `description` VARCHAR(200) NOT NULL; `discount_type` ENUM('PERCENTAGE','FLAT') DEFAULT 'PERCENTAGE'; `discount_value` DECIMAL(10,2) NOT NULL; `min_order_amount` DECIMAL(10,2) DEFAULT 0.00; `max_discount_amount` DECIMAL(10,2) NULL; `valid_from`, `valid_until` DATETIME NOT NULL; `usage_limit` INT DEFAULT 1000; `used_count` INT DEFAULT 0; `is_active` TINYINT(1) DEFAULT 1; `created_at` TIMESTAMP. Index: `idx_coupons_code_active`.

### `orders`
`id` INT PK AUTO_INCREMENT; `order_number` VARCHAR(30) NOT NULL UNIQUE; `customer_id` INT NOT NULL FK → `customers.id` ON DELETE RESTRICT; `address_id` INT NULL FK → `addresses.id` ON DELETE SET NULL; `delivery_recipient` VARCHAR(100) NOT NULL; `delivery_phone` VARCHAR(20) NOT NULL; `delivery_address_snapshot` TEXT NOT NULL; `subtotal`, `discount_amount`, `delivery_fee`, `tax_amount`, `total_amount` DECIMAL(10,2); `coupon_code` VARCHAR(40) NULL; `payment_method` ENUM('COD','SIMULATED_ONLINE'); `payment_status` ENUM('PENDING','SIMULATED_PAID','REFUNDED'); `order_status` ENUM('PLACED','ACCEPTED','PREPARING','OUT_FOR_DELIVERY','DELIVERED','CANCELLED'); `special_instructions` VARCHAR(300) NULL; `cancellation_reason` VARCHAR(255) NULL; `created_at`, `updated_at` TIMESTAMP fields. Indexes: `idx_orders_customer_created`, `idx_orders_status`, `idx_orders_number`.

### `order_items`
`id` INT PK AUTO_INCREMENT; `order_id` INT NOT NULL FK → `orders.id` ON DELETE CASCADE; `food_item_id` INT NULL FK → `food_items.id` ON DELETE SET NULL; `food_name_snapshot` VARCHAR(140) NOT NULL; `unit_price` DECIMAL(10,2) NOT NULL; `quantity` INT NOT NULL; `line_total` DECIMAL(10,2) NOT NULL; `is_veg_snapshot` TINYINT(1) DEFAULT 1. Index: `idx_order_items_order`.

### `favorites`
`id` INT PK AUTO_INCREMENT; `customer_id` INT NOT NULL FK → `customers.id` ON DELETE CASCADE; `food_item_id` INT NOT NULL FK → `food_items.id` ON DELETE CASCADE; `created_at` TIMESTAMP. Unique key: (`customer_id`, `food_item_id`).

### `reviews`
`id` INT PK AUTO_INCREMENT; `customer_id` INT NOT NULL FK → `customers.id` ON DELETE CASCADE; `food_item_id` INT NOT NULL FK → `food_items.id` ON DELETE CASCADE; `rating` INT NOT NULL CHECK (`rating` BETWEEN 1 AND 5); `comment` VARCHAR(500) NOT NULL; `created_at` TIMESTAMP. Index: `idx_reviews_food`.

## Foreign-key summary

| Child | Column | Parent | Delete behavior |
|---|---|---|---|
| addresses | customer_id | customers.id | CASCADE |
| food_items | category_id | categories.id | RESTRICT |
| carts | customer_id | customers.id | CASCADE |
| cart_items | cart_id | carts.id | CASCADE |
| cart_items | food_item_id | food_items.id | CASCADE |
| orders | customer_id | customers.id | RESTRICT |
| orders | address_id | addresses.id | SET NULL |
| order_items | order_id | orders.id | CASCADE |
| order_items | food_item_id | food_items.id | SET NULL |
| favorites | customer_id | customers.id | CASCADE |
| favorites | food_item_id | food_items.id | CASCADE |
| reviews | customer_id | customers.id | CASCADE |
| reviews | food_item_id | food_items.id | CASCADE |

## Seed data in the supplied SQL script

The script inserts 1 admin, 2 customers, 3 addresses, 6 categories, 14 food items, 3 coupons, 8 reviews, 3 sample orders, 6 order-item rows and 3 favorites.

## Important safety warning

The SQL script is a full reset-and-seed script. It disables foreign-key checks and drops the 12 application tables before recreating them. **Do not run it against a database containing data you need to keep.** It is not a non-destructive migration.

The SQL includes demo account credentials. Treat them as development-only and change them before any shared or public deployment.

## Schema observations for the V1 audit

- `coupons` has no declared foreign key to `carts` or `orders`; coupon codes are stored as text.
- `admins` is independent of `customers`.
- `carts.customer_id` is unique, enforcing at most one cart per customer.
- `cart_items` and `favorites` prevent duplicate parent/child pairs with unique constraints.
- Order and order-item snapshot columns preserve delivery and product details.
- The schema does not declare CHECK constraints for positive quantities, non-negative prices or coupon date ranges. Verify application-side validation during the code audit.

## Related documentation

- ER diagram: `docs/database/ER_DIAGRAM.md`
- SQL source: `database/foodiehub.sql`
