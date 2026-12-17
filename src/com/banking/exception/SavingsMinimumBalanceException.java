package com.banking.exception;

public class SavingsMinimumBalanceException extends IllegalArgumentException {
    public SavingsMinimumBalanceException(String message) {
        super(message);
    }
}