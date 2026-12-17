package com.banking.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @Test
    void constructor_withInvalidValues_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(0, "Henry", "henry@demo.com", "+1234567890"));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(1, "", "henry@demo.com", "+1234567890"));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(1, "Henry", "bad-email", "+1234567890"));
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(1, "Henry", "henry@demo.com", "12"));
    }

    @Test
    void toString_shouldRenderExpectedFields() {
        Customer customer = new Customer(99, "Henry", "henry@demo.com", "+1234567890");

        assertEquals("Customer ID: 99 | Name: Henry | Email: henry@demo.com | Phone: +1234567890",
                customer.toString());
    }
}
