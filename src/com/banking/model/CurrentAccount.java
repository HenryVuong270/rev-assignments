package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CurrentAccount extends Account { //inherits from account, balance can be 0
	public static final String TYPE = AccountConstants.CURRENT_TYPE;
	public static final String Type = TYPE;
	
	public CurrentAccount(long accountNumber, int customerId) {
		super(accountNumber, customerId, BigDecimal.ZERO, LocalDate.now());
	}
	
	public CurrentAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate currentDate) {
		super(accountNumber, customerId, balance, currentDate);
	}
	
	@Override
	public String getAccountType() {
		return Type;
	}
	
}