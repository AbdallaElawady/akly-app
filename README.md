# Akly: Food Delivery Backend

A multi-role REST backend for a food delivery platform. It supports **customers, restaurant managers, cashiers,
couriers, and administrators**, and covers the full flow from browsing a menu to delivering an order.

Built with Java, Spring Boot, Spring Security (stateless JWT), Spring Data JPA/Hibernate, PostgreSQL, and AWS S3.

## Features

- **JWT authentication and role-based access control** across five roles, with resource ownership checks (for example, a
  manager can only manage their own restaurant's products).
- **Restaurant and menu management:** managers create a restaurant, add products, upload product images, and toggle
  availability.
- **Cart:** customers add items to a cart. A cart can only hold items from a single restaurant.
- **Order lifecycle:** place, accept, dispatch to a courier, deliver, or cancel, with every status transition validated.
- **Stock reservation:** product stock is reserved when an order is placed, protected against concurrent orders.
- **Price snapshots:** each order item stores the unit price at order time, so later price changes never alter order
  history.
- **Image storage on AWS S3** with file-signature validation and cleanup on failure.
- **Consistent error responses** through a global exception handler.
- **Pagination** on restaurant, product, and order listings.

## Tech Stack

| Area                 | Technology                                                   |
|----------------------|--------------------------------------------------------------|
| Language / framework | Java, Spring Boot                                            |
| Security             | Spring Security, JWT (jjwt), BCrypt password hashing         |
| Persistence          | Spring Data JPA, Hibernate, PostgreSQL                       |
| Storage              | AWS S3 (AWS SDK for Java v2)                                 |
| Tooling              | Docker (PostgreSQL dev environment), Lombok, Bean Validation |
| Testing              | JUnit, Mockito                                               |

## Architecture

The code is organized by feature (`orders`, `products`, `carts`, `restaurants`, `users`, ...). Each feature follows the
same layering:

```
Controller  ->  Service  ->  Repository  ->  PostgreSQL
   |              |
  DTOs        Mappers (entity <-> DTO)
```

- **Controllers** handle HTTP and validation only.
- **Services** hold business rules and define transaction boundaries.
- **Repositories** are Spring Data JPA interfaces.
- **`GlobalExceptionHandler`** maps domain exceptions to HTTP status codes and a uniform error body.

Users live in a single `users` table with a role. Role-specific data (customer, manager, cashier, courier) is stored in
its own table that shares the user's primary key (`@MapsId`).

## Roles and Access

| Role         | What they can do                                                                                                             |
|--------------|------------------------------------------------------------------------------------------------------------------------------|
| **Admin**    | Create managers; deactivate restaurants and products; delete customers                                                       |
| **Manager**  | Create a restaurant; add products and images; toggle product availability; create cashiers and couriers for their restaurant |
| **Cashier**  | View their restaurant's orders; accept and dispatch orders                                                                   |
| **Courier**  | Mark orders assigned to them as delivered                                                                                    |
| **Customer** | Register; manage a cart; place orders; view and cancel their own orders                                                      |
| **Public**   | Log in; register as a customer; browse restaurants and products                                                              |

## Order Lifecycle

```
PENDING --accept--> ACCEPTED --dispatch--> OUT_FOR_DELIVERY --deliver--> DELIVERED
   |
   +--cancel (customer)--> CANCELLED
```

- Only `PENDING` orders can be accepted.
- Only `ACCEPTED` orders can be dispatched, and dispatching assigns a courier from the same restaurant.
- Only the assigned courier can mark an order as delivered, and only from `OUT_FOR_DELIVERY`.
- Customers can cancel only while an order is `PENDING`.
- An invalid transition returns `409 Conflict`.

## Key Design Decisions

**Concurrent orders and stock.** When an order is placed, the products in the cart are loaded with a **pessimistic write
lock** (`SELECT ... FOR UPDATE` via `@Lock(PESSIMISTIC_WRITE)`), ordered by ID to avoid deadlocks between concurrent
orders, with a 3-second lock timeout. Stock is checked and decremented inside the same transaction, so two customers
ordering the last items at the same time cannot oversell.

**Single restaurant per cart.** Adding an item from a different restaurant than the items already in the cart is
rejected with `409 Conflict`, so every order belongs to exactly one restaurant.

**Price snapshots.** `OrderItem.unitPrice` is copied from the product when the order is created and is not updatable, so
historical orders keep their original prices.

**Soft deletes.** Products, restaurants, and users are deactivated (`isActive` / `enabled = false`) instead of removed,
so existing orders keep their references. Deactivating a restaurant also deactivates all of its products.

**Image uploads.** Uploads are validated by their file signature (magic bytes) instead of the filename, and only JPEG,
PNG, and WebP are accepted. The file is uploaded to S3 first, then attached to the product in a database transaction. If
the transaction fails, the uploaded S3 object is deleted so no orphaned files are left behind. Each product has at most
one primary image, and the first image uploaded becomes the primary one.

**Stateless security.** There are no sessions. A `JwtAuthenticationFilter` validates the `Authorization: Bearer <token>`
header on each request, and custom handlers return JSON for `401` and `403` responses.

## API Overview

Base path: `/api/v1`

| Method      | Endpoint                                                  | Access                      |
|-------------|-----------------------------------------------------------|-----------------------------|
| POST        | `/auth/login`                                             | Public                      |
| POST        | `/customers`                                              | Public                      |
| DELETE      | `/customers/{customerId}`                                 | Customer (self), Admin      |
| POST        | `/users/{userId}/profile-picture`                         | Authenticated (own account) |
| POST        | `/managers`                                               | Admin                       |
| POST        | `/restaurants`                                            | Manager                     |
| GET         | `/restaurants`, `/restaurants/{restaurantId}`             | Public                      |
| DELETE      | `/restaurants/{restaurantId}`                             | Manager (own), Admin        |
| POST        | `/restaurants/{restaurantId}/cashiers`                    | Manager                     |
| POST        | `/restaurants/{restaurantId}/couriers`                    | Manager                     |
| POST        | `/restaurants/{restaurantId}/products`                    | Manager                     |
| POST        | `/restaurants/{restaurantId}/products/{productId}/images` | Manager (own restaurant)    |
| GET         | `/restaurants/{restaurantId}/products`, `.../{productId}` | Public                      |
| PATCH       | `/restaurants/{restaurantId}/products/{productId}/status` | Manager                     |
| DELETE      | `/restaurants/{restaurantId}/products/{productId}`        | Manager, Admin              |
| POST        | `/carts/cartitems`                                        | Customer                    |
| GET, DELETE | `/carts`                                                  | Customer                    |
| POST        | `/orders`                                                 | Customer                    |
| GET         | `/orders?status=`                                         | Customer                    |
| GET         | `/restaurants/{restaurantId}/orders`                      | Cashier                     |
| PATCH       | `/restaurants/{restaurantId}/orders/{orderId}/accept`     | Cashier                     |
| PATCH       | `/restaurants/{restaurantId}/orders/{orderId}/dispatch`   | Cashier                     |
| PATCH       | `/orders/{orderId}/deliver`                               | Courier                     |
| PATCH       | `/restaurants/{restaurantId}/orders/{orderId}/cancel`     | Customer                    |

List endpoints accept the standard `page`, `size`, and `sort` query parameters.

### Error format

Errors return a consistent JSON body:

```json
{
  "status": 409,
  "code": "OUT_OF_STOCK",
  "message": "Burger is out of stock",
  "path": "/api/v1/orders",
  "timestamp": "2026-01-01T12:00:00Z",
  "errors": []
}
```

## Getting Started

### Prerequisites

- JDK 17 or newer
- Docker (for the PostgreSQL development database)
- An AWS account with an S3 bucket, and AWS credentials available to the default credential provider chain (environment
  variables, `~/.aws/credentials`, or an IAM role)

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/akly.git
cd akly
```

### 2. Start PostgreSQL

```bash
docker run --name akly-db \
  -e POSTGRES_DB=akly \
  -e POSTGRES_USER=akly \
  -e POSTGRES_PASSWORD=change-me \
  -p 5432:5432 \
  -d postgres:16
```

### 3. Configure the application

Set these properties in `application.properties` (or as environment variables):

| Property                                                    | Description                                                |
|-------------------------------------------------------------|------------------------------------------------------------|
| `spring.datasource.url`                                     | e.g. `jdbc:postgresql://localhost:5432/akly`               |
| `spring.datasource.username` / `spring.datasource.password` | Database credentials                                       |
| `security.jwt.secret-key`                                   | Base64-encoded HMAC secret (at least 256 bits)             |
| `security.jwt.expiration-time`                              | Token lifetime in milliseconds                             |
| `aws.region`                                                | AWS region of the bucket, e.g. `eu-central-1`              |
| `aws.bucket-name`                                           | S3 bucket for images                                       |
| `aws.base-url`                                              | Public base URL used to build image links, ending with `/` |

Generate a JWT secret with:

```bash
openssl rand -base64 32
```

Never commit real secrets. Keep them in environment variables or an ignored local config file.

### 4. Seed roles and the first admin

The application expects the five roles to exist in the `roles` table, and there is no endpoint to create an admin, so
the first admin is inserted directly:

```sql
INSERT INTO roles (id, name)
VALUES (gen_random_uuid(), 'ADMIN'),
       (gen_random_uuid(), 'CUSTOMER'),
       (gen_random_uuid(), 'MANAGER'),
       (gen_random_uuid(), 'CASHIER'),
       (gen_random_uuid(), 'COURIER');
```

Then insert a user with the `ADMIN` role and a **BCrypt-hashed** password into `users`. Managers are created by an admin
through `POST /api/v1/managers`.

### 5. Run

```bash
./mvnw spring-boot:run
```

If the project uses Gradle, use `./gradlew bootRun` instead. The API is available at `http://localhost:8080/api/v1`.

### Quick walkthrough

```bash
# Register a customer
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{"name":"Sara","email":"sara@example.com","password":"password123"}'

# Log in and copy the token
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"sara@example.com","password":"password123"}'

# Use the token
curl http://localhost:8080/api/v1/carts \
  -H "Authorization: Bearer <token>"
```

## Testing

```bash
./mvnw test
```

Tests currently cover order creation and customer order retrieval, and coverage is being expanded.