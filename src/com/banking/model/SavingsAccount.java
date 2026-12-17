package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.SavingsMinimumBalanceException;

public class SavingsAccount extends Account{ //inherits from account, needs to maintain min balance ($100)

	public static final String TYPE = AccountConstants.SAVINGS_TYPE;
	public static final String Type = TYPE;
	
	public SavingsAccount(long accountNumber, int customerID) {
		super(accountNumber, customerID, AccountConstants.SAVINGS_MINIMUM_BALANCE, LocalDate.now());
	}
	
	public SavingsAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate createdDate) {
		super(accountNumber, customerId, balance, createdDate);
		validateInitialBalance(balance);
	}

	private static void validateInitialBalance(BigDecimal balance) {
		if (balance == null || balance.compareTo(AccountConstants.SAVINGS_MINIMUM_BALANCE) < 0) {
			throw new SavingsMinimumBalanceException("Savings accounts must maintain a minimum balance of "
					+ AccountConstants.SAVINGS_MINIMUM_BALANCE.toPlainString() + ".");
		}
	}
	
	@Override
	public String getAccountType() {
		return Type;
	}
	
	@Override
	public void setAccountBalance(BigDecimal balance) {
		validateMinimumBalance(balance);
		super.setAccountBalance(balance);
	}

	@Override
	public void withdraw(BigDecimal amount) throws InsufficientBalanceException {
		if (amount == null) {
			throw new IllegalArgumentException("Withdrawal amount cannot be null.");
		}
		BigDecimal newBalance = getBalance().subtract(amount);
		if (newBalance.compareTo(AccountConstants.SAVINGS_MINIMUM_BALANCE) < 0) {
			throw new SavingsMinimumBalanceException("Savings accounts must maintain a minimum balance of "
					+ AccountConstants.SAVINGS_MINIMUM_BALANCE.toPlainString() + ".");
		}
		super.withdraw(amount);
	}

	private void validateMinimumBalance(BigDecimal balance) {
		if (balance != null && balance.compareTo(AccountConstants.SAVINGS_MINIMUM_BALANCE) < 0) {
			throw new SavingsMinimumBalanceException("Savings accounts must maintain a minimum balance of "
					+ AccountConstants.SAVINGS_MINIMUM_BALANCE.toPlainString() + ".");
		}
	}
}