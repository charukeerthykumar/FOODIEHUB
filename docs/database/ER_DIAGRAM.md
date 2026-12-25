# FoodieHub Database ER Diagram

The diagram below reflects the foreign keys declared in `database/foodiehub.sql`.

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
        VARCHAR email UK
        VARCHAR full_name
        VARCHAR phone
        VARCHAR password_hash
        TINYINT is_active
    }
    admins {
        INT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
        TINYINT is_active
    }
    addresses {
        INT id PK
        INT customer_id FK
        VARCHAR recipient_name
        VARCHAR phone
        VARCHAR street_address
        VARCHAR city
        VARCHAR state
        VARCHAR postal_code
    }
    categories {
        INT id PK
        VARCHAR name UK
        VARCHAR slug UK
        VARCHAR description
        VARCHAR image_url
        INT display_order
        TINYINT is_active
    }
    food_items {
        INT id PK
        INT category_id FK
        VARCHAR name
        VARCHAR slug UK
        DECIMAL price
        TINYINT is_veg
        TINYINT is_available
        DECIMAL rating_avg
        INT review_count
    }
    carts {
        INT id PK
        INT customer_id FK_UK
        VARCHAR coupon_code
    }
    cart_items {
        INT id PK
        INT cart_id FK
        INT food_item_id FK
        INT quantity
    }
    coupons {
        INT id PK
        VARCHAR code UK
        ENUM discount_type
        DECIMAL discount_value
        DATETIME valid_from
        DATETIME valid_until
        INT usage_limit
        INT used_count
        TINYINT is_active
    }
    orders {
        INT id PK
        VARCHAR order_number UK
        INT customer_id FK
        INT address_id FK
        DECIMAL subtotal
        DECIMAL discount_amount
        DECIMAL delivery_fee
        DECIMAL tax_amount
        DECIMAL total_amount
        ENUM payment_method
        ENUM payment_status
        ENUM order_status
    }
    order_items {
        INT id PK
        INT order_id FK
        INT food_item_id FK
        VARCHAR food_name_snapshot
        DECIMAL unit_price
        INT quantity
        DECIMAL line_total
    }
    favorites {
        INT id PK
        INT customer_id FK
        INT food_item_id FK
    }
    reviews {
        INT id PK
        INT customer_id FK
        INT food_item_id FK
        INT rating
        VARCHAR comment
    }
```

## Relationship notes

- A customer can have many addresses and orders.
- Each customer can have at most one cart (`carts.customer_id` is unique).
- A cart contains cart items; each cart item references a food item.
- Each food item belongs to one category.
- An order references a customer and may reference an address. If an address is deleted, `orders.address_id` becomes NULL; the order also stores a delivery-address snapshot.
- An order has order-item rows. Deleting an order cascades to its order items.
- If a food item is deleted, an order item's `food_item_id` becomes NULL, preserving its name and price snapshot.
- Customers can favorite and review food items.
- `admins` and `coupons` have no declared foreign-key relationships in this schema. Coupon codes are stored as text in carts and orders.

The diagram shows database-declared relationships only. Application-level rules may add behavior not represented by foreign keys.
