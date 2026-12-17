package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private int transactionId;
    private long accountNumber;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String transactionReference;
    private LocalDateTime transactionDate;

    public Transaction() {
    }

    public Transaction(long accountNumber, TransactionType transactionType, BigDecimal amount,
                       String transactionReference) {
        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = requireValidAmount(amount);
        this.transactionReference = transactionReference;
        this.transactionDate = LocalDateTime.now();
    }

    public Transaction(long accountNumber, String transactionType, BigDecimal amount,
                       String transactionReference) {
        this(accountNumber, TransactionType.fromString(transactionType), amount, transactionReference);
    }

    public Transaction(int transactionId, long accountNumber, TransactionType transactionType,
                       BigDecimal amount, String transactionReference, LocalDateTime transactionDate) {
        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = requireValidAmount(amount);
        this.transactionReference = transactionReference;
        this.transactionDate = requireValidDate(transactionDate);
    }

    public Transaction(int transactionId, long accountNumber, String transactionType,
                       BigDecimal amount, String transactionReference, LocalDateTime transactionDate) {
        this(transactionId, accountNumber, TransactionType.fromString(transactionType), amount,
                transactionReference, transactionDate);
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public long getAccountNumber() { return accountNumber; }
    public void setAccountNumber(long accountNumber) { this.accountNumber = accountNumber; }

    public String getTransactionType() {
        return transactionType == null ? null : transactionType.name();
    }

    public TransactionType getTransactionTypeEnum() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = TransactionType.fromString(transactionType);
    }

    public void setTransactionType(TransactionType transactionType) {
        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = requireValidAmount(amount); }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = requireValidDate(transactionDate);
    }

    /** True only for a deposit or a positive transfer (money received). */
    public boolean isCredit() {
        if (transactionType == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }

        switch (transactionType) {
            case DEPOSIT:
                return true;
            case TRANSFER:
                if (amount == null) {
                    throw new IllegalArgumentException("Transaction amount cannot be null.");
                }
                return amount.signum() > 0;
            case WITHDRAWAL:
                return false;
            default:
                throw new IllegalArgumentException("Unknown transaction type: " + transactionType);
        }
    }

    private static BigDecimal requireValidAmount(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("Transaction amount cannot be null.");
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Transaction amount can have at most two decimal places.");
        }
        return value.setScale(2);
    }

    private static LocalDateTime requireValidDate(LocalDateTime value) {
        if (value == null) {
            throw new IllegalArgumentException("Transaction date cannot be null.");
        }
        return value;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Ref: %s",
                transactionDate, transactionType, amount.toPlainString(),
                transactionReference == null ? "-" : transactionReference);
    }
}