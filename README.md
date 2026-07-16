# Employee Directory REST API

A Spring Boot REST API that serves an employee directory from a local JSON file.
All 50 employee records are loaded into memory at startup — **no database required**.

Built for the ATAIT take-home exercise.

## ✨ Features

- `GET /api/employees` — list all employees
- `GET /api/employees?department=...` — filter by department (case-insensitive)
- `GET /api/employees/{id}` — fetch a single employee by ID
- Consistent JSON error responses (`404` not found, `400` invalid ID)
- Clean layered architecture: Controller → Service → Repository → Model
- 10 unit tests covering all required scenarios

## 🛠 Tech Stack

| Tool        | Version |
|-------------|---------|
| Java        | 17+     |
| Spring Boot | 3.5 (Spring Web) |
| Maven       | 3.6+    |
| Tests       | JUnit 5, Mockito, MockMvc, AssertJ |

## 📋 Prerequisites

Before you begin, make sure you have:

1. **JDK 17 or newer** — check with:
   ```bash
   java -version
   ```
   If missing, install from [Adoptium](https://adoptium.net/) or via Homebrew: `brew install openjdk@17`

2. **Maven 3.6+** — check with:
   ```bash
   mvn -version
   ```
   If missing, install from [maven.apache.org](https://maven.apache.org/install.html) or via Homebrew: `brew install maven`

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone <repository-url>
cd employee-directory
```

### 2. Run the tests

```bash
mvn test
```

Expected result: `Tests run: 10, Failures: 0, Errors: 0` → `BUILD SUCCESS`

### 3. Start the application

```bash
mvn spring-boot:run
```

The API is now running at **http://localhost:8080**.

> **Alternative:** build a jar and run it directly:
> ```bash
> mvn clean package
> java -jar target/employee-directory-1.0.0.jar
> ```

### 4. Try it out

```bash
# All employees
curl http://localhost:8080/api/employees

# Filter by department (case-insensitive)
curl "http://localhost:8080/api/employees?department=engineering"

# Single employee by ID
curl http://localhost:8080/api/employees/1

# Not found → 404
curl -i http://localhost:8080/api/employees/999

# Invalid ID format → 400
curl -i http://localhost:8080/api/employees/abc
```

You can also test with **Postman** or **Bruno** — just send `GET` requests to the URLs above.

## 📖 API Reference

### Get all employees

```
GET /api/employees
```

| Query Parameter | Required | Description |
|-----------------|----------|-------------|
| `department`    | No       | Filter by department name (case-insensitive). Unknown department returns an empty array. |

**Response — `200 OK`**

```json
[
  {
    "id": 1,
    "firstName": "Aiko",
    "lastName": "Kim",
    "email": "aiko.kim@company.com",
    "department": "Product",
    "jobTitle": "Product Analyst",
    "salary": 100796,
    "hireDate": "2019-11-05",
    "employmentType": "Part-Time",
    "isActive": true
  }
]
```

### Get employee by ID

```
GET /api/employees/{id}
```

| Status | When | Response Body |
|--------|------|---------------|
| `200 OK` | Employee exists | The employee JSON object |
| `404 Not Found` | No employee with that ID | `{ "message": "Employee not found" }` |
| `400 Bad Request` | ID is not a number (e.g. `/api/employees/abc`) | `{ "message": "Invalid value 'abc' for parameter 'id'" }` |

All errors share the same JSON shape:

```json
{
  "message": "Employee not found"
}
```

## 📸 API Test Results (Postman)

All endpoints were tested locally with the **Postman Collection Runner** against
`http://localhost:8080` — **7 requests, 17 assertions, 0 errors**:

| # | Request | Expected |
|---|---------|----------|
| 1 | `GET /api/employees` | `200` — all 50 employees, correct JSON shape |
| 2 | `GET /api/employees?department=Engineering` | `200` — 3 Engineering employees |
| 3 | `GET /api/employees?department=engineering` | `200` — same 3 (case-insensitive) |
| 4 | `GET /api/employees?department=Lawyer` | `200` — empty array `[]` |
| 5 | `GET /api/employees/1` | `200` — Aiko Kim record |
| 6 | `GET /api/employees/999` | `404` — `{"message": "Employee not found"}` |
| 7 | `GET /api/employees/abc` | `400` — invalid ID error message |

![Postman collection run results — all tests passing](docs/API_test_screenshot/api_test.png)

### Run the tests yourself

The collection (with all assertions included) is importable from
[`docs/postman/Employee-Directory.postman_collection.json`](docs/postman/Employee-Directory.postman_collection.json):

1. Start the app: `mvn spring-boot:run`
2. In Postman: **Import** → select the collection file
3. Right-click the *Employee Directory API* collection → **Run collection**

## 📁 Project Structure

```
docs
├── postman                                     # Importable Postman collection with tests
└── API_test_screenshot                         # Postman collection run results
src
├── main
│   ├── java/com/atait/employeedirectory
│   │   ├── EmployeeDirectoryApplication.java   # Spring Boot entry point
│   │   ├── controller
│   │   │   └── EmployeeController.java         # REST endpoints
│   │   ├── service
│   │   │   └── EmployeeService.java            # Business logic
│   │   ├── repository
│   │   │   └── EmployeeRepository.java         # Loads employees.json at startup
│   │   ├── model
│   │   │   └── Employee.java                   # Immutable employee record
│   │   └── exception
│   │       ├── EmployeeNotFoundException.java
│   │       ├── ErrorResponse.java              # Consistent error body
│   │       └── GlobalExceptionHandler.java     # Exception → JSON response mapping
│   └── resources
│       ├── employees.json                      # Data source (50 records)
│       └── application.properties
└── test
    └── java/com/atait/employeedirectory
        ├── controller/EmployeeControllerTest.java
        └── service/EmployeeServiceTest.java
```

## 🧪 Tests

Run the full suite with:

```bash
mvn test
```

| Test Class | What it covers |
|------------|----------------|
| `EmployeeControllerTest` (`@WebMvcTest`) | Get all employees · filter by department · get by ID · 404 not found · 400 invalid ID format |
| `EmployeeServiceTest` | Loads the real `employees.json` (all 50 records deserialize) · case-insensitive department filter · empty result for unknown department · lookup by ID · not-found exception |

## 💡 Design Notes

- **In-memory data:** `EmployeeRepository` reads `employees.json` from the classpath once at startup (`@PostConstruct`) into an immutable list; every request is served from memory.
- **JSON dates:** `hireDate` is deserialized into a `LocalDate` and serialized back as `"yyyy-MM-dd"`.
- **Unknown query parameters** (e.g. `?Department=...` with a capital D) are ignored per common REST convention — the documented parameter is lowercase `department`, and its *value* is matched case-insensitively.
