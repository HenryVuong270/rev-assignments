package com.banking;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.operations.BankingOperations;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankingRollbackTest {

    @Test
    void withdraw_failureShouldRollbackBalanceUpdate() throws Exception {
        Assumptions.assumeTrue(DBConnection.testConnection(),
                "Skipping rollback test because database is not available.");

        BankingOperations operations = new BankingOperations();
        Customer customer = createUniqueCustomer(operations);
        Account account = operations.createAccount(customer.getCustomerId(), CurrentAccount.TYPE);

        BigDecimal before = operations.getBalance(account.getAccountNumber());

        assertThrows(InsufficientBalanceException.class,
                () -> operations.withdraw(account.getAccountNumber(), new BigDecimal("1.00")));

        BigDecimal after = operations.getBalance(account.getAccountNumber());
        assertEquals(before, after);
    }

    private Customer createUniqueCustomer(BankingOperations operations) throws SQLException {
        String token = UUID.randomUUID().toString().substring(0, 8);
        String email = "test-" + token + "@mail.com";
        String phone = "+1" + String.format("%09d", Math.abs(token.hashCode()) % 1_000_000_000);
        return operations.createCustomer("Test User " + token, email, phone);
    }
}
