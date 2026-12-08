-- Run as root in MySQL Workbench. No existing data is deleted.
CREATE DATABASE IF NOT EXISTS cinemanage_db;
USE cinemanage_db;
CREATE TABLE IF NOT EXISTS clients (
 client_id INT AUTO_INCREMENT PRIMARY KEY,
 client_name VARCHAR(100) NOT NULL, business_name VARCHAR(150),
 phone VARCHAR(20), email VARCHAR(150),
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS shoots (
 shoot_id INT AUTO_INCREMENT PRIMARY KEY, client_id INT NOT NULL,
 shoot_title VARCHAR(150) NOT NULL, shoot_date DATE NOT NULL,
 shoot_time TIME NOT NULL, location VARCHAR(255), shoot_type VARCHAR(100),
 status VARCHAR(30) DEFAULT 'Scheduled', notes TEXT,
 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
 FOREIGN KEY(client_id) REFERENCES clients(client_id) ON DELETE RESTRICT ON UPDATE CASCADE
);
CREATE TABLE IF NOT EXISTS projects (
 project_id INT AUTO_INCREMENT PRIMARY KEY, client_id INT NOT NULL,
 title VARCHAR(150) NOT NULL, deadline DATE NOT NULL,
 status VARCHAR(30) NOT NULL DEFAULT 'Planned',
 total_amount DECIMAL(12,2) NOT NULL CHECK(total_amount >= 0),
 notes TEXT, FOREIGN KEY(client_id) REFERENCES clients(client_id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS payments (
 payment_id INT AUTO_INCREMENT PRIMARY KEY, project_id INT NOT NULL,
 amount DECIMAL(12,2) NOT NULL CHECK(amount > 0), payment_date DATE NOT NULL,
 method VARCHAR(30), notes TEXT,
 FOREIGN KEY(project_id) REFERENCES projects(project_id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS invoices (
 invoice_id INT AUTO_INCREMENT PRIMARY KEY, project_id INT NOT NULL,
 issued_date DATE NOT NULL, bill_to VARCHAR(255) NOT NULL,
 description VARCHAR(255) NOT NULL, total DECIMAL(12,2) NOT NULL,
 paid DECIMAL(12,2) NOT NULL, 
 FOREIGN KEY(project_id) REFERENCES projects(project_id) ON DELETE RESTRICT
);
-- Existing cinemanage_user and password are preserved.
GRANT SELECT, INSERT, UPDATE, DELETE ON cinemanage_db.* TO 'cinemanage_user'@'localhost';
SHOW TABLES;
