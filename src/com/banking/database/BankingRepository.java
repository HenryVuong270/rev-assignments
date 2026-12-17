package com.banking.database;

import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class BankingRepository {

    private static final String ACCOUNT_COLUMNS =
            "SELECT account_number, customer_id, account_type, balance, created_date FROM accounts ";

    public Account loadAccount(Connection con, long accountNumber, boolean lockRow)
            throws SQLException, InvalidAccountException {
        String sql = ACCOUNT_COLUMNS + "WHERE account_number = ?" + (lockRow ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
                }
                return mapAccount(rs);
            }
        }
    }

    public void updateBalance(Connection con, Account account) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            ps.setBigDecimal(1, account.getBalance());
            ps.setLong(2, account.getAccountNumber());
            ps.executeUpdate();
        }
    }

    public void insertTransaction(Connection con, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(account_number, transaction_type, amount, transaction_reference, transaction_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, transaction.getAccountNumber());
            ps.setString(2, transaction.getTransactionType());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setString(4, transaction.getTransactionReference());
            ps.setTimestamp(5, Timestamp.valueOf(transaction.getTransactionDate()));
            ps.executeUpdate();
        }
    }

    public boolean customerExists(Connection con, int customerId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM customers WHERE customer_id = ?")) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public long nextAccountNumber(Connection con) throws SQLException {
        // Fallback strategy for schemas where account_number is NOT AUTO_INCREMENT.
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(account_number), 1000000000) + 1 FROM accounts")) {
            if (!rs.next()) {
                throw new SQLException("Unable to compute next account number.");
            }
            return rs.getLong(1);
        }
    }

    public Account mapAccount(ResultSet rs) throws SQLException {
        return buildAccount(
                rs.getLong("account_number"),
                rs.getInt("customer_id"),
                rs.getString("account_type"),
                validateDatabaseBalance(rs.getBigDecimal("balance")),
                rs.getDate("created_date").toLocalDate());
    }

    private Account buildAccount(long number, int customerId, String type,
                                 BigDecimal balance, java.time.LocalDate created) {
        if (CurrentAccount.TYPE.equalsIgnoreCase(type)) {
            return new CurrentAccount(number, customerId, balance, created);
        }
        if (SavingsAccount.TYPE.equalsIgnoreCase(type)) {
            return new SavingsAccount(number, customerId, balance, created);
        }
        throw new IllegalArgumentException("Unknown account type: " + type);
    }

    private BigDecimal validateDatabaseBalance(BigDecimal balance) {
        if (balance == null) {
            throw new IllegalArgumentException("Database account balance cannot be null.");
        }
        if (balance.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Database account balance can have at most two decimal places.");
        }
        if (balance.signum() < 0) {
            throw new IllegalArgumentException("Database account balance cannot be negative.");
        }
        return balance.setScale(2);
    }
}