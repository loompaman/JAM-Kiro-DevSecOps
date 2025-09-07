package com.bank.account;

import java.math.BigDecimal;
import java.io.Serializable;

public class Account implements Serializable {
    private String accountNumber;
    private BigDecimal balance;
    private String customerSSN; // COMPLIANCE ISSUE: Storing SSN without encryption
    private String customerName;
    
    // VULNERABILITY: No access control on sensitive data
    public String getCustomerSSN() {
        return customerSSN;
    }
    
    public void setCustomerSSN(String customerSSN) {
        // COMPLIANCE ISSUE: No SSN format validation
        this.customerSSN = customerSSN;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public String getCustomerName() {
        return customerName;
    }
    
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    
    // VULNERABILITY: toString exposes sensitive information
    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", balance=" + balance +
                ", customerSSN='" + customerSSN + '\'' +
                ", customerName='" + customerName + '\'' +
                '}';
    }
}