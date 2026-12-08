package application.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import application.dao.AccountDAO;
import application.dao.TransactionDAO;
import application.model.Account;
import application.model.BankTransaction;

public class AtmService {

    private final AccountDAO accountDAO = new AccountDAO();

    private final TransactionDAO transactionDAO =
            new TransactionDAO();

    // Login verification
    public Account login(String accountNumber, String pin)
            throws SQLException {

        if (accountNumber == null || accountNumber.isBlank()
                || pin == null || pin.isBlank()) {

            throw new IllegalArgumentException(
                    "Please enter account number and PIN.");
        }

        return accountDAO.login(accountNumber.trim(), pin);
    }

    // Retrieve balance
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        return accountDAO.getBalance(accountId);
    }

    // Deposit money
    public BigDecimal deposit(int accountId, String amountText)
            throws SQLException {

        BigDecimal amount = validateAmount(amountText);

        return transactionDAO.deposit(accountId, amount);
    }

    // Withdraw money
    public BigDecimal withdraw(int accountId, String amountText)
            throws SQLException {

        BigDecimal amount = validateAmount(amountText);

        return transactionDAO.withdraw(accountId, amount);
    }

    // Retrieve transaction history
    public List<BankTransaction> getTransactionHistory(
            int accountId) throws SQLException {

        return transactionDAO.getTransactionHistory(accountId);
    }

    // Validate transaction amount
    private BigDecimal validateAmount(String amountText) {

        if (amountText == null || amountText.isBlank()) {

            throw new IllegalArgumentException(
                    "Please enter an amount.");
        }

        String text = amountText.trim();

        if (!text.matches("[0-9]+(\\.[0-9]{1,2})?")) {

            throw new IllegalArgumentException(
                    "Enter a valid amount with up to two decimal places.");
        }

        BigDecimal amount = new BigDecimal(text);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero.");
        }

        return amount;
    }
}