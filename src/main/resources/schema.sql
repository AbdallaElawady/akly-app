-- =====================================================================
-- Akly - schema.sql (PostgreSQL)
-- Mirrors the current JPA entities (table/column names as Hibernate +
-- Spring Boot's default naming would produce them), plus a few CHECK
-- constraints and FK indexes.
--
-- Notes
--  * Customers / managers / cashiers / couriers use @MapsId, so their
--    primary key IS the user_id column (shared primary key with users).
--  * Updated for the Nov 15 version: users.enabled, restaurants.is_active,
--    products.is_available, table couriers, orders.courier_id.
--  * Money columns are INTEGER in minor units (piasters).
-- =====================================================================

DROP TABLE IF EXISTS order_items CASCADE;
DROP TABLE IF EXISTS orders      CASCADE;
DROP TABLE IF EXISTS cart_items  CASCADE;
DROP TABLE IF EXISTS carts       CASCADE;
DROP TABLE IF EXISTS products    CASCADE;
DROP TABLE IF EXISTS couriers    CASCADE;
DROP TABLE IF EXISTS cashiers    CASCADE;
DROP TABLE IF EXISTS customers   CASCADE;
DROP TABLE IF EXISTS managers    CASCADE;
DROP TABLE IF EXISTS restaurants CASCADE;
DROP TABLE IF EXISTS users       CASCADE;
DROP TABLE IF EXISTS images      CASCADE;
DROP TABLE IF EXISTS product_images      CASCADE;
DROP TABLE IF EXISTS roles       CASCADE;

CREATE TABLE roles (
                       id   UUID         PRIMARY KEY,
                       name VARCHAR(255) UNIQUE
                           CHECK (name IN ('ADMIN','CUSTOMER','MANAGER','CASHIER','COURIER'))   -- UserRole enum (EnumType.STRING)
);

CREATE TABLE images (
                        id            UUID         PRIMARY KEY,
                        original_name VARCHAR(255) NOT NULL,
                        image_key     VARCHAR(255) NOT NULL UNIQUE,
                        created_at    TIMESTAMP(6) NOT NULL,
                        updated_at    TIMESTAMP(6) NOT NULL
);


CREATE TABLE users (
                       id         UUID         PRIMARY KEY,
                       name       VARCHAR(255) NOT NULL,
                       email      VARCHAR(255) NOT NULL UNIQUE,
                       password   VARCHAR(255) NOT NULL,
                       role_id    UUID         NOT NULL REFERENCES roles (id),
                       image_id   UUID         UNIQUE REFERENCES images (id),
                       enabled    BOOLEAN      NOT NULL DEFAULT TRUE,     -- soft delete: "deleted" users are disabled
                       created_at TIMESTAMP(6) NOT NULL,
                       updated_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE restaurants (
                             id          UUID         PRIMARY KEY,
                             name        VARCHAR(255) NOT NULL,
                             description VARCHAR(255) NOT NULL,
                             is_active   BOOLEAN      NOT NULL,                 -- soft delete
                             created_at  TIMESTAMP(6) NOT NULL,
                             updated_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE managers (
                          user_id       UUID PRIMARY KEY REFERENCES users (id),
                          restaurant_id UUID UNIQUE REFERENCES restaurants (id)
);

CREATE TABLE customers (
                           user_id UUID PRIMARY KEY REFERENCES users (id)
);

CREATE TABLE cashiers (
                          user_id       UUID PRIMARY KEY REFERENCES users (id),
                          restaurant_id UUID REFERENCES restaurants (id)
);

CREATE TABLE couriers (
                          user_id       UUID PRIMARY KEY REFERENCES users (id),
                          restaurant_id UUID REFERENCES restaurants (id)
);

CREATE TABLE products (
                          id            UUID         PRIMARY KEY,
                          name          VARCHAR(255) NOT NULL,
                          description   VARCHAR(255) NOT NULL,
                          price         INTEGER      NOT NULL CHECK (price >= 0),
                          quantity      INTEGER      NOT NULL CHECK (quantity >= 0),
                          restaurant_id UUID         NOT NULL REFERENCES restaurants (id),
                          is_active     BOOLEAN      NOT NULL,               -- on the menu at all (soft delete)
                          is_available  BOOLEAN      NOT NULL,               -- manager's temporary "out of stock" toggle
                          created_at    TIMESTAMP(6) NOT NULL,
                          updated_at    TIMESTAMP(6) NOT NULL
);

CREATE TABLE product_images (
                                id UUID PRIMARY KEY,
                                product_id UUID NOT NULL,
                                image_id UUID NOT NULL UNIQUE,
                                is_primary BOOLEAN NOT NULL DEFAULT FALSE,
                                display_order INTEGER DEFAULT 0,

                                CONSTRAINT fk_product_images_product
                                    FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,

                                CONSTRAINT fk_product_images_image
                                    FOREIGN KEY (image_id) REFERENCES images (id) ON DELETE CASCADE
);

CREATE TABLE carts (
                       id          UUID         PRIMARY KEY,
                       customer_id UUID         NOT NULL UNIQUE REFERENCES customers (user_id),
                       created_at  TIMESTAMP(6) NOT NULL,
                       updated_at  TIMESTAMP(6) NOT NULL
);

CREATE TABLE cart_items (
                            id         UUID         PRIMARY KEY,
                            cart_id    UUID         NOT NULL REFERENCES carts (id),
                            product_id UUID         NOT NULL REFERENCES products (id),
                            quantity   INTEGER      NOT NULL CHECK (quantity > 0),
                            created_at TIMESTAMP(6) NOT NULL,
                            updated_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE orders (
                        id            UUID         PRIMARY KEY,
                        status        VARCHAR(255) NOT NULL
                            CHECK (status IN ('PENDING','ACCEPTED','OUT_FOR_DELIVERY','DELIVERED','CANCELLED')),
                        customer_id   UUID         NOT NULL REFERENCES customers (user_id),
                        restaurant_id UUID         NOT NULL REFERENCES restaurants (id),
                        cashier_id    UUID         REFERENCES cashiers (user_id),
                        courier_id    UUID         REFERENCES couriers (user_id),
                        total_price   INTEGER      NOT NULL CHECK (total_price >= 0),
                        created_at    TIMESTAMP(6) NOT NULL,
                        updated_at    TIMESTAMP(6) NOT NULL
);

CREATE TABLE order_items (
                             id         UUID         PRIMARY KEY,
                             order_id   UUID         NOT NULL REFERENCES orders (id),
                             product_id UUID         NOT NULL REFERENCES products (id),
                             quantity   INTEGER      NOT NULL CHECK (quantity > 0),
                             unit_price INTEGER      NOT NULL CHECK (unit_price >= 0),
                             created_at TIMESTAMP(6) NOT NULL,
                             updated_at TIMESTAMP(6) NOT NULL
);

-- Indexes on foreign keys / common filters (Postgres does not create these automatically)
CREATE INDEX idx_users_role_id          ON users (role_id);
CREATE INDEX idx_products_restaurant_id ON products (restaurant_id, is_active);
CREATE INDEX idx_cashiers_restaurant_id ON cashiers (restaurant_id);
CREATE INDEX idx_couriers_restaurant_id ON couriers (restaurant_id);
CREATE INDEX idx_cart_items_cart_id     ON cart_items (cart_id);
CREATE INDEX idx_cart_items_product_id  ON cart_items (product_id);
CREATE INDEX idx_orders_restaurant      ON orders (restaurant_id, status, created_at DESC);
CREATE INDEX idx_orders_customer_id     ON orders (customer_id, created_at DESC);
CREATE INDEX idx_orders_cashier_id      ON orders (cashier_id);
CREATE INDEX idx_orders_courier_id      ON orders (courier_id);
CREATE INDEX idx_order_items_order_id   ON order_items (order_id);
CREATE INDEX idx_order_items_product_id ON order_items (product_id);
CREATE INDEX idx_product_images_product_id ON product_images (product_id);