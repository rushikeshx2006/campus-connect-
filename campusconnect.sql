
CREATE DATABASE IF NOT EXISTS campusconnect;
USE campusconnect;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_type VARCHAR(20) NOT NULL,          -- 'Lost' or 'Found'
    item_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(150) NOT NULL,
    item_date VARCHAR(30) NOT NULL,          -- YYYY-MM-DD
    reported_by VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Active', -- 'Lost', 'Found', 'Returned', 'Resolved'
    user_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- -------------------------------------------------------
-- Sample Data: Users
-- -------------------------------------------------------
INSERT INTO users (user_id, name, email, username, password) VALUES
(1, 'Admin User', 'admin@campus.edu', 'admin', 'admin123'),
(2, 'Rahul Sharma', 'rahul.s@campus.edu', 'rahul', 'rahul123'),
(3, 'Priya Patel', 'priya.p@campus.edu', 'priya', 'priya123'),
(4, 'Sneha Roy', 'sneha.r@campus.edu', 'sneha', 'sneha123');

-- -------------------------------------------------------
-- Sample Data: Items (Lost and Found)
-- -------------------------------------------------------
INSERT INTO items (item_id, item_type, item_name, category, description, location, item_date, reported_by, status, user_id) VALUES
(1, 'Lost', 'Dell Inspiron 15 Laptop', 'Electronics', 'Black Dell laptop inside a gray sleeve. Has sticker of GitHub on lid.', 'Central Library, 2nd Floor', '2026-11-18', 'Rahul Sharma', 'Lost', 2),
(2, 'Found', 'College ID Card (Aman Verma)', 'Documents & IDs', 'Computer Engineering student ID card found on dining table.', 'Main Canteen', '2026-11-19', 'Priya Patel', 'Found', 3),
(3, 'Lost', 'Casio fx-991EX Calculator', 'Electronics', 'Scientific calculator with name initials "SR" written on back cover.', 'Room 302, Engineering Block', '2026-11-17', 'Sneha Roy', 'Lost', 4),
(4, 'Found', 'Titan Silver Wristwatch', 'Accessories', 'Men\'s analog silver wristwatch with stainless steel strap.', 'Basketball Court Bench', '2026-11-16', 'Amit Kumar', 'Returned', 1),
(5, 'Lost', 'Blue Fastrack Backpack', 'Wallets & Bags', 'Contains mechanical drawing instruments and semester notes.', 'Bus Stop near Gate 1', '2026-11-18', 'Rohan Gupta', 'Lost', 2),
(6, 'Found', 'Honda Bike Key with Keychain', 'Keys', 'Single Honda ignition key with red silicone keychain.', 'Parking Lot B, Row 4', '2026-11-19', 'Vikram Singh', 'Resolved', 3),
(7, 'Lost', 'Data Structures by Lipschutz', 'Books & Notes', 'Paperback textbook with highlighted chapters on Trees and Graphs.', 'Reading Room A', '2026-11-15', 'Ananya Sen', 'Returned', 4),
(8, 'Found', 'Apple AirPods Pro Case', 'Electronics', 'White wireless charging case found under seat in seminar hall.', 'Seminar Hall 1', '2026-11-19', 'Neha Joshi', 'Found', 1);

-- Verify records
SELECT COUNT(*) AS total_users FROM users;
SELECT COUNT(*) AS total_items FROM items;
