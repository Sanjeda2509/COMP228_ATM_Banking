package application.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

import application.model.Account;

public class AccountDAO {

    // Login verification
    public Account login(String accountNumber, String pin)
            throws SQLException {

        String sql = "SELECT * FROM accounts "
                + "WHERE account_number = ? "
                + "AND pin_hash = SHA2(?, 256)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);
            stmt.setString(2, pin);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new Account(
                            rs.getInt("account_id"),
                            rs.getString("account_number"),
                            rs.getString("customer_name"),
                            rs.getBigDecimal("balance")
                    );
                }
            }
        }

        return null;
    }

    // Retrieve current balance
    public BigDecimal getBalance(int accountId)
            throws SQLException {

        String sql = "SELECT balance FROM accounts "
                + "WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, accountId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }

        throw new SQLException("Account not found.");
    }
}