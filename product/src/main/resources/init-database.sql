-- Database initialization script
-- Run this in PostgreSQL to create the database and basic structure

-- Create database if it doesn't exist
SELECT 'CREATE DATABASE product'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'product')\gexec

-- Connect to the product database
\c product;

-- Create products table if it doesn't exist
CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    category VARCHAR(100),
    weight DOUBLE PRECISION,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    featured BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    seller_id BIGINT,
    warehouse_id BIGINT
);

-- Create users table if it doesn't exist
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'BUYER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create sellers table if it doesn't exist
CREATE TABLE IF NOT EXISTS sellers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    company_name VARCHAR(255),
    business_email VARCHAR(100),
    business_phone VARCHAR(20),
    business_address TEXT,
    description TEXT,
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create warehouses table if it doesn't exist
CREATE TABLE IF NOT EXISTS warehouses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    address TEXT,
    city VARCHAR(100),
    country VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert sample data if tables are empty
INSERT INTO users (username, email, password, first_name, last_name, role) 
SELECT 'admin', 'admin@example.com', '$2a$10$rDmFN6ZqJdcQjKvXpQqK8eQqKvXpQqK8eQqKvXpQqK8eQqKvXpQqK8', 'Admin', 'User', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO warehouses (name, address, city, country)
SELECT 'Main Warehouse', '123 Main St', 'New York', 'USA'
WHERE NOT EXISTS (SELECT 1 FROM warehouses WHERE name = 'Main Warehouse');

-- Insert sample products if none exist
INSERT INTO products (name, description, price, stock, category, featured)
SELECT 'Sample Product 1', 'This is a sample product description', 29.99, 100, 'Electronics', true
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Sample Product 1');

INSERT INTO products (name, description, price, stock, category, featured)
SELECT 'Sample Product 2', 'Another sample product description', 49.99, 50, 'Clothing', false
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Sample Product 2');

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE product TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO postgres;
