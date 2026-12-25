# ðŸ” FoodieHub

### Smart Food Ordering and Restaurant Management Platform

A full-stack Java web application for discovering food, managing shopping carts, applying coupons, placing and tracking orders, and administering restaurant operations.

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Servlets-4.0-blue" alt="Servlets 4.0"/>
  <img src="https://img.shields.io/badge/MySQL-8.4-blue?logo=mysql" alt="MySQL 8.4"/>
  <img src="https://img.shields.io/badge/Maven-3.x-C71A36?logo=apachemaven" alt="Maven"/>
  <img src="https://img.shields.io/badge/Tomcat-9-F8DC75?logo=apachetomcat" alt="Tomcat 9"/>
</p>

---

## ðŸ“Œ Table of Contents

- [Project Overview](#-project-overview)
- [Project Objectives](#-project-objectives)
- [Key Features](#-key-features)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Project Structure](#-project-structure)
- [Database Design](#-database-design)
- [Getting Started](#-getting-started)
- [Database Configuration](#-database-configuration)
- [Running the Application](#-running-the-application)
- [Application URLs](#-application-urls)
- [Testing](#-testing)
- [Security](#-security)
- [Payment Simulation](#-payment-simulation)
- [Application Screenshots](#-application-screenshots)
- [Future Enhancements](#-future-enhancements)
- [Author](#-author)

---

## ðŸš€ Project Overview

FoodieHub is a full-stack Java web application designed to provide an integrated online food ordering and restaurant management experience.

The application follows a layered **Model-View-Controller (MVC)** and **Data Access Object (DAO)** architecture. It uses Java Servlets and JSP for request handling and presentation, JDBC for database connectivity, and MySQL for persistent storage.

FoodieHub provides two primary interfaces:

- **Customer Storefront:** Allows customers to explore dishes, manage carts, apply coupons, place orders, save favourites, and track deliveries.
- **Admin Dashboard:** Allows administrators to manage food items, categories, orders, coupons, customers, and reviews through a role-protected interface.

## ðŸŽ¯ Project Objectives

- Develop a complete online food ordering application using Java web technologies.
- Provide customers with a convenient food discovery and ordering experience.
- Implement secure authentication and role-based access control.
- Maintain persistent customer, cart, and order information using MySQL.
- Implement reliable order processing using JDBC transactions.
- Provide administrators with centralized restaurant management and dashboard analytics.
- Apply layered architecture and maintainable coding practices.

## âœ¨ Key Features

### ðŸ‘¤ Customer Module

- Customer registration, login, logout, and session management.
- Optional signed Remember-Me cookies.
- Profile editing and secure password updates.
- Multiple delivery address management.
- Dynamic homepage featuring categories, offers, featured dishes, best sellers, and reviews.
- Menu browsing with keyword search and category filtering.
- Vegetarian and non-vegetarian filtering.
- Sorting by price, popularity, and ratings.
- Pagination and individual food detail pages.
- Persistent MySQL-backed shopping cart.
- AJAX-based add-to-cart and quantity updates.
- Coupon validation and discount calculation.
- Checkout with saved delivery addresses.
- Cash on Delivery and simulated online payment.
- Order confirmation and order-status tracking.
- Eligible order cancellation and reorder functionality.
- Wishlist and customer review management.

### ðŸ› ï¸ Admin Module

- Role-protected administrator authentication.
- Dashboard with live database statistics.
- Revenue and order analytics using Chart.js.
- Food item creation, editing, deletion, and availability management.
- Featured and bestseller status management.
- Food image upload and preset image selection.
- Category creation, editing, ordering, activation, and deletion.
- Order management and status updates.
- Coupon creation and management.
- Customer account activation and suspension.
- Customer order-count and spending information.
- Customer review moderation.

## ðŸ’» Technology Stack

### Backend
- Java 17
- Java Servlets 4.0
- Servlet Filters
- JDBC

### Frontend
- JSP 2.3
- JSTL 1.2
- HTML5
- CSS3
- JavaScript
- Bootstrap 5.3
- Bootstrap Icons
- Chart.js 4.4

### Database
- MySQL 8.4
- MySQL Connector/J

### Security
- jBCrypt 0.4
- HMAC-SHA256 signed Remember-Me cookies
- PreparedStatements
- Server-side validation
- HTML escaping
- Session-based authentication
- Role-based authorization filters

### Build, Testing and Deployment
- Apache Maven 3.x
- JUnit 5
- Apache Tomcat 9
- Visual Studio Code

### Additional Library
- Gson 2.10.1

## ðŸ—ï¸ System Architecture

FoodieHub uses a layered MVC architecture to separate application responsibilities.

```mermaid
flowchart TD
    A[Customer / Administrator] --> B[Browser Interface]
    B --> C[JSP + HTML + CSS + JavaScript]
    C --> D[Servlets]
    D --> E[Authentication and Authorization Filters]
    E --> F[DAO Layer]
    F --> G[JDBC]
    G --> H[(MySQL Database)]

    D --> I[Model Layer]
    I --> C
```

### Architecture Layers

| Layer | Responsibility |
|---|---|
| Presentation | JSP, JSTL, HTML, CSS and JavaScript |
| Controller | Servlets handling incoming requests |
| Filter | Authentication, authorization and request encoding |
| Model | Java classes representing application entities |
| DAO | Database operations and business data access |
| Database | MySQL storage and relational data management |
| Utility | Database connection, password hashing, validation and cookie utilities |

## ðŸ“ Project Structure

```text
FoodieHub/
â”‚
â”œâ”€â”€ database/
â”‚   â””â”€â”€ foodiehub.sql
â”‚
â”œâ”€â”€ docs/
â”‚   â”œâ”€â”€ architecture/
â”‚   â”‚   â””â”€â”€ ARCHITECTURE.md
â”‚   â”œâ”€â”€ database/
â”‚   â”‚   â”œâ”€â”€ DATABASE_SCHEMA.md
â”‚   â”‚   â””â”€â”€ ER_DIAGRAM.md
â”‚   â”œâ”€â”€ security/
â”‚   â”‚   â””â”€â”€ SECURITY.md
â”‚   â”œâ”€â”€ setup/
â”‚   â”‚   â””â”€â”€ SETUP_GUIDE.md
â”‚   â””â”€â”€ testing/
â”‚       â””â”€â”€ TESTING.md
â”‚
â”œâ”€â”€ screenshots/
â”‚   â”œâ”€â”€ customer/
â”‚   â””â”€â”€ admin/
â”‚
â”œâ”€â”€ src/
â”‚   â”œâ”€â”€ main/
â”‚   â”‚   â”œâ”€â”€ java/com/foodiehub/
â”‚   â”‚   â”‚   â”œâ”€â”€ controller/
â”‚   â”‚   â”‚   â”‚   â””â”€â”€ admin/
â”‚   â”‚   â”‚   â”œâ”€â”€ dao/
â”‚   â”‚   â”‚   â”œâ”€â”€ filter/
â”‚   â”‚   â”‚   â”œâ”€â”€ model/
â”‚   â”‚   â”‚   â””â”€â”€ util/
â”‚   â”‚   â”‚
â”‚   â”‚   â”œâ”€â”€ resources/
â”‚   â”‚   â”‚   â””â”€â”€ db.properties.example
â”‚   â”‚   â”‚
â”‚   â”‚   â””â”€â”€ webapp/
â”‚   â”‚       â”œâ”€â”€ assets/
â”‚   â”‚       â”œâ”€â”€ WEB-INF/
â”‚   â”‚       â”‚   â””â”€â”€ views/
â”‚   â”‚       â””â”€â”€ index.jsp
â”‚   â”‚
â”‚   â””â”€â”€ test/
â”‚       â””â”€â”€ java/com/foodiehub/util/
â”‚           â””â”€â”€ SecurityAndValidationTest.java
â”‚
â”œâ”€â”€ .gitignore
â”œâ”€â”€ pom.xml
â””â”€â”€ README.md
```

## ðŸ—„ï¸ Database Design

FoodieHub uses a relational MySQL database named `foodiehub`, consisting of 12 tables.

| Table | Purpose |
|---|---|
| `customers` | Customer account information |
| `admins` | Administrator accounts |
| `addresses` | Customer delivery addresses |
| `categories` | Food categories |
| `food_items` | Food item information |
| `carts` | Customer shopping carts |
| `cart_items` | Items added to carts |
| `coupons` | Discount coupon information |
| `orders` | Customer order records |
| `order_items` | Individual items within orders |
| `favorites` | Customer wishlist |
| `reviews` | Customer food reviews and ratings |

The database uses InnoDB and foreign-key relationships to maintain relational integrity.

### Database Documentation

- [Database Schema](docs/database/DATABASE_SCHEMA.md)
- [Entity Relationship Diagram](docs/database/ER_DIAGRAM.md)

## âš™ï¸ Getting Started

### Prerequisites

Make sure the following software is installed:

| Software | Requirement |
|---|---|
| JDK | Java 17 |
| Apache Maven | 3.8+ |
| MySQL Server | 8.4 |
| Apache Tomcat | 9.0.x |
| Code Editor | Visual Studio Code recommended |
| Browser | Chrome, Edge or Firefox |

Tomcat 9 is required for this V1 implementation because it uses the `javax.servlet.*` APIs.

Verify Java and Maven:

```powershell
java -version
mvn -version
```

### 1. Clone the Repository

```powershell
git clone https://github.com/charukeerthykumar/FOODIEHUB.git
```

Navigate to the project directory:

```powershell
cd FOODIEHUB
```

### 2. Set Up the Database

1. Start the MySQL Server.
2. Open MySQL Workbench or the MySQL command-line client.
3. Execute the database script:

```sql
SOURCE database/foodiehub.sql;
```

The script creates the `foodiehub` database, its 12 tables, and sample data.

**Note:** The SQL script initializes the database and includes table creation and seed data. Review it before running it against an existing database because it is intended for initialization.

## ðŸ” Database Configuration

The application reads database settings through `DBConnection.java`.

Create a local configuration file by copying:

```text
src/main/resources/db.properties.example
```

to:

```text
src/main/resources/db.properties
```

Update the local configuration:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/foodiehub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

Alternatively, database settings can be supplied using environment variables:

```text
FOODIEHUB_DB_URL
FOODIEHUB_DB_USER
FOODIEHUB_DB_PASSWORD
```

**Important:** Never commit real database credentials. The local `db.properties` file is excluded through `.gitignore`.

## â–¶ï¸ Running the Application

### Using Maven and Apache Tomcat 9 on Windows

**1. Open the project** in Visual Studio Code.

**2. Start MySQL Server** and ensure the `foodiehub` database is available.

**3. Build and test the project:**

```powershell
mvn clean test package
```

**4. Verify the generated WAR file:**

```text
target/FoodieHub.war
```

**5. Start Apache Tomcat 9:**

```powershell
& "C:\Development\Tools\apache-tomcat-9.0.124\bin\startup.bat"
```

**6. Deploy the generated WAR file:**

```powershell
Copy-Item ".\target\FoodieHub.war" "C:\Development\Tools\apache-tomcat-9.0.124\webapps\FoodieHub.war" -Force
```

For a clean redeployment, stop Tomcat first, remove only the old FoodieHub WAR and its expanded application folder, copy the new WAR, and restart Tomcat. Do not remove the database or unrelated Tomcat applications.

**7. Open the application:**

```text
http://localhost:8080/FoodieHub/
```

**8. Stop Tomcat when finished:**

```powershell
& "C:\Development\Tools\apache-tomcat-9.0.124\bin\shutdown.bat"
```

For additional setup details, see [SETUP_GUIDE.md](docs/setup/SETUP_GUIDE.md).

## ðŸŒ Application URLs

Assuming Tomcat is running on port `8080`:

| Page | URL |
|---|---|
| Storefront | `/FoodieHub/` |
| Food Menu | `/FoodieHub/menu` |
| Customer Login | `/FoodieHub/login` |
| Customer Registration | `/FoodieHub/register` |
| Shopping Cart | `/FoodieHub/cart` |
| Checkout | `/FoodieHub/checkout` |
| Order History | `/FoodieHub/orders` |
| Wishlist | `/FoodieHub/favorites` |
| Customer Profile | `/FoodieHub/profile` |
| Admin Login | `/FoodieHub/admin/login` |
| Admin Dashboard | `/FoodieHub/admin/dashboard` |

## ðŸ§ª Testing

FoodieHub includes automated unit tests implemented using JUnit 5.

Run the test suite:

```powershell
mvn test
```

### Automated Test Coverage

The existing `SecurityAndValidationTest.java` covers:

- BCrypt password hashing and verification.
- Remember-Me cookie signing and tamper rejection.
- Email, phone and slug validation.
- HTML XSS escaping.
- Percentage and flat coupon discount calculations.
- Food discount percentage calculations.
- Order lifecycle progress steps.

### Build and Test Commands

| Command | Purpose |
|---|---|
| `mvn clean` | Remove previous build artifacts |
| `mvn compile` | Compile Java source code |
| `mvn test` | Run JUnit tests |
| `mvn clean package` | Build the deployable WAR |
| `mvn clean test package` | Clean, test and package |

Additional information is available in [TESTING.md](docs/testing/TESTING.md).

## Application URLs

Assuming Tomcat runs on port 8080:

| Page | URL |
|---|---|
| Storefront | `http://localhost:8080/FoodieHub/` |
| Food Menu | `/FoodieHub/menu` |
| Customer Login | `/FoodieHub/login` |
| Registration | `/FoodieHub/register` |
| Shopping Cart | `/FoodieHub/cart` |
| Checkout | `/FoodieHub/checkout` |
| Order History | `/FoodieHub/orders` |
| Wishlist | `/FoodieHub/favorites` |
| Profile | `/FoodieHub/profile` |
| Admin Login | `/FoodieHub/admin/login` |
| Admin Dashboard | `/FoodieHub/admin/dashboard` |

## Maven Commands

| Command | Purpose |
|---|---|
| `mvn clean` | Remove previous build artifacts |
| `mvn compile` | Compile Java source code |
| `mvn test` | Run JUnit tests |
| `mvn clean package` | Build the WAR package |
| `mvn clean test package` | Clean, test and package |

## Testing

### Automated Unit Tests

Tests are implemented in `src/test/java/com/foodiehub/util/SecurityAndValidationTest.java` using JUnit 5.

Run the tests using `mvn test`.

Coverage includes password hashing, Remember-Me cookie signing, input validation, HTML escaping, coupon calculations and order lifecycle calculations.

### Manual Functional Verification

The following workflows are intended for manual verification with MySQL and Tomcat running:

- Customer registration, login, profile and address management.
- Menu search, filtering, sorting and pagination.
- Cart operations, coupon validation and checkout.
- Order placement, tracking, cancellation and reorder.
- Wishlist and review management.
- Admin authentication, dashboard and management operations.

See [TESTING.md](docs/testing/TESTING.md) for additional details.

## ðŸ›¡ï¸ Security

Security-related implementation includes:

- BCrypt password hashing.
- JDBC PreparedStatements for parameterized database queries.
- Server-side validation of user inputs.
- HTML output escaping to help prevent XSS.
- Session-based authentication.
- Role-based authorization using servlet filters.
- HMAC-SHA256 signed Remember-Me cookies.
- Server-side coupon and order calculations.
- Transactional order placement.
- Local database configuration excluded from version control.

See [SECURITY.md](docs/security/SECURITY.md) for further details.

## ðŸ’³ Payment Simulation

FoodieHub does not integrate with a live third-party payment gateway and does not process real financial transactions.

The checkout supports:

- **Cash on Delivery (COD):** Places the order with a pending payment status.
- **Simulated Online Payment:** Provides a simulated success, failure and cancellation flow.

The simulated online payment process:

1. Displays a payment simulation confirmation modal.
2. Allows the customer to simulate successful or failed payment.
3. Validates the outcome on the server.
4. Creates the order only when the simulated payment succeeds.
5. Keeps the cart intact when simulated payment fails.
6. Updates the simulated payment status when eligible order cancellation occurs.

No real money is charged.

## ðŸ“¸ Application Screenshots

The following screenshots showcase the customer storefront and administrator dashboard.

### ðŸ‘¤ Customer Interface

#### Homepage

![FoodieHub Homepage Hero](screenshots/customer/01-homepage-hero.png)

![Homepage Categories and Coupons](screenshots/customer/02-homepage-categories-coupons.png)

![Homepage Featured Dishes](screenshots/customer/03-homepage-featured-dishes.png)

![Homepage Bestsellers](screenshots/customer/04-homepage-bestsellers.png)

![Homepage Benefits and Reviews](screenshots/customer/05-homepage-benefits-reviews.png)

#### Menu and Food Discovery

![Menu Overview](screenshots/customer/06-menu-overview.png)

![Menu Dishes Row Two](screenshots/customer/07-menu-dishes-row-two.png)

![Menu Dishes Row Three](screenshots/customer/08-menu-dishes-row-three.png)

![Food Item Details and Review](screenshots/customer/16-food-item-details-review.png)

#### Cart and Checkout

![Shopping Cart and Coupon](screenshots/customer/09-shopping-cart-coupon.png)

![Checkout Order Review](screenshots/customer/10-checkout-order-review.png)

![Order Confirmation and Tracking](screenshots/customer/11-order-confirmation-tracking.png)

#### Customer Account and Orders

![Order Details and Cancellation](screenshots/customer/12-order-details-cancellation.png)

![Customer Wishlist](screenshots/customer/13-customer-wishlist.png)

![Customer Profile and Addresses](screenshots/customer/14-customer-profile-addresses.png)

![Customer Order History](screenshots/customer/15-customer-order-history.png)

### ðŸ› ï¸ Administrator Interface

#### Admin Dashboard

![Admin Dashboard Overview](screenshots/admin/01-admin-dashboard-overview.webp)

![Admin Dashboard Lower Section](screenshots/admin/02-admin-dashboard-lower-section.webp)

#### Restaurant Management

![Order Management](screenshots/admin/03-order-management.webp)

![Food Item Management Form](screenshots/admin/04-food-item-management-form.webp)

![Food Item Management List](screenshots/admin/05-food-item-management-list.webp)

![Category Management](screenshots/admin/06-category-management.webp)

![Coupon Management](screenshots/admin/07-coupon-management.webp)

![Customer Management](screenshots/admin/08-customer-management.webp)

![Reviews Moderation](screenshots/admin/09-reviews-moderation.webp)

## ðŸ”® Future Enhancements

Potential improvements for future versions include:

- Integration with a live payment gateway such as Razorpay or Stripe.
- Real-time order notifications through email, SMS or WebSockets.
- Multi-restaurant and multi-vendor onboarding.
- Delivery partner assignment and map-based tracking.
- Personalized food recommendations based on order history.

## ðŸ‘©â€ðŸ’» Author

**Charukeerthy Kumar**

B.E. Computer Science and Engineering

JSS Science and Technology University

GitHub: [@charukeerthykumar](https://github.com/charukeerthykumar)

---

â­ If you find this project interesting, consider giving the repository a star!
