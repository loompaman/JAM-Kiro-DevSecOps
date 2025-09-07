package com.bank.api;

import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/banking")
public class BankingController {
    
    // VULNERABILITY: No authentication required for sensitive operations
    @PostMapping("/transfer")
    public String transferFunds(@RequestParam String fromAccount, 
                               @RequestParam String toAccount, 
                               @RequestParam BigDecimal amount) {
        
        // VULNERABILITY: No authorization checks
        // VULNERABILITY: No input validation
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Invalid amount";
        }
        
        // VULNERABILITY: Direct database query construction
        String query = "UPDATE accounts SET balance = balance - " + amount + 
                      " WHERE account_number = '" + fromAccount + "'";
        
        return "Transfer completed";
    }
    
    // VULNERABILITY: Sensitive data exposure in API response
    @GetMapping("/account/{accountNumber}")
    public String getAccountDetails(@PathVariable String accountNumber, HttpServletRequest request) {
        
        // VULNERABILITY: No rate limiting
        // VULNERABILITY: Path traversal potential
        if (accountNumber.contains("../")) {
            return "Invalid account number";
        }
        
        // VULNERABILITY: Exposing internal system information
        return "Account: " + accountNumber + 
               " Server: " + System.getProperty("user.name") + 
               " Database: jdbc:mysql://localhost:3306/bankdb";
    }
    
    // VULNERABILITY: XSS vulnerability
    @PostMapping("/feedback")
    public String submitFeedback(@RequestParam String feedback, @RequestParam String customerName) {
        // VULNERABILITY: No input sanitization
        return "<html><body>Thank you " + customerName + " for your feedback: " + feedback + "</body></html>";
    }
    
    // VULNERABILITY: CSRF vulnerability - no CSRF protection
    @PostMapping("/admin/deleteAccount")
    public String deleteAccount(@RequestParam String accountNumber) {
        // VULNERABILITY: No admin authentication
        // VULNERABILITY: No confirmation required for destructive operation
        return "Account " + accountNumber + " deleted successfully";
    }
    
    // VULNERABILITY: Information disclosure
    @GetMapping("/debug/config")
    public String getSystemConfig() {
        return "Database URL: jdbc:mysql://localhost:3306/bankdb\n" +
               "Admin User: admin\n" +
               "API Key: sk-1234567890abcdef\n" +
               "Environment: production";
    }
}