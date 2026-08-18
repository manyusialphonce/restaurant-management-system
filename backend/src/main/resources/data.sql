-- =====================================================================
-- Restaurant Management System - catalog seed data
--
-- Runs automatically every time the app starts (spring.sql.init.mode=always)
-- AFTER Hibernate has created/updated the schema from the JPA entities
-- (spring.jpa.defer-datasource-initialization=true). Every statement is
-- written to be idempotent (safe to run repeatedly without duplicating
-- rows), using WHERE NOT EXISTS / ON CONFLICT guards.
--
-- User accounts (the default admin) are NOT seeded here — see
-- RestaurantManagementApplication's seedDefaultAdmin() CommandLineRunner,
-- which creates them in code using the PasswordEncoder bean so plaintext
-- passwords never need to appear in a SQL file.
-- =====================================================================

-- ---------------------------------------------------------------------
-- categories
-- ---------------------------------------------------------------------
INSERT INTO categories (name, description)
SELECT 'Starters', 'Small plates to begin your meal'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Starters');

INSERT INTO categories (name, description)
SELECT 'Main Course', 'Hearty main dishes'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Main Course');

INSERT INTO categories (name, description)
SELECT 'Desserts', 'Sweet treats to finish'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Desserts');

INSERT INTO categories (name, description)
SELECT 'Beverages', 'Drinks, hot and cold'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Beverages');

-- ---------------------------------------------------------------------
-- menu_items
-- ---------------------------------------------------------------------
INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Chicken Samosas', 'Crispy pastry filled with spiced chicken', 6000.00,
       'https://images.unsplash.com/photo-1601050690597-df0568f70950', TRUE, c.id
FROM categories c WHERE c.name = 'Starters'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Chicken Samosas');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Grilled Vegetable Skewers', 'Seasonal vegetables grilled with herbs', 5500.00,
       'https://images.unsplash.com/photo-1555939594-58d7cb561ad1', TRUE, c.id
FROM categories c WHERE c.name = 'Starters'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Grilled Vegetable Skewers');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Grilled Tilapia', 'Fresh tilapia grilled with lemon and spices, served with ugali', 18000.00,
       'https://images.unsplash.com/photo-1544025162-d76694265947', TRUE, c.id
FROM categories c WHERE c.name = 'Main Course'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Grilled Tilapia');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Beef Pilau', 'Spiced rice cooked with tender beef', 15000.00,
       'https://images.unsplash.com/photo-1512058564366-18510be2db19', TRUE, c.id
FROM categories c WHERE c.name = 'Main Course'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Beef Pilau');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Vegetable Curry', 'Mixed vegetables in a coconut curry sauce', 12000.00,
       'https://images.unsplash.com/photo-1631452180519-c014fe946bc7', TRUE, c.id
FROM categories c WHERE c.name = 'Main Course'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Vegetable Curry');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Chocolate Lava Cake', 'Warm chocolate cake with a molten centre', 8000.00,
       'https://images.unsplash.com/photo-1624353365286-3f8d62daad51', TRUE, c.id
FROM categories c WHERE c.name = 'Desserts'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Chocolate Lava Cake');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Fresh Fruit Salad', 'Seasonal fruits with a mint garnish', 5000.00,
       'https://images.unsplash.com/photo-1490474418585-ba9bad8fd0ea', TRUE, c.id
FROM categories c WHERE c.name = 'Desserts'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Fresh Fruit Salad');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Fresh Passion Juice', 'Freshly squeezed passion fruit juice', 3500.00,
       'https://images.unsplash.com/photo-1613478223719-2ab802602423', TRUE, c.id
FROM categories c WHERE c.name = 'Beverages'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Fresh Passion Juice');

INSERT INTO menu_items (name, description, price, image_url, available, category_id)
SELECT 'Tanzanian Coffee', 'Locally roasted coffee, brewed fresh', 3000.00,
       'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085', TRUE, c.id
FROM categories c WHERE c.name = 'Beverages'
AND NOT EXISTS (SELECT 1 FROM menu_items WHERE name = 'Tanzanian Coffee');

-- ---------------------------------------------------------------------
-- restaurant_tables
-- ---------------------------------------------------------------------
INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 1, 2, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 1);

INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 2, 2, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 2);

INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 3, 4, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 3);

INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 4, 4, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 4);

INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 5, 6, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 5);

INSERT INTO restaurant_tables (table_number, capacity, status)
SELECT 6, 8, 'AVAILABLE' WHERE NOT EXISTS (SELECT 1 FROM restaurant_tables WHERE table_number = 6);
