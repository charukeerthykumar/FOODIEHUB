# FoodieHub

Smart Food Ordering and Restaurant Management Platform built with Java 17, Java Servlets, JSP, JDBC, MySQL, Maven, and Apache Tomcat 9.

## Project Overview

FoodieHub is a full-stack Java web application designed for online food discovery, cart and coupon management, order placement, order-status tracking, and restaurant administration. The application follows a layered Model-View-Controller (MVC) and Data Access Object (DAO) architecture using `javax.servlet.*` APIs compatible with Apache Tomcat 9.

Customers browse categorized dishes, filter and search the menu, manage a persistent MySQL-backed cart, apply server-validated discount coupons, place orders using atomic JDBC transactions, manage delivery addresses, save favorites, submit reviews, and track order progression. Administrators sign in to a role-protected portal to view real-time MySQL metrics and Chart.js analytics, manage food items and categories, update order statuses, manage coupons, moderate reviews, and manage customer accounts.

## Problem Statement

Manual and phone-based food ordering workflows often lead to order inaccuracies, inconsistent pricing, lack of visibility into order status, and scattered restaurant administration. Simple web prototypes frequently mix SQL queries inside JSP pages, trust client-submitted prices, or lack proper role-based authorization. FoodieHub addresses these gaps by separating presentation (JSP + JSTL), request routing (Servlets + Filters), data persistence (DAO + JDBC `PreparedStatement`), and relational storage (MySQL) with server-side validation and transactional order processing.

## Proposed Solution

FoodieHub provides two integrated interfaces backed by a normalized 12-table MySQL database (`foodiehub`):

- A customer-facing storefront with secure registration/login, search and dietary filters, persistent cart, coupon redemption, checkout, order tracking, wishlist, reviews, and profile/address management.
- A role-protected admin dashboard that aggregates live MySQL statistics and provides full CRUD management over menu items, categories, orders, coupons, customers, and reviews.

## Features

### Customer Features

- Registration, login, logout, session regeneration, and optional signed Remember-Me cookies
- Profile editing, secure password updates (BCrypt), and multiple delivery address management
- Dynamic home storefront with popular categories, active coupon offers, featured dishes, best sellers, and customer reviews
- Menu browsing with keyword search, category filter, vegetarian/non-vegetarian filter, price/popularity/rating sorting, and pagination
- Dish detail pages with prep time, calorie details, ratings, and customer review submission
- Wishlist (favorites) toggle and saved favorites view
- Persistent MySQL-backed cart with AJAX add-to-cart, quantity updates, item removal, coupon validation, delivery fee calculation (free above Rs. 499), and 5% GST computation on the server
- Checkout supporting saved delivery addresses, Cash on Delivery (COD), and an explicit Payment Simulation (`SIMULATED_ONLINE`) modal that verifies simulated success or failure before creating an order (no real payment gateway or charges)
- Transactional order placement (`OrderDAO.placeOrder`) with unique order numbers (`FH-YYYY-XXXXXX`), order confirmation, 5-stage order status tracking (`PLACED`, `ACCEPTED`, `PREPARING`, `OUT_FOR_DELIVERY`, `DELIVERED`), eligible order cancellation, and one-click reorder

### Admin Features

- Role-protected admin login (`/admin/login`) enforced server-side by `AdminFilter`
- Live dashboard KPIs (total revenue, total orders, pending/delivered counts, customer count, menu count) and Chart.js charts (7-day revenue trend, order status distribution, category sales)
- Food item management: create, edit, delete, toggle availability/featured/bestseller status, set veg/non-veg classification, and upload custom images or choose preset food images
- Category management: create, edit, reorder, activate/hide, and delete categories
- Order management: filter orders by status, inspect full order and delivery details, update order lifecycle status, and record cancellation reasons
- Coupon management: create percentage or flat coupons, toggle active status, and delete coupons
- Customer management: view customer order counts and total spend, activate or suspend accounts
- Review moderation: view customer reviews and delete reviews with automatic dish rating recalculation

## Technology Stack

- Backend Language: Java 17 (Oracle JDK 17)
- Web Layer: Java Servlets 4.0 (`javax.servlet.*`, `javax.servlet.http.*`), Servlet Filters, `ServletContextListener`
- View Layer: JavaServer Pages (JSP 2.3), JSTL 1.2, HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4
- Data Access: JDBC with `PreparedStatement` and atomic transactions
- Database: MySQL 8.4 (`foodiehub` schema)
- Security: jBCrypt 0.4 password hashing, HMAC-SHA256 signed Remember-Me cookies, HTML escaping (`EscapeUtil`), session-based auth and role filters
- JSON Serialization: Gson 2.10.1
- Build & Testing: Apache Maven 3.x (WAR packaging), JUnit 5 (`junit-jupiter` 5.10.2)
- Application Server: Apache Tomcat 9

## System Requirements

- Java Development Kit (JDK) 17
- Apache Maven 3.8+
- MySQL Server 8.4 (and MySQL Workbench or MySQL CLI)
- Apache Tomcat 9.0.x (Tomcat 9 is required because the project uses `javax.servlet.*`)
- Visual Studio Code (recommended)
- Modern web browser (Chrome, Edge, or Firefox)

Verify Java and Maven in a terminal before building:

```bash
java -version
mvn -version
```

## Project Structure

```text
FoodieHub/
├── pom.xml
├── README.md
├── .gitignore
├── database/
│   └── foodiehub.sql
└── src/
    ├── main/
    │   ├── java/com/foodiehub/
    │   │   ├── controller/
    │   │   │   ├── AuthServlet.java
    │   │   │   ├── CartServlet.java
    │   │   │   ├── CheckoutServlet.java
    │   │   │   ├── FavoriteServlet.java
    │   │   │   ├── FoodDetailServlet.java
    │   │   │   ├── HomeServlet.java
    │   │   │   ├── MenuServlet.java
    │   │   │   ├── OrderServlet.java
    │   │   │   ├── ProfileServlet.java
    │   │   │   ├── ReviewServlet.java
    │   │   │   └── admin/
    │   │   │       ├── AdminAuthServlet.java
    │   │   │       ├── AdminCategoryServlet.java
    │   │   │       ├── AdminCouponServlet.java
    │   │   │       ├── AdminCustomerServlet.java
    │   │   │       ├── AdminDashboardServlet.java
    │   │   │       ├── AdminFoodServlet.java
    │   │   │       ├── AdminOrderServlet.java
    │   │       │       └── AdminReviewServlet.java
    │   │   ├── dao/
    │   │   │   ├── AddressDAO.java
    │   │   │   ├── AdminDAO.java
    │   │   │   ├── CartDAO.java
    │   │   │   ├── CategoryDAO.java
    │   │   │   ├── CouponDAO.java
    │   │   │   ├── CustomerDAO.java
    │   │   │   ├── DashboardDAO.java
    │   │   │   ├── FavoriteDAO.java
    │   │   │   ├── FoodItemDAO.java
    │   │   │   ├── OrderDAO.java
    │   │   │   └── ReviewDAO.java
    │   │   ├── filter/
    │   │   │   ├── AdminFilter.java
    │   │   │   ├── AuthFilter.java
    │   │   │   └── EncodingFilter.java
    │   │   ├── model/
    │   │   │   ├── Address.java
    │   │   │   ├── Admin.java
    │   │   │   ├── CartItem.java
    │   │   │   ├── Category.java
    │   │   │   ├── Coupon.java
    │   │   │   ├── Customer.java
    │   │   │   ├── DashboardStats.java
    │   │   │   ├── FoodItem.java
    │   │   │   ├── Order.java
    │   │   │   ├── OrderItem.java
    │   │   │   └── Review.java
    │   │   └── util/
    │   │       ├── AppStartupListener.java
    │   │       ├── CookieUtil.java
    │   │       ├── DBConnection.java
    │   │       ├── EscapeUtil.java
    │   │       ├── PasswordUtil.java
    │   │       └── ValidationUtil.java
    │   ├── resources/
    │   │   ├── db.properties.example
    │   │   └── db.properties (local configuration, git-ignored)
    │   └── webapp/
    │       ├── index.jsp
    │       ├── assets/
    │       │   ├── css/style.css
    │       │   ├── js/app.js
    │       │   └── images/
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── views/
    │               ├── home.jsp
    │               ├── menu.jsp
    │               ├── food-detail.jsp
    │               ├── auth/
    │               ├── customer/
    │               ├── admin/
    │               ├── common/
    │               └── error/
    └── test/
        └── java/com/foodiehub/util/
            └── SecurityAndValidationTest.java
```

## Database Setup

The schema and sample seed script is located at `database/foodiehub.sql`.

Tables created in the `foodiehub` database:
1. `customers`
2. `admins`
3. `addresses`
4. `categories`
5. `food_items`
6. `carts`
7. `cart_items`
8. `coupons`
9. `orders`
10. `order_items`
11. `favorites`
12. `reviews`

To initialize the database:
1. Start MySQL Server.
2. Open MySQL Workbench or the MySQL command-line client.
3. Run `database/foodiehub.sql` (for example in MySQL CLI: `SOURCE database/foodiehub.sql;`).

This creates the `foodiehub` database, all 12 tables with foreign keys and indexes, 6 categories, 14 dishes, 3 coupons (`WELCOME20`, `FEAST100`, `FOODIE50`), sample reviews, sample orders, and seeded demo accounts.

## Database Configuration

Database connection settings are read by `com.foodiehub.util.DBConnection` from `src/main/resources/db.properties` and can also be overridden with environment variables (`FOODIEHUB_DB_URL`, `FOODIEHUB_DB_USER`, `FOODIEHUB_DB_PASSWORD`).

1. Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties`.
2. Update the file with your local MySQL credentials:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/foodiehub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

Do not commit `src/main/resources/db.properties` with real credentials to version control (it is excluded in `.gitignore`).

## Installation and Setup

1. Ensure JDK 17, Apache Maven, MySQL Server 8.4, and Apache Tomcat 9 are installed.
2. Import `database/foodiehub.sql` into MySQL.
3. Create `src/main/resources/db.properties` from `src/main/resources/db.properties.example` with your MySQL username and password.
4. Build the WAR package using Maven from the `FoodieHub` folder (where `pom.xml` is located).

## Running the Project

### Using VS Code, Maven, and Apache Tomcat 9 (Windows)

1. Open the `FoodieHub` project folder in Visual Studio Code.
2. Make sure the MySQL 8.4 Windows service (`MySQL84`) is running.
3. Confirm `src/main/resources/db.properties` contains your local database settings. The local file is git-ignored and must not be committed.

   Example connection settings (replace the username and password with your own local credentials):

   ```properties
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/foodiehub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
   db.username=YOUR_MYSQL_USERNAME
   db.password=YOUR_MYSQL_PASSWORD
   ```

4. Open the VS Code PowerShell terminal in the project root and build the WAR:

   ```powershell
   mvn clean test package
   ```

5. Verify that `target/FoodieHub.war` was generated.
6. Start Tomcat (adjust the path if Tomcat is installed elsewhere):

   ```powershell
   & "C:\Development\Tools\apache-tomcat-9.0.124\bin\startup.bat"
   ```

7. Deploy the WAR to Tomcat:

   ```powershell
   Copy-Item ".\target\FoodieHub.war" "C:\Development\Tools\apache-tomcat-9.0.124\webapps\FoodieHub.war" -Force
   ```

   For a clean redeployment, stop Tomcat first, remove the old `webapps\FoodieHub` expanded application folder and old `webapps\FoodieHub.war`, copy the new WAR, and start Tomcat again. Do not delete the MySQL database.

8. Open `http://localhost:8080/FoodieHub/` in your browser.
9. Stop Tomcat when finished:

   ```powershell
   & "C:\Development\Tools\apache-tomcat-9.0.124\bin\shutdown.bat"
   ```

## Application URLs

Assuming Tomcat runs on port 8080 with the `FoodieHub` context path:

- Storefront Home: `http://localhost:8080/FoodieHub/` (or `/home`)
- Food Menu: `http://localhost:8080/FoodieHub/menu`
- Customer Login: `http://localhost:8080/FoodieHub/login`
- Customer Registration: `http://localhost:8080/FoodieHub/register`
- Shopping Cart: `http://localhost:8080/FoodieHub/cart`
- Checkout: `http://localhost:8080/FoodieHub/checkout`
- Order History: `http://localhost:8080/FoodieHub/orders`
- Wishlist: `http://localhost:8080/FoodieHub/favorites`
- Profile & Addresses: `http://localhost:8080/FoodieHub/profile`
- Admin Login: `http://localhost:8080/FoodieHub/admin/login`
- Admin Dashboard: `http://localhost:8080/FoodieHub/admin/dashboard`

## Maven Commands

Run from the `FoodieHub` project root:

- Clean previous build artifacts: `mvn clean`
- Compile source code (Java 17): `mvn compile`
- Run JUnit 5 unit tests: `mvn test`
- Package deployable WAR (`target/FoodieHub.war`): `mvn clean package`
- Run full clean, test, and WAR build: `mvn clean test package`

## Admin Setup

Seeded accounts are included in `database/foodiehub.sql`. On application startup, `AppStartupListener` connects to MySQL and ensures the seeded placeholder hashes are updated to valid BCrypt hashes for the seeded demo credentials:

- Admin Portal (`/admin/login`): username `admin`, password `Admin@123`
- Customer Demo Account (`/login`): email `customer@foodiehub.local`, password `Customer@123`

Change default passwords before any shared or public deployment.

## Testing

### Automated Unit Tests

Unit tests are implemented in `src/test/java/com/foodiehub/util/SecurityAndValidationTest.java` using JUnit 5 (`mvn test`), verifying:
- BCrypt password hashing and verification (`PasswordUtil`)
- HMAC-SHA256 Remember-Me cookie signing and tamper rejection (`CookieUtil`)
- Email/phone/slug validation and HTML XSS escaping (`ValidationUtil`, `EscapeUtil`)
- Percentage and flat coupon discount calculations (`Coupon`)
- Food discount percentage and order lifecycle progress steps (`FoodItem`, `Order`)

### Manual Functional Verification Checklist (Requires Running MySQL + Tomcat 9)

- Customer registration, login, Remember-Me cookie restoration, profile edit, password change, address CRUD, and logout
- Menu search, category filtering, veg/non-veg filtering, price/popularity/rating sorting, and pagination
- AJAX add-to-cart, cart quantity updates, item removal, coupon validation (`WELCOME20`, `FEAST100`, `FOODIE50`), and checkout
- Order placement (`COD` and `SIMULATED_ONLINE` payment simulation: success, failure, and cancel flows), order confirmation, 5-step order status tracking, cancellation, and reorder
- Wishlist toggle and dish review/rating submission
- Admin login, route protection when unauthenticated, dashboard KPIs and Chart.js charts, food CRUD with image upload, category CRUD, order status updates, coupon management, customer activation/suspension, and review moderation

## Payment Simulation

FoodieHub does not connect to a live third-party payment gateway and does not process real financial transactions. At checkout (`/checkout`), customers can select either Cash on Delivery (`COD`) or Simulated Online Payment (`SIMULATED_ONLINE`, labelled Payment Simulation with the notice "This is a simulated payment. No real money will be charged."):

- Selecting `COD` places the order immediately with `payment_method = COD` and `payment_status = PENDING` (updated to `SIMULATED_PAID` when an admin marks the order `DELIVERED`).
- Selecting `SIMULATED_ONLINE` opens a Payment Simulation confirmation modal before order creation:
  - Simulate Successful Payment sends `paymentOutcome=SUCCESS` to `CheckoutServlet`, which validates the server-side cart and creates the order with `payment_status = SIMULATED_PAID`.
  - Simulate Failed Payment sends `paymentOutcome=FAILED`, so `CheckoutServlet` stops before `OrderDAO.placeOrder`, keeps the cart intact, does not mark any order as paid, and redirects back to `/checkout` with an error message.
  - Cancel closes the modal without submitting an order.
  - Cancelling a `SIMULATED_PAID` order updates `payment_status` to `REFUNDED` in MySQL.

## Future Enhancements

- Integration with a live payment gateway (such as Razorpay or Stripe)
- Real-time order notifications via email, SMS, or WebSockets
- Multi-restaurant and multi-vendor onboarding support
- Live delivery partner assignment and map-based tracking
- Personalized dish recommendations based on order history

## Author

Charukeerthy Kumar