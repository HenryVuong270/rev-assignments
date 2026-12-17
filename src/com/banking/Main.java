package com.banking;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final BankingOperations bank = new BankingOperations();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final InputUtility INPUT = new InputUtility(new Scanner(System.in));

    public static void main(String[] args) {
        if (!DBConnection.testConnection()) {
            System.out.println("Cannot start without the database. Check resources/db.properties "
                    + "and make sure MySQL is running and banking_db exists (see resources/schema.sql).");
            return;
        }

        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = INPUT.readMenuChoice("Enter your choice: ");
                try {
                    switch (choice) {
                        case 1:
                            createCustomer();
                            break;
                        case 2:
                            createAccount();
                            break;
                        case 3:
                            viewCustomerDetails();
                            break;
                        case 4:
                            depositMoney();
                            break;
                        case 5:
                            withdrawMoney();
                            break;
                        case 6:
                            checkBalance();
                            break;
                        case 7:
                            transferMoney();
                            break;
                        case 8:
                            viewTransactionHistory();
                            break;
                        case 9:
                            System.out.println("\nThank you for using the Banking Management System. Goodbye!");
                            running = false;
                            break;
                        default:
                            System.out.println("\nInvalid choice. Please enter a number between 1 and 9.");
                    }
                } catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
                    System.out.println("\nError: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("\nDatabase error: " + e.getMessage());
                } catch (NoSuchElementException e) {
                    throw e; // console input was closed; handled below
                } catch (RuntimeException e) {
                    System.out.println("\nUnexpected error: " + e);
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("       BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println();
        System.out.println("1. Create Customer");
        System.out.println("2. Create Bank Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("9. Exit");
        System.out.println();
    }

    private static void createCustomer() throws SQLException {
        String name = INPUT.readString("Customer name: ");
        String email = INPUT.readString("Email: ");
        String phone = INPUT.readString("Phone number: ");
        Customer customer = bank.createCustomer(name, email, phone);
        System.out.println("\nCustomer created successfully. Customer ID: " + customer.getCustomerId());
    }

    private static void createAccount() throws InvalidAccountException, SQLException {
        int customerId = INPUT.readInt("Customer ID: ");
        System.out.println("Account type:  1. Savings   2. Current");
        int typeChoice = INPUT.readMenuChoice("Select account type: ");
        String type;
        if (typeChoice == 1) {
            type = "Savings";
        } else if (typeChoice == 2) {
            type = "Current";
        } else {
            System.out.println("\nInvalid account type choice.");
            return;
        }
        Account account = bank.createAccount(customerId, type);
        System.out.println("\nAccount created successfully. Account number: " + account.getAccountNumber());
    }

    private static void viewCustomerDetails() throws InvalidAccountException, SQLException {
        int customerId = INPUT.readInt("Customer ID: ");
        Customer customer = bank.getCustomer(customerId);
        System.out.println("\n" + customer);
        List<Account> accounts = bank.getAccountsByCustomer(customerId);
        if (accounts.isEmpty()) {
            System.out.println("No accounts for this customer yet.");
        } else {
            System.out.println("Accounts:");
            accounts.forEach(a -> System.out.println("  " + a));
        }
    }

    private static void depositMoney() throws InvalidAccountException, SQLException {
        long accountNumber = INPUT.readLong("Account number: ");
        BigDecimal amount = INPUT.readAmount("Deposit amount: ");
        String reference = bank.depositWithReference(accountNumber, amount);
        System.out.println("\nDeposit successful. Reference: " + reference);
        System.out.println("New balance: " + bank.getBalance(accountNumber).toPlainString());
    }

    private static void withdrawMoney() throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long accountNumber = INPUT.readLong("Account number: ");
        BigDecimal amount = INPUT.readAmount("Withdrawal amount: ");
        bank.withdraw(accountNumber, amount);
        System.out.println("\nWithdrawal successful.");
        System.out.println("New balance: " + bank.getBalance(accountNumber).toPlainString());
    }

    private static void checkBalance() throws InvalidAccountException, SQLException {
        long accountNumber = INPUT.readLong("Account number: ");
        System.out.println("\nCurrent balance: " + bank.getBalance(accountNumber).toPlainString());
    }

    private static void transferMoney() throws InvalidAccountException, InsufficientBalanceException, SQLException {
        long from = INPUT.readLong("Sender account number: ");
        long to = INPUT.readLong("Receiver account number: ");
        BigDecimal amount = INPUT.readAmount("Transfer amount: ");
        String reference = bank.transfer(from, to, amount);
        System.out.println("\nTransfer successful. Reference: " + reference);
        System.out.println("Sender's new balance: " + bank.getBalance(from).toPlainString());
    }

    private static void viewTransactionHistory() throws InvalidAccountException, SQLException {
        long accountNumber = INPUT.readLong("Account number: ");
        List<Transaction> history = bank.getTransactionHistory(accountNumber);
        if (history.isEmpty()) {
            System.out.println("\nNo transactions found for account " + accountNumber + ".");
            return;
        }

        System.out.println();
        printTransactions(history);
        printSummary(history);

        String type = INPUT.readOptional(
                "\nFilter by type (DEPOSIT / WITHDRAWAL / TRANSFER) or press Enter to skip: ");
        if (!type.isEmpty()) {
            List<Transaction> filtered = bank.filterByType(history, type);
            if (filtered.isEmpty()) {
                System.out.println("\nNo " + type.toUpperCase() + " transactions found.");
            } else {
                System.out.println();
                printTransactions(filtered);
            }
        }
    }

    private static void printTransactions(List<Transaction> transactions) {
        System.out.printf("%-20s %-12s %15s  %s%n", "Date", "Type", "Amount", "Reference");
        System.out.println("---------------------------------------------------------------------");
        for (Transaction t : transactions) {
            String sign = t.isCredit() ? "+" : "-";
            System.out.printf("%-20s %-12s %15s  %s%n",
                    t.getTransactionDate().format(DATE_FORMAT),
                    t.getTransactionType(),
                    sign + t.getAmount().abs().toPlainString(),
                    t.getTransactionReference() == null ? "-" : t.getTransactionReference());
        }
    }

    /** Stream API: totals calculated from the transactions already loaded into the list. */
    private static void printSummary(List<Transaction> transactions) {
        BigDecimal moneyIn = transactions.stream()
                .filter(Transaction::isCredit)
                .map(t -> t.getAmount().abs())
                .reduce(ZERO, BigDecimal::add);
        BigDecimal moneyOut = transactions.stream()
                .filter(t -> !t.isCredit())
                .map(t -> t.getAmount().abs())
                .reduce(ZERO, BigDecimal::add);

        System.out.println("\nSummary: " + transactions.size() + " transaction(s)");
        System.out.println("  Total money in : " + moneyIn.toPlainString());
        System.out.println("  Total money out: " + moneyOut.toPlainString());

        Map<String, BigDecimal> byType = bank.summarizeByType(transactions);
        System.out.println("  Effect on balance by type:");
        byType.forEach((type, total) -> System.out.println("    " + type + ": " + total.toPlainString()));
    }
}