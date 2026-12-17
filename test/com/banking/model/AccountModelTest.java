package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountModelTest {

    @Test
    void depositAndWithdraw_shouldUpdateBalanceWithScaleTwo() throws Exception {
        CurrentAccount account = new CurrentAccount(101L, 1, new BigDecimal("10.00"), LocalDate.now());

        account.deposit(new BigDecimal("2.5"));
        account.withdraw(new BigDecimal("1.25"));

        assertEquals(new BigDecimal("11.25"), account.getBalance());
    }

    @Test
    void withdraw_whenAmountExceedsBalance_shouldThrowInsufficientBalance() {
        CurrentAccount account = new CurrentAccount(102L, 1, new BigDecimal("5.00"), LocalDate.now());

        assertThrows(InsufficientBalanceException.class,
                () -> account.withdraw(new BigDecimal("5.01")));
    }

    @Test
    void deposit_withInvalidAmounts_shouldThrowInvalidAmountException() {
        CurrentAccount account = new CurrentAccount(103L, 1, new BigDecimal("5.00"), LocalDate.now());

        assertThrows(InvalidAmountException.class, () -> account.deposit(null));
        assertThrows(InvalidAmountException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal("-1.00")));
        assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal("1.999")));
    }

    @Test
    void constructor_shouldNormalizeBalanceScale() {
        CurrentAccount account = new CurrentAccount(104L, 1, new BigDecimal("10"), LocalDate.now());

        assertEquals(new BigDecimal("10.00"), account.getBalance());
    }

    @Test
    void constructor_withInvalidBalance_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new CurrentAccount(105L, 1, null, LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> new CurrentAccount(106L, 1, new BigDecimal("-0.01"), LocalDate.now()));
        assertThrows(IllegalArgumentException.class,
                () -> new CurrentAccount(107L, 1, new BigDecimal("1.999"), LocalDate.now()));
    }
}