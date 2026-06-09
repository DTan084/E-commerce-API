# 🛒 E-Commerce RESTful API

> A production-grade RESTful API for an E-Commerce platform.
> Built with **Java 17**, **Spring Boot 3**, **Spring Security**, **JWT**,
> **MySQL**, **jOOQ**, **MapStruct**, and **Flyway**.

---

## 📌 Highlights

| Category | Detail |
|---|---|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.5 |
| **Security** | JWT Authentication + database-driven RBAC |
| **Persistence** | JPA/Hibernate for CRUD + jOOQ for dynamic search |
| **Mapping** | MapStruct 1.6.3 with strict target validation |
| **Database** | MySQL 8.0 + Flyway migrations |
| **API Docs** | Swagger UI with SpringDoc OpenAPI |
| **Containerization** | Docker + Docker Compose |
| **Architecture** | Layered: Client → JWT Security → Request DTO → Controller → Service → JPA/jOOQ Repository → MySQL → Entity/Projection → MapStruct Mapper → Response DTO → ApiResponse → Client |

---

## ✨ Key Features

### 🔐 Authentication & Authorization

- Stateless JWT registration and login.
- BCrypt password hashing.
- Database-driven RBAC using `users`, `roles`, `permissions`,
  `user_roles`, and `role_permissions`.
- Multiple roles per user and multiple permissions per role.
- Authorities are reloaded from the database on every authenticated request.
- JWT stores only the user email, so role and permission changes apply without
  issuing a new token.
- Method-level authorization with `@PreAuthorize` and `hasAuthority`.
- `ROLE_*` authorities remain available for `hasRole` checks.

### 🛡️ Enterprise RBAC

- Six seeded system roles:
  - `ROLE_ADMIN`
  - `ROLE_CUSTOMER`
  - `ROLE_CATALOG_MANAGER`
  - `ROLE_ORDER_MANAGER`
  - `ROLE_SUPPORT`
  - `ROLE_RBAC_ADMIN`
- Fixed permission catalog covering cart, order, product, category, user, and
  RBAC operations.
- Explicit `_OWN` and `_ANY` permissions distinguish ownership scope.
- Custom role creation, update, permission assignment, and deletion.
- System roles cannot be renamed or deleted.
- A custom role cannot be deleted while assigned to a user.
- `ROLE_ADMIN` retains core administration permissions.
- The last administrator cannot lose `ROLE_ADMIN`.

### 🛍️ Product & Category Management

- Product and category CRUD with public read endpoints.
- Soft deletion for products and categories.
- Dynamic product search implemented with jOOQ DSL and generated schema types.
- Search by name, one or more category IDs, and price range.
- Pagination, sort direction, and whitelisted sort fields.
- JPA remains responsible for transactional CRUD operations.

Example multi-category search:

```text
GET /api/v1/products/search?name=phone&categoryIds=1,2&minPrice=100&maxPrice=1000
```

### 🛒 Shopping Cart

- Automatically creates a cart on the first item addition.
- Adds, updates, and removes cart items.
- Validates product availability and stock quantity.
- Calculates item subtotals and cart totals consistently.
- Restricts access to the authenticated user's cart.

### 📦 Order Management

- Checkout validates stock, calculates totals, creates order items, deducts
  inventory, and clears the cart in one transaction.
- Users can read their own order history.
- Authorized operations staff can update order status.
- Supported status flow uses `PENDING`, `PAID`, `SHIPPED`, `DELIVERED`, and
  `CANCELLED`.

### 🏗️ Enterprise Patterns Applied

- Layered architecture with service interfaces and implementations.
- Request and response DTOs keep JPA entities out of the REST contract.
- MapStruct handles entity/DTO conversion and update mappings.
- Repository lookups, inventory changes, password encoding, and other business
  rules remain in services.
- Global exception handling with standardized `ApiResponse` payloads.
- Jakarta Bean Validation for API input.
- Flyway owns schema evolution; Hibernate runs with `ddl-auto=validate`.
- Integration and unit tests cover migrations, security, mappers, and jOOQ
  search behavior.

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Runtime | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Web | Spring Web |
| Security | Spring Security 6, JWT (jjwt 0.11.5), BCrypt |
| CRUD persistence | Spring Data JPA and Hibernate |
| Dynamic search | jOOQ DSL + code generation from Flyway migrations |
| Object mapping | MapStruct 1.6.3 |
| Validation | Jakarta Bean Validation |
| Schema migration | Flyway |
| Database | MySQL 8.0 |
| Test database | H2 in MySQL compatibility mode |
| API documentation | SpringDoc OpenAPI 2.5.0 |
| Build | Maven and Maven Wrapper |
| Deployment | Docker and Docker Compose |

---

## 📂 Project Structure

```text
src/main/java/com/ecommerce/api/
│
├── config/                    # Application configuration
│   ├── SecurityConfig         # Security, CORS, JWT filter
│   ├── OpenApiConfig          # Swagger bearer authentication
│   ├── JooqConfig             # SQL identifier rendering
│   └── DataInitializer        # Development sample data
│
├── constant/
│   └── ApiConstants           # Centralized API messages
│
├── controller/                # REST endpoints (6 controllers)
│   ├── AuthController
│   ├── ProductController
│   ├── CategoryController
│   ├── CartController
│   ├── OrderController
│   └── RbacAdminController
│
├── dto/
│   ├── request/               # Validated request contracts
│   └── response/              # ApiResponse and response DTOs
│
├── entity/                    # JPA entities
│   ├── BaseEntity
│   ├── User, Role, Permission
│   ├── Product, Category
│   ├── Cart, CartItem
│   └── Order, OrderItem
│
├── exception/                 # Global error handling
│   ├── GlobalExceptionHandler
│   ├── ResourceNotFoundException
│   └── EcommerceApiException
│
├── mapper/                    # MapStruct entity/DTO mapping
│   ├── MapperConfig
│   ├── UserMapper
│   ├── ProductMapper
│   ├── CategoryMapper
│   ├── CartMapper
│   └── OrderMapper
│
├── model/enums/
│   └── OrderStatus
│
├── repository/                # JPA and jOOQ data access
│   ├── ProductSearchRepository # Type-safe jOOQ search
│   └── *Repository             # Spring Data JPA
│
├── security/                  # JWT and authorities
│   ├── Authorities
│   ├── JwtTokenProvider
│   ├── JwtAuthenticationFilter
│   ├── JwtAuthenticationEntryPoint
│   └── CustomUserDetailsService
│
├── service/                   # Business contracts
│   ├── Auth, Product, Category
│   ├── Cart, Order, RBAC
│   └── CartPriceCalculator
│
└── service/impl/              # Transactional implementations

src/main/resources/
├── db/migration/
│   ├── V1__baseline_schema.sql
│   ├── V2__database_driven_rbac.sql
│   └── V3__enterprise_rbac_catalog.sql
└── application.yml
```

### Request Flow

```text
Client
  → JWT Security Filter
  → Request DTO
  → Controller
  → Service
  → JPA / jOOQ Repository
  → MySQL
  → Entity / Projection
  → MapStruct Mapper
  → Response DTO
  → ApiResponse
  → Client
```

---

## 🔗 API Endpoints

### Authentication

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Public | Register with `ROLE_CUSTOMER` |
| `POST` | `/api/v1/auth/login` | Public | Authenticate and receive a JWT |

### Products

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/products` | Public | List products with pagination |
| `GET` | `/api/v1/products/{id}` | Public | Get a product by ID |
| `GET` | `/api/v1/products/search` | Public | Dynamic jOOQ search and sorting |
| `POST` | `/api/v1/products` | `PRODUCT_CREATE` | Create a product |
| `PUT` | `/api/v1/products/{id}` | `PRODUCT_UPDATE` | Update a product |
| `DELETE` | `/api/v1/products/{id}` | `PRODUCT_DELETE` | Soft-delete a product |

Product search parameters:

| Parameter | Example | Notes |
|---|---|---|
| `name` | `phone` | Case-insensitive partial match |
| `categoryIds` | `1,2,3` | Comma-separated category IDs |
| `minPrice` | `100` | Inclusive lower bound |
| `maxPrice` | `1000` | Inclusive upper bound |
| `page` | `0` | Zero-based page index |
| `size` | `10` | Page size |
| `sortBy` | `price` | `id`, `name`, `price`, `stockQuantity`, `categoryName` |
| `direction` | `desc` | `asc` or `desc` |

### Categories

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/categories` | Public | List active categories |
| `POST` | `/api/v1/categories` | `CATEGORY_CREATE` | Create a category |
| `PUT` | `/api/v1/categories/{id}` | `CATEGORY_UPDATE` | Update a category |
| `DELETE` | `/api/v1/categories/{id}` | `CATEGORY_DELETE` | Soft-delete a category |

### Cart

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/v1/cart` | `CART_READ_OWN` | Get the current user's cart |
| `POST` | `/api/v1/cart/items` | `CART_ITEM_ADD_OWN` | Add or update a cart item |
| `DELETE` | `/api/v1/cart/items/{productId}` | `CART_ITEM_REMOVE_OWN` | Remove a cart item |

### Orders

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/v1/orders/checkout` | `ORDER_CREATE_OWN` | Checkout the current cart |
| `GET` | `/api/v1/orders/history` | `ORDER_READ_OWN` | Read the current user's orders |
| `PUT` | `/api/v1/orders/{id}/status` | `ORDER_STATUS_UPDATE` | Update order status |

### RBAC Administration

Base path: `/api/v1/admin`

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/permissions` | `PERMISSION_READ` | List the permission catalog |
| `GET` | `/roles` | `ROLE_READ` | List roles and permissions |
| `POST` | `/roles` | `ROLE_CREATE` | Create a custom role |
| `PUT` | `/roles/{roleId}` | `ROLE_UPDATE` | Update a role |
| `PUT` | `/roles/{roleId}/permissions` | `ROLE_UPDATE` | Replace role permissions |
| `DELETE` | `/roles/{roleId}` | `ROLE_DELETE` | Delete an unused custom role |
| `GET` | `/users?page=0&size=10` | `USER_ROLE_READ` | List users and roles |
| `GET` | `/users/{userId}/roles` | `USER_ROLE_READ` | Read a user's roles |
| `PUT` | `/users/{userId}/roles` | `USER_ROLE_ASSIGN` | Replace a user's roles |

Permissions are a migration-managed catalog. The API does not create or
delete permission records.

### Adding a Permission

Flyway is the source of truth for the permission catalog, while `Authorities`
is its compile-time Java contract. Every new permission must include:

1. A new Flyway migration that inserts the permission and assigns it to the
   appropriate system roles.
2. A matching constant in `Authorities`.
3. Authorization usage and behavior tests for the protected operation.

`AuthoritiesCatalogTest` compares Java role and permission constants with the
database catalog after Flyway runs. The build fails when either side is
missing or contains an unsupported value.

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or newer
- MySQL 8.0 or newer
- Docker Desktop for the Docker Compose option

The Maven Wrapper is included, so a global Maven installation is optional.

### Option 1 — Docker Compose (Recommended)

```bash
docker compose up --build -d
```

Docker Compose starts MySQL and the API at:

```text
http://localhost:8080
```

The Compose configuration enables the `dev` profile, so `DataInitializer`
creates development accounts and sample catalog data after Flyway completes.

Useful commands:

```bash
docker compose logs -f backend
docker compose down
docker compose down -v
```

`docker compose down -v` deletes the MySQL volume and all local data.

For a production deployment, do not enable the `dev` profile and provide
database credentials and the JWT secret through external secrets.

### Option 2 — Run Locally

1. Start MySQL and create the database:

```sql
CREATE DATABASE ecommerce_db;
```

2. Update datasource credentials in
   `src/main/resources/application.yml` if they differ from `root/password`.

3. Run without sample data:

```bash
./mvnw spring-boot:run
```

4. Or run with development accounts, categories, and products:

Linux or macOS:

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

`DataInitializer` is annotated with `@Profile("dev")`. It does not run under
the default profile.

---

## 🗄️ Database Migrations

Flyway automatically executes migrations during application startup:

| Migration | Purpose |
|---|---|
| `V1__baseline_schema.sql` | Baseline e-commerce schema |
| `V2__database_driven_rbac.sql` | Introduce roles, permissions, and join tables |
| `V3__enterprise_rbac_catalog.sql` | Expand enterprise roles and permission catalog |

Hibernate uses `ddl-auto=validate`; it validates the schema after Flyway has
applied pending migrations.

For an existing database created before Flyway, back up the data first.
`baseline-on-migrate=true` records the matching baseline and applies newer
migrations. Migration history is available in:

```sql
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

---

## 📖 API Documentation (Swagger)

Once the application is running:

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

To call protected endpoints in Swagger:

1. Call `POST /api/v1/auth/login`.
2. Copy `accessToken` from the response.
3. Click `Authorize`.
4. Enter `Bearer <accessToken>`.

---

## 🔑 Default Development Accounts

The `dev` profile creates these accounts only when they do not already exist:

| Primary role | Email | Password |
|---|---|---|
| `ROLE_ADMIN` | `admin@example.com` | `admin123` |
| `ROLE_CUSTOMER` | `customer@example.com` | `customer123` |
| `ROLE_CATALOG_MANAGER` | `catalog@example.com` | `catalog123` |
| `ROLE_ORDER_MANAGER` | `orders@example.com` | `orders123` |
| `ROLE_SUPPORT` | `support@example.com` | `support123` |
| `ROLE_RBAC_ADMIN` | `rbac@example.com` | `rbac123` |

It also creates four categories and six products for local testing.

These credentials are development fixtures and must not be enabled in
production.

---

## 🧪 Build & Verify

Linux or macOS:

```bash
./mvnw clean compile
./mvnw clean test
./mvnw clean package
```

Windows PowerShell:

```powershell
.\mvnw.cmd clean compile
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

The test suite covers:

- Flyway V1-to-V3 migration and legacy role conversion.
- Registration with the default customer role.
- Authority aggregation and database reload behavior.
- Permission enforcement and RBAC administration guards.
- MapStruct create, update, nested, and null mappings.
- jOOQ filters, multi-category search, sorting, and pagination.
- Development data initialization.
