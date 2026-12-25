<img width="2172" height="724" alt="foodiehub-banner png" src="https://github.com/user-attachments/assets/165f5f1a-d6ec-415d-bbfe-06d5ae88e79b" />

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

![Java](https://img.shields.io/badge/Java-17-orange)
![Servlets](https://img.shields.io/badge/Servlets-4.0-blue)
![JSP](https://img.shields.io/badge/JSP-2.3-orange)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Maven](https://img.shields.io/badge/Maven-3.x-red)
![Tomcat](https://img.shields.io/badge/Apache_Tomcat-9-yellow)

# 🍔 FoodieHub

### Smart Food Ordering and Restaurant Management Platform

A full-stack Java web application for online food discovery, shopping cart management, coupon redemption, order placement, delivery tracking, and restaurant administration.

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" alt="Java 17"/>
  <img src="https://img.shields.io/badge/Servlets-4.0-blue" alt="Servlets 4.0"/>
  <img src="https://img.shields.io/badge/JSP-2.3-orange" alt="JSP 2.3"/>
  <img src="https://img.shields.io/badge/MySQL-8.4-blue?logo=mysql" alt="MySQL 8.4"/>
  <img src="https://img.shields.io/badge/Maven-3.x-C71A36?logo=apachemaven" alt="Maven"/>
  <img src="https://img.shields.io/badge/Tomcat-9-F8DC75?logo=apachetomcat" alt="Tomcat 9"/>
</p>

---

## 📌 Table of Contents

- [Project Overview](#-project-overview)
- [Project Objectives](#-project-objectives)
- [Key Features](#-key-features)
  - [Customer Module](#-customer-module)
  - [Admin Module](#-admin-module)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Project Structure](#-project-structure)
- [Database Design](#-database-design)
- [Getting Started](#-getting-started)
- [Database Configuration](#-database-configuration)
- [Running the Application](#-running-the-application)
- [Application URLs](#-application-urls)
- [Maven Commands](#-maven-commands)
- [Testing](#-testing)
- [Security](#-security)
- [Payment Simulation](#-payment-simulation)
- [Application Screenshots](#-application-screenshots)
- [Future Enhancements](#-future-enhancements)
- [Author](#-author)

---

## 🚀 Project Overview

FoodieHub is a full-stack Java web application designed to provide an integrated online food ordering and restaurant management experience.

The application follows a layered **Model-View-Controller (MVC)** and **Data Access Object (DAO)** architecture using Java Servlets, JSP, JDBC, and MySQL. It uses `javax.servlet.*` APIs and is compatible with Apache Tomcat 9.

Customers can explore categorized dishes, search and filter menus, manage a persistent shopping cart, apply discount coupons, place orders, manage delivery addresses, save favourites, submit reviews, and track order progression.

Administrators can access a role-protected dashboard to monitor restaurant statistics and manage food items, categories, orders, coupons, customers, and reviews.

## 🎯 Project Objectives

- Develop a complete online food ordering application using Java web technologies.
- Provide customers with a convenient food discovery and ordering experience.
- Implement secure authentication and role-based access control.
- Maintain persistent customer, cart, and order information using MySQL.
- Implement reliable order processing using JDBC transactions.
- Provide administrators with centralized restaurant management.
- Integrate dashboard analytics for monitoring restaurant operations.
- Apply layered architecture and maintainable coding practices.

## ✨ Key Features

### 👤 Customer Module

- Customer registration, login, logout, session regeneration, and optional signed Remember-Me cookies.
- Profile editing and secure password updates using BCrypt.
- Multiple delivery address management.
- Dynamic homepage featuring popular categories, active coupon offers, featured dishes, best sellers, and customer reviews.
- Menu browsing with keyword search and category filtering.
- Vegetarian and non-vegetarian filtering.
- Sorting by price, popularity, and ratings.
- Pagination and individual food detail pages.
- Wishlist functionality with saved favourites.
- Customer review and rating submission.
- Persistent MySQL-backed shopping cart.
- AJAX-based add-to-cart and quantity updates.
- Item removal and server-side coupon validation.
- Delivery fee calculation, including free delivery above ₹499.
- Server-side 5% GST calculation.
- Checkout with saved delivery addresses.
- Cash on Delivery and simulated online payment.
- Transactional order placement and unique order numbers.
- Order confirmation and five-stage order tracking.
- Eligible order cancellation and one-click reorder.

### 🛠️ Admin Module

- Role-protected administrator authentication.
- Dashboard with live MySQL statistics.
- Revenue and order analytics using Chart.js.
- Food item creation, editing, and deletion.
- Food availability, featured, and bestseller status management.
- Food image upload and preset image selection.
- Vegetarian and non-vegetarian classification.
- Category creation, editing, reordering, activation, and deletion.
- Order management and status updates.
- Cancellation reason management.
- Percentage and flat discount coupon management.
- Customer account activation and suspension.
- Customer order counts and spending information.
- Customer review moderation and dish rating recalculation.

## 💻 Technology Stack

### Backend

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Java Servlets 4.0 | Request handling and application controllers |
| Servlet Filters | Authentication, authorization, and request filtering |
| JDBC | Database connectivity and operations |

### Frontend

| Technology | Purpose |
|---|---|
| JSP 2.3 | Dynamic web pages |
| JSTL 1.2 | JSP presentation logic |
| HTML5 | Page structure |
| CSS3 | Styling |
| JavaScript | Client-side interactions |
| Bootstrap 5.3 | Responsive UI components |
| Bootstrap Icons | Interface icons |
| Chart.js 4.4 | Dashboard analytics |

### Database

| Technology | Purpose |
|---|---|
| MySQL 8.4 | Relational database |
| MySQL Connector/J | Java-MySQL connectivity |

### Security

- jBCrypt 0.4 password hashing.
- HMAC-SHA256 signed Remember-Me cookies.
- JDBC PreparedStatements.
- Server-side input validation.
- HTML output escaping.
- Session-based authentication.
- Role-based authorization filters.

### Build, Testing and Deployment

| Technology | Purpose |
|---|---|
| Apache Maven 3.x | Dependency management and build automation |
| JUnit 5 | Unit testing |
| Apache Tomcat 9 | Application server |
| Gson 2.10.1 | JSON serialization |
| Visual Studio Code | Development environment |

## 🏗️ System Architecture

FoodieHub follows a layered MVC and DAO architecture that separates presentation, request handling, business data access, and database operations.

### Architecture Diagram

```mermaid
flowchart TD
    A[Customer / Administrator] --> B[Browser Interface]
    B --> C[JSP + JSTL + HTML + CSS + JavaScript]
    C --> D[Java Servlets]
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
| Presentation Layer | JSP, JSTL, HTML, CSS and JavaScript |
| Controller Layer | Servlets handling incoming requests |
| Filter Layer | Authentication, authorization and request encoding |
| Model Layer | Java classes representing application entities |
| DAO Layer | Database operations and data access |
| Database Layer | MySQL storage and relational data management |
| Utility Layer | Database connections, password hashing, validation and cookie utilities |

For additional architectural details, see [ARCHITECTURE.md](docs/architecture/ARCHITECTURE.md).

## 📁 Project Structure

```text
FoodieHub/
│
├── database/
│   └── foodiehub.sql
│
├── docs/
│   ├── architecture/
│   │   └── ARCHITECTURE.md
│   ├── database/
│   │   ├── DATABASE_SCHEMA.md
│   │   └── ER_DIAGRAM.md
│   ├── security/
│   │   └── SECURITY.md
│   ├── setup/
│   │   └── SETUP_GUIDE.md
│   └── testing/
│       └── TESTING.md
│
├── screenshots/
│   ├── admin/
│   └── customer/
│
├── src/
│   ├── main/
│   │   ├── java/com/foodiehub/
│   │   │   ├── controller/
│   │   │   │   └── admin/
│   │   │   ├── dao/
│   │   │   ├── filter/
│   │   │   ├── model/
│   │   │   └── util/
│   │   │
│   │   ├── resources/
│   │   │   └── db.properties.example
│   │   │
│   │   └── webapp/
│   │       ├── assets/
│   │       ├── WEB-INF/
│   │       │   └── views/
│   │       └── index.jsp
│   │
│   └── test/
│       └── java/com/foodiehub/util/
│           └── SecurityAndValidationTest.java
│
├── .gitignore
├── pom.xml
└── README.md
```

## 🗄️ Database Design

FoodieHub uses a relational MySQL database named `foodiehub`, consisting of 12 tables.

| Table | Description |
|---|---|
| `customers` | Customer account information |
| `admins` | Administrator accounts |
| `addresses` | Customer delivery addresses |
| `categories` | Food categories |
| `food_items` | Food item information |
| `carts` | Customer shopping carts |
| `cart_items` | Items added to shopping carts |
| `coupons` | Discount coupon information |
| `orders` | Customer order records |
| `order_items` | Individual items within orders |
| `favorites` | Customer wishlist |
| `reviews` | Customer reviews and ratings |

The database uses InnoDB and foreign-key relationships to maintain relational integrity.

### Database Documentation

- [Database Schema](docs/database/DATABASE_SCHEMA.md)
- [Entity Relationship Diagram](docs/database/ER_DIAGRAM.md)

## ⚙️ Getting Started

### Prerequisites

Ensure that the following software is installed:

| Software | Requirement |
|---|---|
| Java Development Kit | JDK 17 |
| Apache Maven | 3.8+ |
| MySQL Server | 8.4 |
| Apache Tomcat | 9.0.x |
| Code Editor | Visual Studio Code recommended |
| Web Browser | Chrome, Edge or Firefox |

**Important:** Tomcat 9 is required for this V1 implementation because the project uses `javax.servlet.*` APIs.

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
3. Execute the database initialization script:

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

Update the local configuration with your MySQL credentials:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/foodiehub?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
db.username=YOUR_MYSQL_USERNAME
db.password=YOUR_MYSQL_PASSWORD
```

Alternatively, database configuration can be supplied through environment variables:

```text
FOODIEHUB_DB_DRIVER
FOODIEHUB_DB_URL
FOODIEHUB_DB_USER
FOODIEHUB_DB_PASSWORD
```

**Security reminder:** Never commit real database credentials to GitHub. The local `db.properties` file is excluded through `.gitignore`, while `db.properties.example` is tracked.

## ▶️ Running the Application

### Using Maven and Apache Tomcat 9 on Windows

**1. Open the project** in Visual Studio Code.

**2. Start MySQL Server** and ensure the `foodiehub` database is available.

**3. Build and test the project:**

```powershell
mvn clean test package
```

5. Verify that Maven generated:

```text
target/FoodieHub.war
```

6. Start Apache Tomcat 9. Adjust the path if Tomcat is installed elsewhere:

```powershell
& "C:\Development\Tools\apache-tomcat-9.0.124\bin\startup.bat"
```

7. Deploy the generated WAR file:

```powershell
Copy-Item ".\target\FoodieHub.war" "C:\Development\Tools\apache-tomcat-9.0.124\webapps\FoodieHub.war" -Force
```

For a clean redeployment, stop Tomcat first, remove only the old FoodieHub WAR and its expanded application folder, copy the new WAR, and restart Tomcat. Do not remove the database or unrelated Tomcat applications.

**7. Open the application:**

```text
http://localhost:8080/FoodieHub/
```

9. Stop Tomcat when finished:

```powershell
& "C:\Development\Tools\apache-tomcat-9.0.124\bin\shutdown.bat"
```

For additional installation details, see [SETUP_GUIDE.md](docs/setup/SETUP_GUIDE.md).

## 🌐 Application URLs

Assuming Tomcat runs on port `8080` with the `FoodieHub` context path:

| Page | URL |
|---|---|
| Storefront Home | `http://localhost:8080/FoodieHub/` |
| Food Menu | `/FoodieHub/menu` |
| Customer Login | `/FoodieHub/login` |
| Customer Registration | `/FoodieHub/register` |
| Shopping Cart | `/FoodieHub/cart` |
| Checkout | `/FoodieHub/checkout` |
| Order History | `/FoodieHub/orders` |
| Wishlist | `/FoodieHub/favorites` |
| Profile and Addresses | `/FoodieHub/profile` |
| Admin Login | `/FoodieHub/admin/login` |
| Admin Dashboard | `/FoodieHub/admin/dashboard` |

## 🔨 Maven Commands

Run the following commands from the FoodieHub project root:

| Command | Purpose |
|---|---|
| `mvn clean` | Remove previous build artifacts |
| `mvn compile` | Compile Java source code |
| `mvn test` | Run JUnit 5 unit tests |
| `mvn clean package` | Build the deployable WAR package |
| `mvn clean test package` | Clean, test and package the application |

The generated WAR file is located at `target/FoodieHub.war`.

## 🧪 Testing

FoodieHub includes automated unit tests implemented using JUnit 5.

### Automated Unit Tests

The test suite is located at:

```text
src/test/java/com/foodiehub/util/SecurityAndValidationTest.java
```

Run the tests using:

```powershell
mvn test
```

The existing tests cover:

- BCrypt password hashing and verification.
- HMAC-SHA256 Remember-Me cookie signing and tamper rejection.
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

- Customer registration, login, Remember-Me restoration, profile editing, password change and logout.
- Delivery address management.
- Menu search, category filtering, dietary filtering, sorting and pagination.
- AJAX add-to-cart, cart quantity updates and item removal.
- Coupon validation and checkout.
- COD and simulated online payment flows.
- Order placement, confirmation, tracking, cancellation and reorder.
- Wishlist and customer review submission.
- Admin authentication and unauthorized route protection.
- Dashboard KPIs and Chart.js analytics.
- Food item and category management.
- Order status and coupon management.
- Customer account management and review moderation.

See [TESTING.md](docs/testing/TESTING.md) for additional testing documentation.

## 🛡️ Security

FoodieHub incorporates several security-related implementation measures:

- BCrypt password hashing.
- JDBC PreparedStatements for parameterized database queries.
- Server-side input validation.
- HTML output escaping to help prevent XSS.
- Session-based authentication.
- Role-based authorization using servlet filters.
- HMAC-SHA256 signed Remember-Me cookies.
- Server-side coupon and order calculations.
- Transactional order placement.
- Local database configuration excluded from version control.

For further details, see [SECURITY.md](docs/security/SECURITY.md).

## 💳 Payment Simulation

FoodieHub does not integrate with a live third-party payment gateway and does not process real financial transactions.

The checkout supports:

- **Cash on Delivery (COD):** Places the order with a pending payment status.
- **Simulated Online Payment:** Provides simulated success, failure and cancellation flows.

### Simulated Online Payment Workflow

1. Displays a payment simulation confirmation modal.
2. Allows the customer to simulate successful or failed payment.
3. Validates the payment outcome on the server.
4. Creates the order only when simulated payment succeeds.
5. Keeps the cart intact when simulated payment fails.
6. Updates the simulated payment status when an eligible order cancellation occurs.

The simulated online payment feature does not charge real money.

## 📸 Application Screenshots

The following screenshots showcase the customer storefront and administrator dashboard.

### 👤 Customer Interface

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

### 🛠️ Administrator Interface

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

## 🔮 Future Enhancements

Potential improvements for future versions include:

- Integration with a live payment gateway such as Razorpay or Stripe.
- Real-time order notifications through email, SMS or WebSockets.
- Multi-restaurant and multi-vendor onboarding.
- Delivery partner assignment and map-based tracking.
- Personalized dish recommendations based on customer order history.

## 🤝 Contributing

Contributions, suggestions, and bug reports are welcome!

1. Fork the repository.
2. Create a feature branch.
3. Make your changes and test them.
4. Commit your changes with a descriptive message.
5. Open a pull request describing your improvements.

For bugs or feature suggestions, please open an issue in the GitHub repository.


## 👩‍💻 Author

**Charukeerthy Kumar**

B.E. Computer Science and Engineering

JSS Science and Technology University

GitHub: [@charukeerthykumar](https://github.com/charukeerthykumar)

---

⭐ If you find this project interesting, consider giving the repository a star!
