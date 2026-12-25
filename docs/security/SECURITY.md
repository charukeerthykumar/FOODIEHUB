# FoodieHub – Security Documentation

## 1. Overview

FoodieHub includes security measures intended to protect customer accounts, application data and administrative functionality.

## 2. Authentication and Password Security

- Customer and admin authentication are handled separately.
- Password hashing is implemented using BCrypt.
- Authentication uses server-side sessions.
- Database credentials are kept outside version control.

## 3. Database Security

- JDBC database operations use prepared statements for user-supplied values.
- Database connections are centralised through `DBConnection`.
- A dedicated application database account is used instead of relying on the MySQL root account.
- Database credentials can be supplied through environment variables.

## 4. Input Validation and Output Handling

- `ValidationUtil` provides input validation functionality.
- `EscapeUtil` provides output-escaping functionality.
- User input should be validated on the server before processing.
- Dynamic content should be escaped appropriately before being rendered in JSP pages.

## 5. Session and Access Control

- Authentication and admin filters are included in the application.
- Protected customer and administrative routes should require appropriate authentication.
- Administrative operations should be restricted to authorised admin users.

## 6. Sensitive Configuration

- `db.properties` is excluded from Git tracking.
- Maven resource configuration excludes `db.properties` from the packaged WAR.
- `db.properties.example` contains placeholder configuration.
- Environment variables support external database configuration.

## 7. Security Limitations and Further Improvements

The following areas require additional review and verification:

- CSRF protection for state-changing requests.
- Session fixation protection and session cookie security flags.
- XSS protection across all JSP output.
- SQL injection review across all database operations.
- Role-based authorisation for every administrative operation.
- Production-ready payment gateway integration.
- Secure production secrets management.
- HTTPS configuration and deployment hardening.

## 8. Security Testing

Automated security and validation tests are located in:

`src/test/java/com/foodiehub/util/SecurityAndValidationTest.java`

Run them using:

```bash
mvn test
```

Security controls should be considered verified only after appropriate code review and testing.
