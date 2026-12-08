package application.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import application.model.BankTransaction;

public class TransactionDAO {

    // Deposit money
    public BigDecimal deposit(int accountId, BigDecimal amount)
            throws SQLException {

        return processTransaction(accountId, amount, "DEPOSIT");
    }

    // Withdraw money
    public BigDecimal withdraw(int accountId, BigDecimal amount)
            throws SQLException {

        return processTransaction(accountId, amount, "WITHDRAWAL");
    }

    // Process deposit and withdrawal
    private BigDecimal processTransaction(int accountId,
            BigDecimal amount, String type) throws SQLException {

        // Validate amount
        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0 ||
                amount.scale() > 2) {

            throw new SQLException("Invalid transaction amount.");
        }

        String selectSql = "SELECT balance FROM accounts "
                + "WHERE account_id = ? FOR UPDATE";

        String updateSql = "UPDATE accounts SET balance = ? "
                + "WHERE account_id = ?";

        String insertSql = "INSERT INTO transactions "
                + "(account_id, transaction_type, amount, balance_after) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                BigDecimal currentBalance;
                BigDecimal newBalance;

                // Lock and retrieve current balance
                try (PreparedStatement stmt =
                        conn.prepareStatement(selectSql)) {

                    stmt.setInt(1, accountId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Account not found.");
                        }

                        currentBalance = rs.getBigDecimal("balance");
                    }
                }

                // Calculate new balance
                if (type.equals("DEPOSIT")) {

                    newBalance = currentBalance.add(amount);

                } else {

                    if (currentBalance.compareTo(amount) < 0) {
                        throw new SQLException("Insufficient funds.");
                    }

                    newBalance = currentBalance.subtract(amount);
                }

                // Update account balance
                try (PreparedStatement stmt =
                        conn.prepareStatement(updateSql)) {

                    stmt.setBigDecimal(1, newBalance);
                    stmt.setInt(2, accountId);
                    stmt.executeUpdate();
                }

                // Insert transaction history
                try (PreparedStatement stmt =
                        conn.prepareStatement(insertSql)) {

                    stmt.setInt(1, accountId);
                    stmt.setString(2, type);
                    stmt.setBigDecimal(3, amount);
                    stmt.setBigDecimal(4, newBalance);

                    stmt.executeUpdate();
                }

                // Save both database operations
                conn.commit();

                return newBalance;

            } catch (SQLException | RuntimeException e) {

                // Cancel incomplete transaction
                conn.rollback();

                throw e;
            }
        }
    }

    // Retrieve transaction history
    public List<BankTransaction> getTransactionHistory(int accountId)
            throws SQLException {

        List<BankTransaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE account_id = ? "
                + "ORDER BY transaction_time DESC, transaction_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    BankTransaction transaction =
                            new BankTransaction(
                                rs.getLong("transaction_id"),
                                rs.getInt("account_id"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getBigDecimal("balance_after"),
                                rs.getTimestamp("transaction_time")
                                  .toLocalDateTime()
                            );

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }
}