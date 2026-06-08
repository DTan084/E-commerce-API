# E-Commerce REST API

REST API built with Java 17, Spring Boot 3, Spring Security, JWT, MySQL,
Spring Data JPA, jOOQ, MapStruct, and Flyway.

## Highlights

- Stateless JWT authentication.
- Database-driven role-based access control (RBAC).
- JPA/Hibernate for transactional CRUD.
- jOOQ runtime DSL for dynamic product search.
- MapStruct for entity/DTO mapping.
- Flyway-managed schema with Hibernate validation.
- Soft deletion for products and categories.
- OpenAPI documentation through Swagger UI.

## RBAC Model

Authorization is stored in these tables:

```text
users --< user_roles >-- roles --< role_permissions >-- permissions
```

One user can have multiple roles. One role can have multiple permissions.
Spring Security authorities are the union of:

- Every role name, such as `ROLE_ADMIN`.
- Every permission assigned through those roles, such as `PRODUCT_CREATE`.

JWT tokens contain only the user email. Roles and permissions are loaded from
the database on every authenticated request, so RBAC changes apply without
issuing a new token.

### System Roles

| Role | Default permissions |
|---|---|
| `ROLE_USER` | `CART_READ`, `CART_ITEM_ADD`, `CART_ITEM_REMOVE`, `ORDER_CHECKOUT`, `ORDER_HISTORY_READ` |
| `ROLE_MANAGER` | `PRODUCT_CREATE`, `PRODUCT_UPDATE`, `PRODUCT_DELETE`, `CATEGORY_CREATE`, `CATEGORY_UPDATE`, `CATEGORY_DELETE`, `ORDER_STATUS_UPDATE` |
| `ROLE_ADMIN` | All permissions |

System roles cannot be renamed or deleted. Custom roles can be managed through
the administration API.

### Administration Permissions

- `ROLE_READ`
- `ROLE_CREATE`
- `ROLE_UPDATE`
- `ROLE_DELETE`
- `PERMISSION_READ`
- `USER_ROLE_READ`
- `USER_ROLE_ASSIGN`

`ROLE_ADMIN` must retain these permissions, and the last user with
`ROLE_ADMIN` cannot lose that role.

## Main Endpoints

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| `POST` | `/api/v1/auth/register` | Public |
| `POST` | `/api/v1/auth/login` | Public |

New accounts receive `ROLE_USER`.

### Products and Categories

Read endpoints are public. Mutations require their matching authority:

| Resource | Create | Update | Delete |
|---|---|---|---|
| Products | `PRODUCT_CREATE` | `PRODUCT_UPDATE` | `PRODUCT_DELETE` |
| Categories | `CATEGORY_CREATE` | `CATEGORY_UPDATE` | `CATEGORY_DELETE` |

Product search:

```text
GET /api/v1/products/search?name=phone&categoryIds=1,2&minPrice=100&maxPrice=1000
```

### Cart and Orders

| Method | Endpoint | Authority |
|---|---|---|
| `GET` | `/api/v1/cart` | `CART_READ` |
| `POST` | `/api/v1/cart/items` | `CART_ITEM_ADD` |
| `DELETE` | `/api/v1/cart/items/{productId}` | `CART_ITEM_REMOVE` |
| `POST` | `/api/v1/orders/checkout` | `ORDER_CHECKOUT` |
| `GET` | `/api/v1/orders/history` | `ORDER_HISTORY_READ` |
| `PUT` | `/api/v1/orders/{id}/status` | `ORDER_STATUS_UPDATE` |

### RBAC Administration

Base path: `/api/v1/admin`

| Method | Endpoint | Authority |
|---|---|---|
| `GET` | `/permissions` | `PERMISSION_READ` |
| `GET` | `/roles` | `ROLE_READ` |
| `POST` | `/roles` | `ROLE_CREATE` |
| `PUT` | `/roles/{id}` | `ROLE_UPDATE` |
| `PUT` | `/roles/{id}/permissions` | `ROLE_UPDATE` |
| `DELETE` | `/roles/{id}` | `ROLE_DELETE` |
| `GET` | `/users?page=0&size=10` | `USER_ROLE_READ` |
| `GET` | `/users/{id}/roles` | `USER_ROLE_READ` |
| `PUT` | `/users/{id}/roles` | `USER_ROLE_ASSIGN` |

Permission names form a fixed catalog. The API does not create or delete
permissions.

## Database Migrations

Flyway migrations live in `src/main/resources/db/migration`:

- `V1__baseline_schema.sql`: schema before database-driven RBAC.
- `V2__database_driven_rbac.sql`: RBAC tables, permission seed data, role
  migration, and removal of `users.role`.

Hibernate uses `ddl-auto=validate`; it does not update the schema.

For an existing pre-Flyway database matching V1, `baseline-on-migrate=true`
records version 1 and then applies V2. Back up production data before the first
migration.

## Running Locally

Requirements:

- Java 17+
- MySQL 8.0+

Create the database and update credentials in
`src/main/resources/application.yml` when needed:

```sql
CREATE DATABASE ecommerce_db;
```

Run:

```bash
./mvnw spring-boot:run
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## Default Accounts

The initializer creates these development accounts when they do not exist:

| Role | Email | Password |
|---|---|---|
| `ROLE_ADMIN` | `admin@example.com` | `admin123` |
| `ROLE_USER` | `user@example.com` | `user123` |

No manager account is created by default.

## Verification

```bash
./mvnw clean test
./mvnw clean package
```

Tests cover Flyway V1-to-V2 migration, signup defaults, authority aggregation
and reload, permission enforcement, RBAC guards, MapStruct mappings, and jOOQ
product search.
