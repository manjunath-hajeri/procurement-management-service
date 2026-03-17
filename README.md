# Procurement Management System

A production-ready REST API for managing vendors, purchase orders, and approval workflows, built with **Spring Boot 3**, **PostgreSQL**, and **JWT authentication**.

## Tech Stack

- **Java 17**
- **Spring Boot 3.2**
- **Spring Security + JWT**
- **Spring Data JPA + Hibernate**
- **PostgreSQL**
- **Lombok**
- **SpringDoc OpenAPI (Swagger UI)**
- **Maven**

## Features

- JWT-based authentication and role-based authorization (ADMIN, MANAGER, EMPLOYEE)
- Vendor management — create, update, status control (ACTIVE / INACTIVE / BLACKLISTED)
- Purchase order lifecycle — DRAFT → SUBMITTED → APPROVED → ORDERED → RECEIVED
- Line item management with auto-calculated totals
- Approval workflow with auditing (who approved, when)
- Input validation with detailed error responses
- Swagger UI for interactive API documentation

## Project Structure

```
src/main/java/com/manjunath/procurement/
├── controller/         # REST controllers (Auth, Vendor, PurchaseOrder)
├── service/            # Business logic
├── repository/         # JPA repositories
├── model/
│   ├── entity/         # JPA entities (User, Vendor, PurchaseOrder, PurchaseOrderItem)
│   └── dto/            # Request/Response DTOs
├── security/           # JWT service and filter
├── config/             # SecurityConfig, OpenApiConfig
└── exception/          # GlobalExceptionHandler, ResourceNotFoundException
```

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 14+

### Database Setup

```sql
CREATE DATABASE procurement_db;
```

### Configuration

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/procurement_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Run the Application

```bash
mvn spring-boot:run
```

The API will start at `http://localhost:8080`

### Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Login and get JWT token |

### Vendors

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| GET | `/api/v1/vendors` | Any | Get all vendors |
| GET | `/api/v1/vendors/{id}` | Any | Get vendor by ID |
| GET | `/api/v1/vendors/status/{status}` | Any | Filter vendors by status |
| POST | `/api/v1/vendors` | ADMIN, MANAGER | Create vendor |
| PUT | `/api/v1/vendors/{id}` | ADMIN, MANAGER | Update vendor |
| PATCH | `/api/v1/vendors/{id}/status` | ADMIN | Update vendor status |
| DELETE | `/api/v1/vendors/{id}` | ADMIN | Delete vendor |

### Purchase Orders

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| GET | `/api/v1/purchase-orders` | Any | Get all orders |
| GET | `/api/v1/purchase-orders/{id}` | Any | Get order by ID |
| GET | `/api/v1/purchase-orders/vendor/{vendorId}` | Any | Orders by vendor |
| GET | `/api/v1/purchase-orders/status/{status}` | Any | Orders by status |
| POST | `/api/v1/purchase-orders` | Any | Create order |
| PATCH | `/api/v1/purchase-orders/{id}/status` | ADMIN, MANAGER | Update order status |
| DELETE | `/api/v1/purchase-orders/{id}` | Any | Delete DRAFT order |

## Order Status Flow

```
DRAFT → SUBMITTED → APPROVED → ORDERED → RECEIVED
                 └→ REJECTED
                 └→ CANCELLED
```

## Author

**Manjunath Hajeri** — Lead Software Engineer  
[LinkedIn](https://linkedin.com/in/manjunath-hajeri-9985a392) | hajerimanjunath1991@gmail.com
