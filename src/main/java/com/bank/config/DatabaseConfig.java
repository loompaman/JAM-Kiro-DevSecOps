package com.bank.config;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    
    // VULNERABILITY: Hardcoded database credentials in source code
    public static final String DB_HOST = "prod-db-server.bank.com";
    public static final String DB_NAME = "banking_production";
    public static final String DB_USER = "root";
    public static final String DB_PASSWORD = "BankAdmin2024!@#$";
    public static final String DB_URL = "jdbc:mysql://" + DB_HOST + ":3306/" + DB_NAME;
    
    // VULNERABILITY: Weak SSL configuration
    public static final String DB_URL_WITH_SSL = DB_URL + "?useSSL=false&allowPublicKeyRetrieval=true";
    
    // VULNERABILITY: No connection pooling, potential resource exhaustion
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // VULNERABILITY: Using root credentials for application
            return DriverManager.getConnection(DB_URL_WITH_SSL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found", e);
        }
    }
    
    // VULNERABILITY: Admin connection with elevated privileges
    public static Connection getAdminConnection() throws SQLException {
        // VULNERABILITY: Separate admin credentials also hardcoded
        String adminUser = "bank_admin";
        String adminPassword = "SuperSecretAdminPass123!";
        
        return DriverManager.getConnection(DB_URL_WITH_SSL, adminUser, adminPassword);
    }
    
    // VULNERABILITY: Test database credentials exposed
    public static Connection getTestConnection() throws SQLException {
        String testUrl = "jdbc:mysql://test-db.bank.com:3306/banking_test";
        String testUser = "test_user";
        String testPassword = "test123"; // VULNERABILITY: Weak test password
        
        return DriverManager.getConnection(testUrl, testUser, testPassword);
    }
    
    // COMPLIANCE ISSUE: No database encryption configuration
    public static void configureEncryption() {
        // COMPLIANCE ISSUE: No implementation of database encryption
        // Required for PCI DSS compliance
        System.out.println("Database encryption not configured");
    }
}