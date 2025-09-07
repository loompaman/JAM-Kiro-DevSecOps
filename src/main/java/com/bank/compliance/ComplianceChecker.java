package com.bank.compliance;

import java.math.BigDecimal;
import java.util.Date;
import java.util.regex.Pattern;

public class ComplianceChecker {
    
    // COMPLIANCE ISSUE: Hardcoded regulatory thresholds
    private static final BigDecimal AML_THRESHOLD = new BigDecimal("10000");
    private static final String ADMIN_PASSWORD = "compliance123"; // VULNERABILITY: Hardcoded admin password
    
    // COMPLIANCE ISSUE: Insufficient AML (Anti-Money Laundering) checks
    public boolean checkAMLCompliance(String customerId, BigDecimal amount, String transactionType) {
        // VULNERABILITY: No proper customer verification
        if (amount.compareTo(AML_THRESHOLD) > 0) {
            // COMPLIANCE ISSUE: No proper reporting to authorities
            System.out.println("Large transaction detected for customer: " + customerId);
            return false;
        }
        return true;
    }
    
    // COMPLIANCE ISSUE: Weak KYC (Know Your Customer) validation
    public boolean performKYCCheck(String customerId, String ssn, String address) {
        // VULNERABILITY: No SSN format validation
        if (ssn == null || ssn.length() != 9) {
            return false;
        }
        
        // COMPLIANCE ISSUE: No actual identity verification
        // Should integrate with government databases
        return true;
    }
    
    // COMPLIANCE ISSUE: Inadequate audit logging
    public void logComplianceEvent(String eventType, String details) {
        // VULNERABILITY: No secure audit trail
        System.out.println(new Date() + " - " + eventType + ": " + details);
        // COMPLIANCE ISSUE: Audit logs should be tamper-proof and encrypted
    }
    
    // VULNERABILITY: Weak access control for compliance functions
    public boolean authorizeComplianceAccess(String username, String password) {
        // VULNERABILITY: Plain text password comparison
        return "compliance_admin".equals(username) && ADMIN_PASSWORD.equals(password);
    }
    
    // COMPLIANCE ISSUE: Missing GDPR data retention policies
    public void processDataRetention(String customerId) {
        // COMPLIANCE ISSUE: No implementation of data retention rules
        // Should automatically delete customer data after retention period
    }
    
    // COMPLIANCE ISSUE: No proper consent management
    public boolean checkDataProcessingConsent(String customerId) {
        // COMPLIANCE ISSUE: Always returns true, no actual consent verification
        return true;
    }
}