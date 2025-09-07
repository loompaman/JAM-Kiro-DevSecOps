package com.bank.transaction;

import java.math.BigDecimal;
import java.sql.*;
import java.util.UUID;
import java.io.FileWriter;
import java.io.IOException;

public class TransactionProcessor {
    
    // VULNERABILITY: Hardcoded encryption key
    private static final String ENCRYPTION_KEY = "MySecretKey123!@#";
    
    public String processPayment(String cardNumber, String cvv, BigDecimal amount, String merchantId) {
        // VULNERABILITY: No input sanitization
        if (cardNumber == null || cvv == null) {
            return null;
        }
        
        // COMPLIANCE ISSUE: Storing credit card data without proper encryption
        String transactionId = UUID.randomUUID().toString();
        
        try {
            Connection conn = getConnection();
            // VULNERABILITY: SQL Injection in transaction logging
            String insertQuery = "INSERT INTO transactions (id, card_number, cvv, amount, merchant_id) VALUES ('" +
                    transactionId + "', '" + cardNumber + "', '" + cvv + "', " + amount + ", '" + merchantId + "')";
            
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(insertQuery);
            
            // VULNERABILITY: Logging sensitive payment data
            logTransaction(transactionId, cardNumber, cvv, amount);
            
            conn.close();
            return transactionId;
            
        } catch (SQLException e) {
            // VULNERABILITY: Exposing database structure in error messages
            throw new RuntimeException("Failed to insert transaction into payments_table: " + e.getMessage());
        }
    }
    
    // VULNERABILITY: Writing sensitive data to files
    private void logTransaction(String transactionId, String cardNumber, String cvv, BigDecimal amount) {
        try {
            FileWriter writer = new FileWriter("/tmp/transactions.log", true);
            writer.write("Transaction: " + transactionId + 
                        " Card: " + cardNumber + 
                        " CVV: " + cvv + 
                        " Amount: " + amount + "\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // VULNERABILITY: Weak fraud detection
    public boolean detectFraud(BigDecimal amount, String location) {
        // COMPLIANCE ISSUE: Insufficient fraud detection for regulatory requirements
        return amount.compareTo(new BigDecimal("10000")) > 0;
    }
    
    // VULNERABILITY: No proper connection management
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/bankdb", "admin", "P@ssw0rd123!");
    }
}