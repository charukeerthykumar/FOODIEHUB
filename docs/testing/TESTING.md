# FoodieHub – Testing Documentation

## 1. Overview

This document describes the testing approach used to verify the FoodieHub application, including automated unit testing, manual functional testing, and build verification.

The objective is to verify application functionality, security-related utilities, input validation, and integration with the database and application server.

## 2. Testing Environment

| Component | Configuration |
|---|---|
| Programming Language | Java 17 |
| Build Tool | Apache Maven |
| Database | MySQL 8.4 |
| Storage Engine | InnoDB |
| Application Server | Apache Tomcat 9 |
| Testing Framework | JUnit 5 |
| Build Output | WAR |

## 3. Automated Testing

FoodieHub includes automated unit tests implemented using JUnit 5.

**Test class:**

`src/test/java/com/foodiehub/util/SecurityAndValidationTest.java`

### Running Automated Tests

Run the following command from the project root:

```bash
mvn test
```

To clean, test, and package the application:

```bash
mvn clean test package
```

### Automated Test Coverage

The existing test suite covers:

- BCrypt password hashing and verification.
- HMAC-SHA256 Remember-Me cookie signing and tamper rejection.
- Email, phone, and slug validation.
- HTML output escaping.
- Percentage-based and flat coupon discount calculations.
- Food discount percentage calculations.
- Order lifecycle progress calculations.

## 4. Manual Functional Testing

Manual functional testing requires the application to be configured with MySQL and deployed on Apache Tomcat 9.

### 4.1 Customer Module

The following workflows should be verified:

- Customer registration and login.
- Remember-Me authentication and logout.
- Profile editing and password changes.
- Delivery address management.
- Food menu browsing and food details.
- Search, category filtering, dietary filtering, sorting, and pagination.
- Add-to-cart and cart quantity updates.
- Cart item removal.
- Coupon validation and application.
- Checkout and order placement.
- Cash on Delivery and simulated online payment.
- Order confirmation, tracking, cancellation, and reorder.
- Wishlist management.
- Customer reviews and ratings.

### 4.2 Admin Module

The following workflows should be verified:

- Admin authentication.
- Unauthorized route protection.
- Dashboard statistics and analytics.
- Food item management.
- Category management.
- Order management and status updates.
- Coupon management.
- Customer account management.
- Review moderation.

## 5. Test Case Execution Checklist

Record the result only after executing each test.

| Test Area | Expected Verification | Status |
|---|---|---|
| Customer Registration | Customer account is created successfully | Not Tested |
| Customer Login | Valid credentials authenticate successfully | Not Tested |
| Menu Browsing | Food items display correctly | Not Tested |
| Shopping Cart | Cart items and quantities update correctly | Not Tested |
| Coupon Application | Valid coupons apply the expected discount | Not Tested |
| Checkout | Order is placed with valid details | Not Tested |
| Payment Simulation | Success, failure, and cancellation flows behave correctly | Not Tested |
| Order Tracking | Order status is displayed correctly | Not Tested |
| Wishlist | Food items can be added and removed | Not Tested |
| Customer Reviews | Customers can submit reviews | Not Tested |
| Admin Login | Admin authentication works correctly | Not Tested |
| Food Management | Admin can manage food items | Not Tested |
| Category Management | Admin can manage categories | Not Tested |
| Order Management | Admin can update order status | Not Tested |
| Customer Management | Admin can manage customer accounts | Not Tested |
| Review Moderation | Admin can moderate reviews | Not Tested |

**Status values:**

- Passed – Expected behaviour verified.
- Failed – Unexpected behaviour observed.
- Not Tested – Test has not yet been executed.

## 6. Security Testing

Security-related automated tests cover:

- Password hashing and verification.
- Remember-Me cookie signature validation.
- Tampered cookie rejection.
- Input validation.
- HTML output escaping.

Additional manual security checks should include authentication, authorization, session handling, and protection of sensitive configuration.

## 7. Test Reports

Maven Surefire generates test reports under:

`target/surefire-reports/`

Review the generated reports after running automated tests.

These reports contain test execution results and failure details.

## 8. Build Verification

Run:

```bash
mvn clean test package
```

Verify that:

- Java source files compile successfully.
- Automated tests execute successfully.
- Maven packaging completes successfully.
- The deployable WAR is generated at:

`target/FoodieHub.war`

## 9. Testing Notes

- Manual test cases must be marked according to actual execution results.
- Do not mark untested functionality as passed.
- Use test accounts and sample data.
- Avoid including real customer information or database credentials in screenshots and test reports.
- Update this document when new tests or application features are introduced.

## 10. Conclusion

FoodieHub uses automated unit testing and manual functional verification to assess application quality.

Testing should be repeated after significant code changes to help maintain application reliability and compatibility.
