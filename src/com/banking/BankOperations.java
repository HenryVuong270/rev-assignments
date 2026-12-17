package com.banking;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;


public interface BankOperations {


    Customer createCustomer(String name, String email, String phone) throws SQLException;

    Account createAccount(int customerId, String accountType) throws InvalidAccountException, SQLException;

    Customer getCustomer(int customerId) throws InvalidAccountException, SQLException;

    List<Account> getAccountsByCustomer(int customerId) throws SQLException;

    Account getAccount(long accountNumber) throws InvalidAccountException, SQLException;

    Account getAccount(int customerId, String accountType) throws InvalidAccountException, SQLException;


    void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException;

    String depositWithReference(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException;

    void withdraw(long accountNumber, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    BigDecimal getBalance(long accountNumber) throws InvalidAccountException, SQLException;

    String transfer(long fromAccount, long toAccount, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException, SQLException;

    
    // Transaction history 
    List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException;

    // Lambda-based filter over transactions already loaded into a collection.
    List<Transaction> filterByType(List<Transaction> transactions, String type);

    // Stream-based summary: total amount per transaction type.
    Map<String, BigDecimal> summarizeByType(List<Transaction> transactions);
}