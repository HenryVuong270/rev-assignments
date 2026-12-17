package com.banking.exception;

public class DuplicateCustomerException extends IllegalArgumentException {
    public DuplicateCustomerException(String message) {
        super(message);
    }
}
