# FoodieHub – Testing Documentation

## 1. Overview

This document describes the testing approach used to verify the FoodieHub application.

## 2. Testing Environment

| Component | Configuration |
|---|---|
| Java | Java 17 |
| Build Tool | Apache Maven |
| Database | MySQL 8.x |
| Application Server | Apache Tomcat 9 |
| Testing Framework | JUnit |

## 3. Automated Testing

The project includes automated tests in:

`src/test/java/com/foodiehub/util/SecurityAndValidationTest.java`

Run the automated tests using:

```bash
mvn test
```

Build and test the complete project using:

```bash
mvn clean package
```

## 4. Test Coverage

The existing automated test class focuses on security and validation utilities.

The Maven test report is generated under:

`target/surefire-reports/`

## 5. Manual Testing Areas

The following application areas should be verified:

### Customer Module
- Customer registration and login
- Food menu and food details
- Cart operations
- Coupon application
- Checkout and order placement
- Order history and tracking
- Favorites and reviews
- Profile and address management

### Admin Module
- Admin authentication
- Dashboard statistics
- Food management
- Category management
- Coupon management
- Customer management
- Order management
- Review management

## 6. Test Status

Manual test cases should be marked as Passed, Failed or Not Tested only after execution.

| Test Area | Status |
|---|---|
| Automated security and validation tests | Previously executed successfully |
| Customer workflows | Not yet documented as verified |
| Admin workflows | Not yet documented as verified |
| Database integration | Previously verified during setup |
| Tomcat deployment | Previously verified during setup |

## 7. Test Reports

Maven Surefire reports can be found in:

`target/surefire-reports/`

Review the reports after every test execution.

