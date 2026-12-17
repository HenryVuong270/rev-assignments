package com.banking;

import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BankingOperationsTest {

    private final BankingOperations operations = new BankingOperations();

    @Test
    void transfer_sameAccount_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> operations.transfer(12345L, 12345L, new BigDecimal("1.00")));
    }

    @Test
    void filterByType_shouldReturnOnlyRequestedType() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction(1L, "DEPOSIT", new BigDecimal("100.00"), "REF1"),
                new Transaction(1L, "WITHDRAWAL", new BigDecimal("40.00"), "REF2"),
                new Transaction(1L, "TRANSFER", new BigDecimal("10.00"), "REF3"));

        List<Transaction> filtered = operations.filterByType(transactions, "deposit");

        assertEquals(1, filtered.size());
        assertEquals("DEPOSIT", filtered.get(0).getTransactionType());
    }

    @Test
    void summarizeByType_shouldAggregateSignedTotals() {
        List<Transaction> transactions = Arrays.asList(
                new Transaction(1L, "DEPOSIT", new BigDecimal("100.00"), "D1"),
                new Transaction(1L, "WITHDRAWAL", new BigDecimal("30.00"), "W1"),
                new Transaction(1L, "TRANSFER", new BigDecimal("20.00"), "T-IN"),
                new Transaction(1L, "TRANSFER", new BigDecimal("-5.00"), "T-OUT"));

        Map<String, BigDecimal> summary = operations.summarizeByType(transactions);

        assertEquals(new BigDecimal("100.00"), summary.get("DEPOSIT"));
        assertEquals(new BigDecimal("-30.00"), summary.get("WITHDRAWAL"));
        assertEquals(new BigDecimal("15.00"), summary.get("TRANSFER"));
    }
}