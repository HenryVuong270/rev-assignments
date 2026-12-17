package com.banking.operations;


import com.banking.BankOperations;
import com.banking.database.BankingRepository;
import com.banking.database.DBConnection;
import com.banking.exception.DuplicateCustomerException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAccountTypeException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.model.AccountConstants;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * JDBC implementation of the banking operations.
 *
 * Every public method opens its own connection with try-with-resources. Methods that change
 * data (deposit, withdraw, transfer) turn auto-commit off, so the balance update and the
 * transaction record(s) are committed together, or rolled back together if anything fails.
 */
public class BankingOperations implements BankOperations {

    private final BankingRepository repository = new BankingRepository();

    public static final String DEPOSIT = TransactionType.DEPOSIT.name();
    public static final String WITHDRAWAL = TransactionType.WITHDRAWAL.name();
    public static final String TRANSFER = TransactionType.TRANSFER.name();

    /** Largest value a DECIMAL(12,2) column can hold. */
    private static final BigDecimal MAX_BALANCE = AccountConstants.MAX_BALANCE;

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    private static final String ACCOUNT_COLUMNS =
            "SELECT account_number, customer_id, account_type, balance, created_date FROM accounts ";

    // ------------------------------------------------------------------
    // Customers and accounts
    // ------------------------------------------------------------------

    @Override
    public Customer createCustomer(String name, String email, String phone) throws SQLException {
        validateCustomer(name, email, phone);

        String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name.trim());
            ps.setString(2, email.trim());
            ps.setString(3, phone.trim());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Customer(keys.getInt(1), name.trim(), email.trim(), phone.trim());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // the UNIQUE constraint on customers.email is the final authority on duplicates
            throw new DuplicateCustomerException("A customer with email '" + email.trim() + "' already exists.");
        }
    }

    @Override
    public Account createAccount(int customerId, String accountType) throws InvalidAccountException, SQLException {
        String type = normalizeAccountType(accountType);

        try (Connection con = DBConnection.getConnection()) {
            if (!repository.customerExists(con, customerId)) {
                throw new InvalidAccountException("Customer ID " + customerId + " does not exist.");
            }

            LocalDate today = LocalDate.now();
            BigDecimal initialBalance = ZERO;
            if (SavingsAccount.TYPE.equals(type)) {
                initialBalance = AccountConstants.SAVINGS_MINIMUM_BALANCE;
            }

            long accountNumber = repository.nextAccountNumber(con);
            String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, accountNumber);
                ps.setInt(2, customerId);
                ps.setString(3, type);
                ps.setBigDecimal(4, initialBalance);
                ps.setDate(5, Date.valueOf(today));
                ps.executeUpdate();
                return buildAccount(accountNumber, customerId, type, initialBalance, today);
            }
        }
    }

    @Override
    public Customer getCustomer(int customerId) throws InvalidAccountException, SQLException {
        String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidAccountException("Customer ID " + customerId + " does not exist.");
                }
                return new Customer(rs.getInt("customer_id"), rs.getString("customer_name"),
                        rs.getString("email"), rs.getString("phone"));
            }
        }
    }

    @Override
    public List<Account> getAccountsByCustomer(int customerId) throws SQLException {
        String sql = ACCOUNT_COLUMNS + "WHERE customer_id = ? ORDER BY account_number";
        List<Account> accounts = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(repository.mapAccount(rs));
                }
            }
        }
        return accounts;
    }

    @Override
    public Account getAccount(long accountNumber) throws InvalidAccountException, SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return repository.loadAccount(con, accountNumber, false);
        }
    }

    @Override
    public Account getAccount(int customerId, String accountType) throws InvalidAccountException, SQLException {
        String type = normalizeAccountType(accountType);
        String sql = ACCOUNT_COLUMNS + "WHERE customer_id = ? AND account_type = ? ORDER BY account_number LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new InvalidAccountException("Customer " + customerId + " has no " + type + " account.");
                }
                return repository.mapAccount(rs);
            }
        }
    }

    // ------------------------------------------------------------------
    // Deposit, withdraw, balance
    // ------------------------------------------------------------------

    @Override
    public void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException {
        depositWithReference(accountNumber, amount);
    }

    @Override
    public String depositWithReference(long accountNumber, BigDecimal amount)
            throws InvalidAccountException, SQLException {
        BigDecimal value = validateAmount(amount);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = repository.loadAccount(con, accountNumber, true);
                account.deposit(value);
                checkBalanceLimit(account);
                repository.updateBalance(con, account);

                String reference = newReference("DEP");
                repository.insertTransaction(con, new Transaction(accountNumber, DEPOSIT, value, reference));
                con.commit();
                return reference;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } catch (InvalidAccountException e) {
                con.rollback();
                throw e;
            }

        }
    }

    @Override
    public void withdraw(long accountNumber, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        BigDecimal value = validateAmount(amount);

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = repository.loadAccount(con, accountNumber, true);
                account.withdraw(value); // throws InsufficientBalanceException
                repository.updateBalance(con, account);

                repository.insertTransaction(con, new Transaction(accountNumber, WITHDRAWAL, value, newReference("WDR")));
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } catch (InvalidAccountException | InsufficientBalanceException e) {
                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public BigDecimal getBalance(long accountNumber) throws InvalidAccountException, SQLException {
        return getAccount(accountNumber).getBalance();
    }

    // ------------------------------------------------------------------
    // Fund transfer
    // ------------------------------------------------------------------

    @Override
    public String transfer(long fromAccount, long toAccount, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException {
        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }
        BigDecimal value = validateAmount(amount);

        // ONE connection and ONE database transaction for the whole transfer
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Lock rows in ascending account-number order so two opposite transfers
                // running at the same time cannot deadlock each other.
                Account low = repository.loadAccount(con, Math.min(fromAccount, toAccount), true);
                Account high = repository.loadAccount(con, Math.max(fromAccount, toAccount), true);
                Account sender = (low.getAccountNumber() == fromAccount) ? low : high;
                Account receiver = (sender == low) ? high : low;

                sender.withdraw(value); // throws InsufficientBalanceException
                receiver.deposit(value);
                checkBalanceLimit(receiver);

                repository.updateBalance(con, sender);
                repository.updateBalance(con, receiver);

                // two rows, same reference: debit (negative) for sender, credit (positive) for receiver
                String reference = newReference("TRF");
                repository.insertTransaction(con, new Transaction(fromAccount, TRANSFER, value.negate(), reference));
                repository.insertTransaction(con, new Transaction(toAccount, TRANSFER, value, reference));

                con.commit();
                return reference;
            } catch (SQLException e) {
                con.rollback(); // undo balance updates and transaction rows together
                throw e;
            } catch (InvalidAccountException | InsufficientBalanceException e) {
                con.rollback(); // undo balance updates and transaction rows together
                throw e;
            }
        }
    }

    // ------------------------------------------------------------------
    // History and summaries
    // ------------------------------------------------------------------

    @Override
    public List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException {
        String sql = "SELECT t.transaction_id, t.account_number, t.transaction_type, t.amount, "
                + "t.transaction_reference, t.transaction_date "
                + "FROM transactions t JOIN accounts a ON a.account_number = t.account_number "
                + "WHERE a.account_number = ? "
                + "ORDER BY t.transaction_date, t.transaction_id";

        try (Connection con = DBConnection.getConnection()) {
            repository.loadAccount(con, accountNumber, false); // throws InvalidAccountException if missing

            List<Transaction> history = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        history.add(new Transaction(
                                rs.getInt("transaction_id"),
                                rs.getLong("account_number"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getString("transaction_reference"),
                                rs.getTimestamp("transaction_date").toLocalDateTime()));
                    }
                }
            }
            return history;
        }
    }

    @Override
    public List<Transaction> filterByType(List<Transaction> transactions, String type) {
        TransactionType requestedType = TransactionType.fromString(type);
        return transactions.stream()
                .filter(t -> t.getTransactionTypeEnum() == requestedType)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, BigDecimal> summarizeByType(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getTransactionTypeEnum().name(),
                        TreeMap::new,
                        Collectors.reducing(ZERO,
                                t -> t.isCredit() ? t.getAmount().abs() : t.getAmount().abs().negate(),
                                BigDecimal::add)));
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    /** Polymorphism: the right subclass is chosen from the stored account type. */
    private Account buildAccount(long number, int customerId, String type, BigDecimal balance, LocalDate created) {
        if (CurrentAccount.TYPE.equalsIgnoreCase(type)) {
            return new CurrentAccount(number, customerId, balance, created);
        }
        return new SavingsAccount(number, customerId, balance, created);
    }

    private String newReference(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private String normalizeAccountType(String accountType) {
        if (SavingsAccount.TYPE.equalsIgnoreCase(accountType)) {
            return SavingsAccount.TYPE;
        }
        if (CurrentAccount.TYPE.equalsIgnoreCase(accountType)) {
            return CurrentAccount.TYPE;
        }
        throw new InvalidAccountTypeException("Account type must be Savings or Current.");
    }

    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidAmountException("Amount can have at most two decimal places.");
        }
        return amount.setScale(2);
    }

    private void checkBalanceLimit(Account account) {
        if (account.getBalance().compareTo(MAX_BALANCE) > 0) {
            throw new IllegalArgumentException("Account " + account.getAccountNumber()
                    + " cannot hold more than " + MAX_BALANCE.toPlainString() + ".");
        }
    }

    private void validateCustomer(String name, String email, String phone) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new IllegalArgumentException("Name is required and must be at most 100 characters.");
        }
        if (email == null || email.trim().length() > 100
                || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Please enter a valid email address (at most 100 characters).");
        }
        if (phone == null || !phone.trim().matches("^\\+?[0-9]{7,14}$")) {
            throw new IllegalArgumentException("Phone must be 7-14 digits, optionally starting with '+'.");
        }
    }
}
