package com.banking.model;

public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER;

    public static TransactionType fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }

        try {
            return TransactionType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown transaction type: " + value, e);
        }
    }
}
