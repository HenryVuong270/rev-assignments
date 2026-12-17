package com.banking.model;

import com.banking.exception.SavingsMinimumBalanceException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SavingsAccountTest {

    @Test
    void withdraw_belowMinimum_shouldThrowSavingsMinimumBalanceException() {
        SavingsAccount account = new SavingsAccount(201L, 2, new BigDecimal("150.00"), LocalDate.now());

        assertThrows(SavingsMinimumBalanceException.class,
                () -> account.withdraw(new BigDecimal("60.01")));
    }

    @Test
    void setBalance_belowMinimum_shouldThrowSavingsMinimumBalanceException() {
        SavingsAccount account = new SavingsAccount(202L, 2, new BigDecimal("150.00"), LocalDate.now());

        assertThrows(SavingsMinimumBalanceException.class,
                () -> account.setAccountBalance(new BigDecimal("99.99")));
    }

    @Test
    void constructor_default_shouldStartAtMinimumBalance() {
        SavingsAccount account = new SavingsAccount(203L, 2);

        assertEquals(AccountConstants.SAVINGS_MINIMUM_BALANCE, account.getBalance());
    }
}
