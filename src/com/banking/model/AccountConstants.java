package com.banking.model;

import java.math.BigDecimal;

public final class AccountConstants {
    public static final String SAVINGS_TYPE = "Savings";
    public static final String CURRENT_TYPE = "Current";
    public static final BigDecimal SAVINGS_MINIMUM_BALANCE = new BigDecimal("100.00");
    public static final BigDecimal MAX_BALANCE = new BigDecimal("9999999999.99");

    private AccountConstants() {
    }
}
