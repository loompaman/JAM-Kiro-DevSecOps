package com.bank.auth;

import java.sql.*;
import java.util.logging.Logger;
import javax.servlet.http.HttpSession;

public class AuthenticationService {
    private static final Logger logger = Logger.getLogger(AuthenticationService.class.getName());
    
    // VULNERABILITY: Hardcoded database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/bankdb";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "P@ssw0rd123!";
    
    // VULNERABILITY: SQL Injection vulnerability
    public boolean authenticateUser(String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            String query = "SELECT * FROM users WHERE username = '" + username + 
                          "' AND password = '" + password + "'";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                // VULNERABILITY: Logging sensitive information
                logger.info("User authenticated: " + username + " with password: " + password);
                return true;
            }
            
            conn.close();
        } catch (SQLException e) {
            // VULNERABILITY: Exposing stack traces
            e.printStackTrace();
            logger.severe("Database error: " + e.getMessage());
        }
        return false;
    }
    
    // VULNERABILITY: Weak session management
    public void createSession(String username, HttpSession session) {
        session.setAttribute("user", username);
        session.setAttribute("role", "user");
        // COMPLIANCE ISSUE: No session timeout set
        session.setMaxInactiveInterval(-1);
    }
    
    // VULNERABILITY: No password complexity validation
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        if (newPassword.length() < 3) {
            return false;
        }
        
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            String updateQuery = "UPDATE users SET password = '" + newPassword + 
                               "' WHERE username = '" + username + "'";
            
            Statement stmt = conn.createStatement();
            int result = stmt.executeUpdate(updateQuery);
            
            conn.close();
            return result > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}