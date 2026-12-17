package com.banking.model;

public class Customer {

    private String name;
    private String email;
    private String phoneNumber;
    private final int customerId;

    public Customer(int customerId, String name, String email, String phoneNumber) {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Customer ID must be greater than zero.");
        }
        validateDetails(name, email, phoneNumber);
        this.customerId = customerId;
        this.name = name.trim();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public Customer(String name, String email, String phoneNumber) {
        validateDetails(name, email, phoneNumber);
        this.customerId = 0;
        this.name = name.trim();
        this.email = email.trim();
        this.phoneNumber = phoneNumber.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new IllegalArgumentException("Name is required and must be at most 100 characters.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email.trim();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        validatePhone(phoneNumber);
        this.phoneNumber = phoneNumber.trim();
    }

    public int getCustomerId() {
        return customerId;
    }

    private static void validateDetails(String name, String email, String phoneNumber) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new IllegalArgumentException("Name is required and must be at most 100 characters.");
        }
        validateEmail(email);
        validatePhone(phoneNumber);
    }

    private static void validateEmail(String email) {
        if (email == null || email.trim().length() > 100
                || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Please enter a valid email address (at most 100 characters).");
        }
    }

    private static void validatePhone(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.trim().matches("^\\+?[0-9]{7,14}$")) {
            throw new IllegalArgumentException("Phone must be 7-14 digits, optionally starting with a plus sign.");
        }
    }

    @Override
    public String toString() {
        return String.format("Customer ID: %d | Name: %s | Email: %s | Phone: %s",
                customerId, name, email, phoneNumber);
    }
}