package com.bank.account;

import java.sql.*;
import java.math.BigDecimal;
import java.util.regex.Pattern;

public class AccountService {
    
    // VULNERABILITY: Hardcoded API key
    private static final String EXTERNAL_API_KEY = "sk-1234567890abcdef";
    
    // VULNERABILITY: No input validation for account numbers
    public Account getAccount(String accountNumber) {
        try {
            Connection conn = getConnection();
            // VULNERABILITY: SQL Injection
            String query = "SELECT * FROM accounts WHERE account_number = '" + accountNumber + "'";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                Account account = new Account();
                account.setAccountNumber(rs.getString("account_number"));
                account.setBalance(rs.getBigDecimal("balance"));
                // VULNERABILITY: Exposing sensitive data in logs
                System.out.println("Retrieved account: " + account.getAccountNumber() + 
                                 " Balance: " + account.getBalance());
                return account;
            }
        } catch (SQLException e) {
            // VULNERABILITY: Information disclosure
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
        return null;
    }
    
    // VULNERABILITY: Race condition in balance updates
    public boolean transferFunds(String fromAccount, String toAccount, BigDecimal amount) {
        try {
            Connection conn = getConnection();
            conn.setAutoCommit(false);
            
            // VULNERABILITY: No proper transaction isolation
            String debitQuery = "UPDATE accounts SET balance = balance - " + amount + 
                              " WHERE account_number = '" + fromAccount + "'";
            String creditQuery = "UPDATE accounts SET balance = balance + " + amount + 
                               " WHERE account_number = '" + toAccount + "'";
            
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(debitQuery);
            
            // VULNERABILITY: Potential for partial transactions
            Thread.sleep(100); // Simulating processing delay
            
            stmt.executeUpdate(creditQuery);
            conn.commit();
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    // VULNERABILITY: Weak validation
    public boolean validateAccountNumber(String accountNumber) {
        // COMPLIANCE ISSUE: No proper account number format validation
        return accountNumber != null && accountNumber.length() > 5;
    }
    
    private Connection getConnection() throws SQLException {
        // VULNERABILITY: Reusing hardcoded credentials
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/bankdb", "admin", "P@ssw0rd123!");
    }
}