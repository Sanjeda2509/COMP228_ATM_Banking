package application.model;

import java.math.BigDecimal;

public class Account {

    private int accountId;
    private String accountNumber;
    private String customerName;
    private BigDecimal balance;

    // Constructor
    public Account(int accountId, String accountNumber,
                   String customerName, BigDecimal balance) {

        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }

    // Getter Methods
    public int getAccountId() {
        return accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    // Setter Method
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}