-- =====================================================================
-- Akly - data.sql (PostgreSQL) - sample data for every table
--
--  * Every user's password is:  Password123!   (BCrypt, strength 10)
--  * Prices are in piasters (minor units): 28000 = 280.00
--  * Rows are inserted in FK order. Re-runnable together with schema.sql
--    (schema.sql drops and recreates all tables first).
--  * Each ACTIVE restaurant has exactly ONE cashier, because OrderService looks
--    the cashier up with findByRestaurantId (Optional).
--
--  Logins (email -> role):
--    admin@akly.dev                ADMIN
--    omar.khaled@akly.dev          MANAGER  (Cairo Grill House)
--    layla.mansour@akly.dev        MANAGER  (Napoli Slice)
--    karim.adel@akly.dev           MANAGER  (Nile Sushi Bar)
--    salma.ibrahim@akly.dev        MANAGER  (no restaurant yet)
--    ibrahim.nasser@akly.dev       MANAGER  (Old Town Falafel - closed / soft-deleted)
--    ahmed.samir@example.com       CUSTOMER (cart with items)
--    mariam.fathy@example.com      CUSTOMER (cart with items)
--    youssef.nabil@example.com     CUSTOMER (empty cart)
--    hana.mostafa@example.com      CUSTOMER (cart with items)
--    tarek.gamal@example.com       CUSTOMER (no cart)
--    nadia.farouk@example.com      CUSTOMER (DISABLED = soft-deleted, cannot log in)
--    dina.ashraf@akly.dev          CASHIER  (Cairo Grill House)
--    mahmoud.essam@akly.dev        CASHIER  (Napoli Slice)
--    rana.sherif@akly.dev          CASHIER  (Nile Sushi Bar)
--    hossam.wael@akly.dev          COURIER  (Cairo Grill House)
--    mostafa.reda@akly.dev         COURIER  (Cairo Grill House)
--    ali.tamer@akly.dev            COURIER  (Napoli Slice)
--    sherif.magdy@akly.dev         COURIER  (Nile Sushi Bar)
-- =====================================================================

-- ---------- roles ----------
INSERT INTO roles (id, name) VALUES
                                 ('a1000000-0000-0000-0000-000000000001', 'ADMIN'),
                                 ('a1000000-0000-0000-0000-000000000002', 'CUSTOMER'),
                                 ('a1000000-0000-0000-0000-000000000003', 'MANAGER'),
                                 ('a1000000-0000-0000-0000-000000000004', 'CASHIER'),
                                 ('a1000000-0000-0000-0000-000000000005', 'COURIER');

-- ---------- images ----------
INSERT INTO images (id, original_name, image_key, created_at, updated_at) VALUES
                                                                              ('c1000000-0000-0000-0000-000000000001', 'nour-avatar.png', 'images/4e8b1c2a-7d3f-4a91-b6c5-2f9d0e1a7b31.png', '2026-09-01 09:05:00', '2026-09-01 09:05:00'),
                                                                              ('c1000000-0000-0000-0000-000000000002', 'omar-profile.jpg', 'images/9a2f6d34-1b8c-4e57-8f03-c4a7d5e92b10.jpg', '2026-09-03 11:20:00', '2026-09-03 11:20:00'),
                                                                              ('c1000000-0000-0000-0000-000000000003', 'mariam.jpg', 'images/1c7e5b90-3d2a-4f68-a9b4-6e0f8d3c5a72.jpg', '2026-09-10 16:45:00', '2026-09-10 16:45:00'),
                                                                              ('c1000000-0000-0000-0000-000000000004', 'hossam-photo.png', 'images/7d3a9f15-6c4e-4b20-9e81-0a5b7c2d4f68.png', '2026-09-12 08:30:00', '2026-09-12 08:30:00');

-- ---------- users ----------
INSERT INTO users (id, name, email, password, role_id, image_id, enabled, created_at, updated_at) VALUES
                                                                                                      ('b1000000-0000-0000-0000-000000000001', 'Nour Hassan', 'admin@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000001', null, TRUE, '2026-09-01 09:00:00', '2026-09-01 09:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000101', 'Omar Khaled', 'omar.khaled@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000003', null, TRUE, '2026-09-03 11:00:00', '2026-09-03 11:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000102', 'Layla Mansour', 'layla.mansour@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000003', NULL, TRUE, '2026-09-04 10:15:00', '2026-09-04 10:15:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000103', 'Karim Adel', 'karim.adel@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000003', NULL, TRUE, '2026-09-05 14:40:00', '2026-09-05 14:40:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000104', 'Salma Ibrahim', 'salma.ibrahim@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000003', NULL, TRUE, '2026-10-20 09:30:00', '2026-10-20 09:30:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000105', 'Ibrahim Nasser', 'ibrahim.nasser@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000003', NULL, TRUE, '2026-09-06 13:00:00', '2026-09-06 13:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000201', 'Ahmed Samir', 'ahmed.samir@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', NULL, TRUE, '2026-09-10 12:00:00', '2026-09-10 12:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000202', 'Mariam Fathy', 'mariam.fathy@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', null, TRUE, '2026-09-10 16:30:00', '2026-09-10 16:30:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000203', 'Youssef Nabil', 'youssef.nabil@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', NULL, TRUE, '2026-09-18 19:10:00', '2026-09-18 19:10:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000204', 'Hana Mostafa', 'hana.mostafa@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', NULL, TRUE, '2026-10-02 08:45:00', '2026-10-02 08:45:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000205', 'Tarek Gamal', 'tarek.gamal@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', NULL, TRUE, '2026-10-25 21:05:00', '2026-10-25 21:05:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000206', 'Nadia Farouk', 'nadia.farouk@example.com', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000002', NULL, FALSE, '2026-09-20 17:20:00', '2026-09-20 17:20:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000301', 'Dina Ashraf', 'dina.ashraf@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000004', NULL, TRUE, '2026-09-06 09:00:00', '2026-09-06 09:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000302', 'Mahmoud Essam', 'mahmoud.essam@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000004', NULL, TRUE, '2026-09-07 09:00:00', '2026-09-07 09:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000303', 'Rana Sherif', 'rana.sherif@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000004', NULL, TRUE, '2026-09-08 09:00:00', '2026-09-08 09:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000401', 'Hossam Wael', 'hossam.wael@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000005', null, TRUE, '2026-09-12 08:00:00', '2026-09-12 08:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000402', 'Mostafa Reda', 'mostafa.reda@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000005', NULL, TRUE, '2026-09-13 08:00:00', '2026-09-13 08:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000403', 'Ali Tamer', 'ali.tamer@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000005', NULL, TRUE, '2026-09-14 08:00:00', '2026-09-14 08:00:00'),
                                                                                                      ('b1000000-0000-0000-0000-000000000404', 'Sherif Magdy', 'sherif.magdy@akly.dev', '$2a$10$C2FadNp1x1puPrWkCXra5.lJb9IqEzSrsBPf4nWgqDJpJvAL.0lKu', 'a1000000-0000-0000-0000-000000000005', NULL, TRUE, '2026-09-15 08:00:00', '2026-09-15 08:00:00');

-- ---------- restaurants ----------
INSERT INTO restaurants (id, name, description, is_active, created_at, updated_at) VALUES
                                                                                       ('d1000000-0000-0000-0000-000000000001', 'Cairo Grill House', 'Charcoal-grilled kebab, kofta and Egyptian mezze served fresh daily.', TRUE, '2026-09-03 12:00:00', '2026-09-03 12:00:00'),
                                                                                       ('d1000000-0000-0000-0000-000000000002', 'Napoli Slice', 'Wood-fired Neapolitan pizza, fresh pasta and homemade tiramisu.', TRUE, '2026-09-04 11:00:00', '2026-09-04 11:00:00'),
                                                                                       ('d1000000-0000-0000-0000-000000000003', 'Nile Sushi Bar', 'Sushi rolls, ramen bowls and Japanese-style street food by the Nile.', TRUE, '2026-09-05 15:00:00', '2026-09-05 15:00:00'),
                                                                                       ('d1000000-0000-0000-0000-000000000004', 'Old Town Falafel', 'Closed: classic Egyptian falafel, ful and taameya (restaurant was deactivated).', FALSE, '2026-09-06 13:30:00', '2026-09-06 13:30:00');

-- ---------- managers (PK = user_id; restaurant_id is unique) ----------
INSERT INTO managers (user_id, restaurant_id) VALUES
                                                  ('b1000000-0000-0000-0000-000000000101', 'd1000000-0000-0000-0000-000000000001'),  -- Omar  -> Cairo Grill House
                                                  ('b1000000-0000-0000-0000-000000000102', 'd1000000-0000-0000-0000-000000000002'),  -- Layla -> Napoli Slice
                                                  ('b1000000-0000-0000-0000-000000000103', 'd1000000-0000-0000-0000-000000000003'),  -- Karim -> Nile Sushi Bar
                                                  ('b1000000-0000-0000-0000-000000000104', NULL),         -- Salma has not created a restaurant yet
                                                  ('b1000000-0000-0000-0000-000000000105', 'd1000000-0000-0000-0000-000000000004');  -- Ibrahim -> Old Town Falafel (inactive)

-- ---------- customers (PK = user_id) ----------
INSERT INTO customers (user_id) VALUES
                                    ('b1000000-0000-0000-0000-000000000201'),
                                    ('b1000000-0000-0000-0000-000000000202'),
                                    ('b1000000-0000-0000-0000-000000000203'),
                                    ('b1000000-0000-0000-0000-000000000204'),
                                    ('b1000000-0000-0000-0000-000000000205'),
                                    ('b1000000-0000-0000-0000-000000000206');

-- ---------- cashiers (one per restaurant) ----------
INSERT INTO cashiers (user_id, restaurant_id) VALUES
                                                  ('b1000000-0000-0000-0000-000000000301', 'd1000000-0000-0000-0000-000000000001'),
                                                  ('b1000000-0000-0000-0000-000000000302', 'd1000000-0000-0000-0000-000000000002'),
                                                  ('b1000000-0000-0000-0000-000000000303', 'd1000000-0000-0000-0000-000000000003');

-- ---------- couriers ----------
INSERT INTO couriers (user_id, restaurant_id) VALUES
                                                  ('b1000000-0000-0000-0000-000000000401', 'd1000000-0000-0000-0000-000000000001'),
                                                  ('b1000000-0000-0000-0000-000000000402', 'd1000000-0000-0000-0000-000000000001'),
                                                  ('b1000000-0000-0000-0000-000000000403', 'd1000000-0000-0000-0000-000000000002'),
                                                  ('b1000000-0000-0000-0000-000000000404', 'd1000000-0000-0000-0000-000000000003');

-- ---------- products (price in piasters; is_active = on the menu, is_available = manager toggle) ----------
INSERT INTO products (id, name, description, price, quantity, restaurant_id, is_active, is_available, created_at, updated_at) VALUES
                                                                                                                                  ('e1000000-0000-0000-0000-000000000001', 'Mixed Grill Plate', 'Kebab, kofta and grilled chicken with rice, salad and tahini.', 28000, 40, 'd1000000-0000-0000-0000-000000000001', TRUE, TRUE, '2026-09-11 10:01:00', '2026-09-11 10:01:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000002', 'Kofta Sandwich', 'Spiced kofta in fresh baladi bread with tomato and onion.', 6500, 120, 'd1000000-0000-0000-0000-000000000001', TRUE, TRUE, '2026-09-11 10:02:00', '2026-09-11 10:02:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000003', 'Chicken Shawarma Wrap', 'Marinated chicken, garlic sauce and pickles in a warm wrap.', 5500, 80, 'd1000000-0000-0000-0000-000000000001', TRUE, TRUE, '2026-09-11 10:03:00', '2026-09-11 10:03:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000004', 'Hummus & Baladi Bread', 'Creamy hummus with olive oil and warm baladi bread.', 3000, 60, 'd1000000-0000-0000-0000-000000000001', TRUE, TRUE, '2026-09-11 10:04:00', '2026-09-11 10:04:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000005', 'Molokhia with Rice', 'Traditional molokhia served with rice and chicken.', 4500, 0, 'd1000000-0000-0000-0000-000000000001', TRUE, FALSE, '2026-09-11 10:05:00', '2026-09-11 10:05:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000006', 'Lamb Ribs (Seasonal)', 'Slow-cooked lamb ribs, available in winter only.', 35000, 15, 'd1000000-0000-0000-0000-000000000001', FALSE, FALSE, '2026-09-11 10:06:00', '2026-09-11 10:06:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000007', 'Margherita Pizza', 'Tomato sauce, mozzarella and fresh basil.', 18000, 50, 'd1000000-0000-0000-0000-000000000002', TRUE, TRUE, '2026-09-12 10:07:00', '2026-09-12 10:07:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000008', 'Pepperoni Pizza', 'Mozzarella and spicy pepperoni on a thin crust.', 22000, 45, 'd1000000-0000-0000-0000-000000000002', TRUE, TRUE, '2026-09-12 10:08:00', '2026-09-12 10:08:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000009', 'Spaghetti Carbonara', 'Spaghetti with egg yolk, parmesan and crispy beef bacon.', 20000, 30, 'd1000000-0000-0000-0000-000000000002', TRUE, TRUE, '2026-09-12 10:09:00', '2026-09-12 10:09:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000010', 'Tiramisu', 'Espresso-soaked ladyfingers with mascarpone cream.', 9000, 25, 'd1000000-0000-0000-0000-000000000002', TRUE, TRUE, '2026-09-12 10:10:00', '2026-09-12 10:10:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000011', 'Garlic Bread', 'Oven-baked bread with garlic butter and herbs.', 4000, 100, 'd1000000-0000-0000-0000-000000000002', TRUE, FALSE, '2026-09-12 10:11:00', '2026-09-12 10:11:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000012', 'Truffle Pizza', 'Discontinued: truffle cream, mushrooms and mozzarella.', 38000, 0, 'd1000000-0000-0000-0000-000000000002', FALSE, FALSE, '2026-09-12 10:12:00', '2026-09-12 10:12:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000013', 'Salmon Nigiri (6 pcs)', 'Fresh salmon over seasoned sushi rice.', 32000, 35, 'd1000000-0000-0000-0000-000000000003', TRUE, TRUE, '2026-09-13 10:13:00', '2026-09-13 10:13:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000014', 'California Roll (8 pcs)', 'Crab, avocado and cucumber rolled in sesame rice.', 21000, 60, 'd1000000-0000-0000-0000-000000000003', TRUE, TRUE, '2026-09-13 10:14:00', '2026-09-13 10:14:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000015', 'Tonkotsu Ramen', 'Pork-bone broth, noodles, egg, nori and spring onion.', 26000, 40, 'd1000000-0000-0000-0000-000000000003', TRUE, TRUE, '2026-09-13 10:15:00', '2026-09-13 10:15:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000016', 'Vegetable Tempura', 'Lightly battered seasonal vegetables with dipping sauce.', 12000, 55, 'd1000000-0000-0000-0000-000000000003', TRUE, TRUE, '2026-09-13 10:16:00', '2026-09-13 10:16:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000017', 'Matcha Ice Cream', 'Two scoops of green tea ice cream.', 7000, 20, 'd1000000-0000-0000-0000-000000000003', TRUE, TRUE, '2026-09-13 10:17:00', '2026-09-13 10:17:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000018', 'Falafel Sandwich', 'Crispy taameya with tahini, salad and pickles.', 3500, 90, 'd1000000-0000-0000-0000-000000000004', FALSE, FALSE, '2026-09-14 10:18:00', '2026-09-14 10:18:00'),
                                                                                                                                  ('e1000000-0000-0000-0000-000000000019', 'Ful Medames Plate', 'Slow-cooked fava beans with olive oil and cumin.', 2500, 70, 'd1000000-0000-0000-0000-000000000004', FALSE, FALSE, '2026-09-14 10:19:00', '2026-09-14 10:19:00');

-- ---------- carts (205 has none, 203 has an empty cart) ----------
INSERT INTO carts (id, customer_id, created_at, updated_at) VALUES
                                                                ('f1000000-0000-0000-0000-000000000001', 'b1000000-0000-0000-0000-000000000201', '2026-11-04 20:10:00', '2026-11-04 20:10:00'),
                                                                ('f1000000-0000-0000-0000-000000000002', 'b1000000-0000-0000-0000-000000000202', '2026-11-05 13:25:00', '2026-11-05 13:25:00'),
                                                                ('f1000000-0000-0000-0000-000000000003', 'b1000000-0000-0000-0000-000000000203', '2026-10-30 09:00:00', '2026-10-30 09:00:00'),
                                                                ('f1000000-0000-0000-0000-000000000004', 'b1000000-0000-0000-0000-000000000204', '2026-11-06 18:40:00', '2026-11-06 18:40:00');

-- ---------- cart_items (every cart only holds products of ONE restaurant) ----------
INSERT INTO cart_items (id, cart_id, product_id, quantity, created_at, updated_at) VALUES
                                                                                       ('f2000000-0000-0000-0000-000000000001', 'f1000000-0000-0000-0000-000000000001', 'e1000000-0000-0000-0000-000000000001', 1, '2026-11-04 20:10:00', '2026-11-04 20:10:00'),
                                                                                       ('f2000000-0000-0000-0000-000000000002', 'f1000000-0000-0000-0000-000000000001', 'e1000000-0000-0000-0000-000000000004', 2, '2026-11-04 20:10:00', '2026-11-04 20:10:00'),
                                                                                       ('f2000000-0000-0000-0000-000000000003', 'f1000000-0000-0000-0000-000000000002', 'e1000000-0000-0000-0000-000000000007', 2, '2026-11-05 13:25:00', '2026-11-05 13:25:00'),
                                                                                       ('f2000000-0000-0000-0000-000000000004', 'f1000000-0000-0000-0000-000000000002', 'e1000000-0000-0000-0000-000000000010', 1, '2026-11-05 13:25:00', '2026-11-05 13:25:00'),
                                                                                       ('f2000000-0000-0000-0000-000000000005', 'f1000000-0000-0000-0000-000000000004', 'e1000000-0000-0000-0000-000000000014', 3, '2026-11-06 18:40:00', '2026-11-06 18:40:00');

-- ---------- orders (all five statuses; total_price = sum(quantity * unit_price)) ----------
INSERT INTO orders (id, status, customer_id, restaurant_id, cashier_id, courier_id, total_price, created_at, updated_at) VALUES
                                                                                                                             ('a2000000-0000-0000-0000-000000000001', 'DELIVERED', 'b1000000-0000-0000-0000-000000000201', 'd1000000-0000-0000-0000-000000000001', 'b1000000-0000-0000-0000-000000000301', 'b1000000-0000-0000-0000-000000000401', 65500, '2026-10-28 18:42:00', '2026-10-28 19:35:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000002', 'DELIVERED', 'b1000000-0000-0000-0000-000000000202', 'd1000000-0000-0000-0000-000000000002', 'b1000000-0000-0000-0000-000000000302', 'b1000000-0000-0000-0000-000000000403', 49000, '2026-10-29 20:05:00', '2026-10-29 21:10:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000003', 'CANCELLED', 'b1000000-0000-0000-0000-000000000201', 'd1000000-0000-0000-0000-000000000002', 'b1000000-0000-0000-0000-000000000302', NULL, 20000, '2026-11-01 13:20:00', '2026-11-01 13:26:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000004', 'OUT_FOR_DELIVERY', 'b1000000-0000-0000-0000-000000000203', 'd1000000-0000-0000-0000-000000000003', 'b1000000-0000-0000-0000-000000000303', 'b1000000-0000-0000-0000-000000000404', 84000, '2026-11-06 19:15:00', '2026-11-06 19:50:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000005', 'ACCEPTED', 'b1000000-0000-0000-0000-000000000204', 'd1000000-0000-0000-0000-000000000001', 'b1000000-0000-0000-0000-000000000301', NULL, 29500, '2026-11-07 12:02:00', '2026-11-07 12:06:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000006', 'PENDING', 'b1000000-0000-0000-0000-000000000205', 'd1000000-0000-0000-0000-000000000003', 'b1000000-0000-0000-0000-000000000303', NULL, 68000, '2026-11-07 12:30:00', '2026-11-07 12:30:00'),
                                                                                                                             ('a2000000-0000-0000-0000-000000000007', 'DELIVERED', 'b1000000-0000-0000-0000-000000000202', 'd1000000-0000-0000-0000-000000000003', 'b1000000-0000-0000-0000-000000000303', 'b1000000-0000-0000-0000-000000000404', 26000, '2026-10-31 21:00:00', '2026-10-31 22:05:00');

-- ---------- order_items (unit_price is a snapshot of the price at order time) ----------
INSERT INTO order_items (id, order_id, product_id, quantity, unit_price, created_at, updated_at) VALUES
                                                                                                     ('a3000000-0000-0000-0000-000000000001', 'a2000000-0000-0000-0000-000000000001', 'e1000000-0000-0000-0000-000000000001', 2, 28000, '2026-10-28 18:42:00', '2026-10-28 18:42:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000002', 'a2000000-0000-0000-0000-000000000001', 'e1000000-0000-0000-0000-000000000002', 1, 6500, '2026-10-28 18:42:00', '2026-10-28 18:42:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000003', 'a2000000-0000-0000-0000-000000000001', 'e1000000-0000-0000-0000-000000000004', 1, 3000, '2026-10-28 18:42:00', '2026-10-28 18:42:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000004', 'a2000000-0000-0000-0000-000000000002', 'e1000000-0000-0000-0000-000000000008', 2, 20000, '2026-10-29 20:05:00', '2026-10-29 20:05:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000005', 'a2000000-0000-0000-0000-000000000002', 'e1000000-0000-0000-0000-000000000010', 1, 9000, '2026-10-29 20:05:00', '2026-10-29 20:05:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000006', 'a2000000-0000-0000-0000-000000000003', 'e1000000-0000-0000-0000-000000000009', 1, 20000, '2026-11-01 13:20:00', '2026-11-01 13:20:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000007', 'a2000000-0000-0000-0000-000000000004', 'e1000000-0000-0000-0000-000000000013', 1, 32000, '2026-11-06 19:15:00', '2026-11-06 19:15:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000008', 'a2000000-0000-0000-0000-000000000004', 'e1000000-0000-0000-0000-000000000015', 2, 26000, '2026-11-06 19:15:00', '2026-11-06 19:15:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000009', 'a2000000-0000-0000-0000-000000000005', 'e1000000-0000-0000-0000-000000000003', 3, 5500, '2026-11-07 12:02:00', '2026-11-07 12:02:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000010', 'a2000000-0000-0000-0000-000000000005', 'e1000000-0000-0000-0000-000000000002', 2, 6500, '2026-11-07 12:02:00', '2026-11-07 12:02:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000011', 'a2000000-0000-0000-0000-000000000006', 'e1000000-0000-0000-0000-000000000014', 2, 21000, '2026-11-07 12:30:00', '2026-11-07 12:30:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000012', 'a2000000-0000-0000-0000-000000000006', 'e1000000-0000-0000-0000-000000000016', 1, 12000, '2026-11-07 12:30:00', '2026-11-07 12:30:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000013', 'a2000000-0000-0000-0000-000000000006', 'e1000000-0000-0000-0000-000000000017', 2, 7000, '2026-11-07 12:30:00', '2026-11-07 12:30:00'),
                                                                                                     ('a3000000-0000-0000-0000-000000000014', 'a2000000-0000-0000-0000-000000000007', 'e1000000-0000-0000-0000-000000000015', 1, 26000, '2026-10-31 21:00:00', '2026-10-31 21:00:00');