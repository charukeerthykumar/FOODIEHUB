# FoodieHub — Entity Relationship Diagram

This document describes the database structure and relationships used in FoodieHub V1.

## ER Diagram

```mermaid
erDiagram
    customers ||--o{ addresses : has
    customers ||--o| carts : owns
    carts ||--o{ cart_items : contains
    food_items ||--o{ cart_items : appears_in
    categories ||--o{ food_items : classifies
    customers ||--o{ orders : places
    addresses o|--o{ orders : selected_for
    orders ||--o{ order_items : contains
    food_items o|--o{ order_items : referenced_by
    customers ||--o{ favorites : saves
    food_items ||--o{ favorites : favorited_as
    customers ||--o{ reviews : writes
    food_items ||--o{ reviews : receives

    customers {
        INT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR password_hash
        TINYINT is_active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    admins {
        INT id PK
        VARCHAR full_name
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        TINYINT is_active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    addresses {
        INT id PK
        INT customer_id FK
        VARCHAR label
        VARCHAR recipient_name
        VARCHAR phone
        VARCHAR street_address
        VARCHAR landmark
        VARCHAR city
        VARCHAR state
        VARCHAR postal_code
        TINYINT is_default
        TIMESTAMP created_at
    }

    categories {
        INT id PK
        VARCHAR name UK
        VARCHAR slug UK
        TEXT description
        VARCHAR image_url
        INT display_order
        TINYINT is_active
        TIMESTAMP created_at
    }

    food_items {
        INT id PK
        INT category_id FK
        VARCHAR name
        VARCHAR slug UK
        TEXT description
        DECIMAL price
        DECIMAL original_price
        VARCHAR image_url
        TINYINT is_veg
        TINYINT is_available
        TINYINT is_featured
        TINYINT is_bestseller
        INT prep_time_mins
        INT calories
        DECIMAL rating_avg
        INT review_count
        INT order_count
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    carts {
        INT id PK
        INT customer_id FK, UK
        VARCHAR coupon_code
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    cart_items {
        INT id PK
        INT cart_id FK
        INT food_item_id FK
        INT quantity
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    coupons {
        INT id PK
        VARCHAR code UK
        VARCHAR description
        ENUM discount_type
        DECIMAL discount_value
        DECIMAL min_order_amount
        DECIMAL max_discount_amount
        DATETIME valid_from
        DATETIME valid_until
        INT usage_limit
        INT used_count
        TINYINT is_active
        TIMESTAMP created_at
    }

    orders {
        INT id PK
        VARCHAR order_number UK
        INT customer_id FK
        INT address_id FK
        VARCHAR delivery_recipient
        VARCHAR delivery_phone
        TEXT delivery_address_snapshot
        DECIMAL subtotal
        DECIMAL discount_amount
        DECIMAL delivery_fee
        DECIMAL tax_amount
        DECIMAL total_amount
        VARCHAR coupon_code
        ENUM payment_method
        ENUM payment_status
        ENUM order_status
        TEXT special_instructions
        TEXT cancellation_reason
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    order_items {
        INT id PK
        INT order_id FK
        INT food_item_id FK
        VARCHAR food_name_snapshot
        DECIMAL unit_price
        INT quantity
        DECIMAL line_total
        TINYINT is_veg_snapshot
    }

    favorites {
        INT id PK
        INT customer_id FK
        INT food_item_id FK
        TIMESTAMP created_at
    }

    reviews {
        INT id PK
        INT customer_id FK
        INT food_item_id FK
        INT rating
        VARCHAR comment
        TIMESTAMP created_at
    }
```

## Relationship Description

| Relationship | Cardinality | Description |
|---|---|---|
| customers → addresses | One-to-many | A customer can save multiple delivery addresses. |
| customers → carts | One-to-zero-or-one | A customer can have at most one cart. |
| carts → cart_items | One-to-many | A cart can contain multiple cart items. |
| food_items → cart_items | One-to-many | A food item can appear in multiple carts. |
| categories → food_items | One-to-many | A category can contain multiple food items. |
| customers → orders | One-to-many | A customer can place multiple orders. |
| addresses → orders | One-to-many, optional | An address can be associated with multiple orders. |
| orders → order_items | One-to-many | An order can contain multiple order items. |
| food_items → order_items | One-to-many, optional | An order item can reference a food item. |
| customers → favorites | One-to-many | A customer can save multiple favorite items. |
| food_items → favorites | One-to-many | A food item can be favorited by multiple customers. |
| customers → reviews | One-to-many | A customer can write multiple reviews. |
| food_items → reviews | One-to-many | A food item can receive multiple reviews. |

## Important Database Notes

- `customers` stores customer account information.
- `admins` stores administrator account information and is independent of the customer table.
- `carts.customer_id` is unique, allowing at most one cart per customer.
- `cart_items` prevents duplicate entries for the same cart and food item through a composite unique constraint.
- `orders` stores order and delivery information, including a delivery address snapshot.
- `order_items` stores food name and price snapshots so historical order details remain available if a food item changes.
- `addresses` and `food_items` can be set to `NULL` in related order records when their referenced records are deleted, according to the database foreign-key rules.
- `coupons` is an independent table. Coupon codes stored in carts and orders are not foreign-key relationships.
- `admins` and `coupons` have no foreign-key relationships with the other tables in this schema.

## Key Legend

### Column Constraints

| Marker | Meaning |
|---|---|
| PK | Primary Key — uniquely identifies each record. |
| FK | Foreign Key — references a key in another table. |
| UK | Unique Key — prevents duplicate values. |

### Relationship Cardinality

| Mermaid notation | Meaning |
|---|---|
| `||` | Exactly one |
| `o|` | Zero or one |
| `|{` | One or many |
| `o{` | Zero or many |

### Relationship Examples

| Mermaid relationship | Interpretation |
|---|---|
| `A ||--|| B` | One-to-one |
| `A ||--o| B` | One-to-zero-or-one |
| `A ||--|{ B` | One-to-one-or-many |
| `A ||--o{ B` | One-to-zero-or-many |
| `A o|--o{ B` | Zero-or-one to zero-or-many |

**Notation:** `o` means zero, `|` means one, and `{` means many. These symbols describe the minimum and maximum number of related records at each end of a relationship.
---

**Note:** This ER diagram represents the FoodieHub V1 database design. Refer to [`DATABASE_SCHEMA.md`](DATABASE_SCHEMA.md) and [`foodiehub.sql`](../../database/foodiehub.sql) for the detailed schema and SQL definitions.
