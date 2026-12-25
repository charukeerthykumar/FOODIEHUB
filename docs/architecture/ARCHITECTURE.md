
# FoodieHub — System Architecture

## 1. Overview

FoodieHub is a full-stack Java web application built using the
Model-View-Controller (MVC) and Data Access Object (DAO) patterns.

It separates presentation, request handling, business logic,
data access and database persistence.

## 2. Technology Stack

- Backend: Java 17
- Web Layer: Java Servlets
- Frontend: JSP, HTML, CSS, JavaScript
- Database Access: JDBC
- Database: MySQL 8.4
- Build Tool: Apache Maven
- Application Server: Apache Tomcat 9
- Testing: JUnit 5

## 3. Architecture Diagram

```mermaid
flowchart TD
    A[Customer / Administrator] --> B[Web Browser]
    B --> C[JSP Views]
    C --> D[Servlet Controllers]
    D --> E[Filters and Utilities]
    D --> F[DAO Layer]
    F --> G[JDBC]
    G --> H[(MySQL Database)]

    D --> I[Model Classes]
    F --> I
    I --> C
```

## 4. Application Layers

### Presentation Layer
- JSP pages
- HTML and CSS
- JavaScript
- Bootstrap

### Controller Layer
- Handles HTTP requests.
- Processes customer and administrator actions.
- Routes requests to appropriate application components.

### Filter Layer
- Authentication checks.
- Administrator authorization.
- Character encoding.

### DAO Layer
- Handles database operations.
- Executes SQL using JDBC.
- Separates persistence logic from controllers.

### Model Layer
- Represents application entities.
- Includes customers, food items, orders, carts,
  addresses, categories and reviews.

### Utility Layer
- Database connectivity.
- Password hashing.
- Cookie handling.
- Input validation.
- HTML escaping.

### Database Layer
- MySQL relational database.
- Stores customer, menu, cart, order and administration data.

## 5. Request Flow

1. A user interacts with the web application.
2. The browser sends an HTTP request.
3. Filters process applicable security and encoding checks.
4. A Servlet handles the request.
5. The DAO layer performs required database operations.
6. Model objects carry application data.
7. The Servlet forwards the result to a JSP view.
8. The browser displays the response.

## 6. Deployment Architecture

The application is packaged as a WAR using Maven
and deployed to Apache Tomcat 9.

Tomcat communicates with MySQL through JDBC.

## 7. Database

Database name: `foodiehub`

The database contains 12 application tables.
See `../database/ER_DIAGRAM.md` for the database design.
