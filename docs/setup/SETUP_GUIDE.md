# FoodieHub – Setup Guide

## 1. Overview

FoodieHub is a full-stack food ordering and restaurant management web application built using Java Servlets, JSP, JDBC and MySQL.

## 2. Prerequisites

Install the following software:

- JDK 17 or later (the project targets Java 17).
- Apache Maven 3.8 or later.
- MySQL Server 8.x.
- Apache Tomcat 9.
- Git.
- Visual Studio Code (recommended editor).

## 3. Clone the Repository

```bash
git clone https://github.com/charukeerthykumar/FOODIEHUB.git
cd FOODIEHUB
```

## 4. Configure the Database

1. Start MySQL Server.
2. Create a MySQL database account for the application.
3. Execute the SQL script located at `database/foodiehub.sql`.
4. Configure database credentials using the application's local configuration file or environment variables.

**Important:** The SQL script drops and recreates the application's tables. Back up existing data before executing it.

## 5. Configure Database Credentials

Create a local `db.properties` file using `src/main/resources/db.properties.example` as a reference.

Alternatively, configure these environment variables:

- `FOODIEHUB_DB_URL`
- `FOODIEHUB_DB_USER`
- `FOODIEHUB_DB_PASSWORD`
- `FOODIEHUB_DB_DRIVER`

Never commit real database credentials to GitHub.

## 6. Build the Application

Run:

```bash
mvn clean package
```

The generated WAR file will be available at:

```text
target/FoodieHub.war
```

## 7. Deploy on Apache Tomcat 9

1. Copy `target/FoodieHub.war` into Tomcat's `webapps` directory.
2. Configure the database environment variables for Tomcat.
3. Start the Tomcat server.
4. Open:

```text
http://localhost:8080/FoodieHub/
```

## 8. Technology Stack

- Java 17
- Java Servlets
- JSP
- JDBC
- MySQL
- Apache Maven
- Apache Tomcat 9
- HTML, CSS and JavaScript

## 9. Troubleshooting

- **Database connection failure:** Verify MySQL is running and the database credentials are correct.
- **HTTP 404:** Check that the WAR deployed successfully and the application context path is correct.
- **HTTP 500:** Inspect the Tomcat logs for the underlying exception.
- **Maven build failure:** Verify the installed JDK and Maven versions.

## 10. Security Notes

- Keep `db.properties` private.
- Never commit passwords or production credentials.
- Use a dedicated database account instead of the MySQL root account.
- Do not use demo credentials in production.
