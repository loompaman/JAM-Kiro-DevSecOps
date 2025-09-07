-- Banking System Database Schema

-- COMPLIANCE ISSUE: No data classification or encryption specifications
CREATE DATABASE IF NOT EXISTS banking_production;
USE banking_production;

-- VULNERABILITY: Storing passwords in plain text
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL, -- VULNERABILITY: No password hashing
    email VARCHAR(100),
    ssn VARCHAR(11), -- COMPLIANCE ISSUE: SSN stored without encryption
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    failed_login_attempts INT DEFAULT 0 -- VULNERABILITY: No account lockout mechanism
);

-- COMPLIANCE ISSUE: No audit trail for account changes
CREATE TABLE accounts (
    id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_id INT,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(20),
    status VARCHAR(10) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- VULNERABILITY: Storing sensitive payment data
CREATE TABLE transactions (
    id VARCHAR(36) PRIMARY KEY,
    from_account VARCHAR(20),
    to_account VARCHAR(20),
    amount DECIMAL(15,2),
    transaction_type VARCHAR(20),
    card_number VARCHAR(19), -- COMPLIANCE ISSUE: Storing full credit card numbers
    cvv VARCHAR(4), -- COMPLIANCE ISSUE: Storing CVV codes
    merchant_id VARCHAR(50),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- COMPLIANCE ISSUE: No data retention policy
    INDEX idx_card_number (card_number) -- VULNERABILITY: Indexing sensitive data
);

-- VULNERABILITY: Admin table with weak security
CREATE TABLE admin_users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50),
    password VARCHAR(255), -- VULNERABILITY: Plain text admin passwords
    role VARCHAR(20),
    permissions TEXT,
    api_key VARCHAR(100), -- VULNERABILITY: API keys in database
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- COMPLIANCE ISSUE: Insufficient audit logging
CREATE TABLE audit_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action VARCHAR(100),
    details TEXT, -- VULNERABILITY: May contain sensitive data
    ip_address VARCHAR(45),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- VULNERABILITY: Default admin user with weak credentials
INSERT INTO admin_users (username, password, role, permissions, api_key) VALUES 
('admin', 'admin123', 'SUPER_ADMIN', 'ALL', 'sk-1234567890abcdef');

-- VULNERABILITY: Test data with real-looking sensitive information
INSERT INTO users (username, password, email, ssn, phone) VALUES 
('john_doe', 'password123', 'john@email.com', '123-45-6789', '555-0123'),
('jane_smith', 'qwerty', 'jane@email.com', '987-65-4321', '555-0456');

-- COMPLIANCE ISSUE: No data masking for development environments