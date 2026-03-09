# REST API Automation Framework

A professional REST API test automation framework built with
Java, RestAssured, and TestNG — demonstrating real-world
API testing skills.

---

## 🛠️ Tech Stack

| Tool          | Purpose                    | Version |
|---------------|----------------------------|---------|
| Java          | Programming language       | 11+     |
| RestAssured   | API test library           | 5.3.2   |
| TestNG        | Test runner & reporting    | 7.8.0   |
| Maven         | Build & dependency manager | 3.x     |
| Jackson       | JSON serialization         | 2.15.2  |
| Hamcrest      | Assertion library          | 2.2     |

---

## 📁 Project Structure
```
src/
├── main/java/com/apitest/
│   └── model/
│       └── User.java              # POJO model
│
└── test/
    ├── java/com/apitest/
    │   ├── base/
    │   │   └── BaseTest.java      # Parent class — setup/teardown
    │   ├── config/
    │   │   └── ApiConfig.java     # Request/Response specifications
    │   ├── CrudOperationsTest.java
    │   ├── CrudChainedTest.java
    │   ├── CrudNegativeTest.java
    │   ├── HeaderAndResponseTimeTest.java
    │   └── SchemaValidationTest.java
    │
    └── resources/
        ├── schemas/
        │   ├── user-schema.json   # JSON schema — single user
        │   └── users-list-schema.json
        └── testng.xml             # Test suite runner
```

---

## ✅ Test Coverage

### CRUD Operations
| Operation | Method | Endpoint      | Status |
|-----------|--------|---------------|--------|
| Create    | POST   | /users        | ✅     |
| Read      | GET    | /users/{id}   | ✅     |
| Read All  | GET    | /users        | ✅     |
| Update    | PUT    | /users/{id}   | ✅     |
| Patch     | PATCH  | /users/{id}   | ✅     |
| Delete    | DELETE | /users/{id}   | ✅     |

### Assertion Types
- ✅ Status code assertions
- ✅ Response body field assertions
- ✅ Data type assertions
- ✅ Response header assertions
- ✅ Response time assertions
- ✅ JSON schema validation
- ✅ Soft assertions

### Test Types
- ✅ Positive tests
- ✅ Negative tests
- ✅ Chained E2E tests
- ✅ Schema contract tests

---

## 🚀 How to Run

### Prerequisites
- Java 11+
- Maven 3.x

### Clone the repo
```bash
git clone https://github.com/yourusername/rest-assured-api-framework.git
cd rest-assured-api-framework
```

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=CrudOperationsTest
```

### Run full test suite
```bash
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

---

## 🧩 Key Framework Features

### 1. Base Test Class
All tests extend `BaseTest` — shared setup/teardown,
request specs, and logging.

### 2. Request/Response Specifications
Reusable `RequestSpecification` and `ResponseSpecification`
objects — change config in one place, applies everywhere.

### 3. JSON Schema Validation
Contract testing using JSON Schema — validates entire
response structure in one assertion.

### 4. Chained API Tests
E2E flows using TestNG `priority` and `dependsOnMethods`
— create → read → update → delete.

### 5. POJO Models
Type-safe request/response handling using Jackson
serialization/deserialization.

---

## 🌐 API Under Test

**ReqRes** (https://reqres.in) — a free hosted REST API
designed for testing and prototyping.

---

## 👤 Author
Ram Kumar | SDET
[LinkedIn](https://www.linkedin.com/in/ram-kumar-s-34318325/) |
[GitHub](https://github.com/ramcse777/)