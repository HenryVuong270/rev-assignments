package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;


public abstract class Account { //account parent class

	private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
	
	private final long accountNumber;
	private final int customerID;
	private BigDecimal accountBalance;
	private LocalDate createdDate;
	
	public Account(long accountNumber, int customerID, BigDecimal accountBalance, LocalDate createdDate) {
		this.accountNumber = accountNumber;
		this.customerID = customerID;
		this.accountBalance = validateBalance(accountBalance);
		this.createdDate = createdDate;
	}

	public abstract String getAccountType();


	public long getAccountNumber() {
		return accountNumber;
	}


	public int getCustomerID() {
		return customerID;
	}

	public BigDecimal getAccountBalance() {
		return accountBalance;
	}


	public void setAccountBalance(BigDecimal accountBalance) {
		this.accountBalance = validateBalance(accountBalance);
	}

	public LocalDate getCreatedDate() {
		return createdDate;
	}


	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}

	public int getCustomerId() {
		return customerID;
	}

	public BigDecimal getBalance() {
		return accountBalance;
	}

	public void deposit(BigDecimal amount) {
		BigDecimal value = validateAmount(amount);
		accountBalance = accountBalance.add(value).setScale(2);
	}

	public void withdraw(BigDecimal amount) throws InsufficientBalanceException {
		BigDecimal value = validateAmount(amount);
		BigDecimal newBalance = accountBalance.subtract(value);
		if (newBalance.compareTo(ZERO) < 0) {
			throw new InsufficientBalanceException("Insufficient balance.");
		}
		accountBalance = newBalance.setScale(2);
	}

	private static BigDecimal validateBalance(BigDecimal balance) {
		if (balance == null) {
			throw new IllegalArgumentException("Account balance cannot be null.");
		}
		if (balance.stripTrailingZeros().scale() > 2) {
			throw new IllegalArgumentException("Account balance can have at most two decimal places.");
		}
		if (balance.signum() < 0) {
			throw new IllegalArgumentException("Account balance cannot be negative.");
		}
		return balance.setScale(2);
	}

	private static BigDecimal validateAmount(BigDecimal amount) {
		if (amount == null) {
			throw new InvalidAmountException("Amount cannot be null.");
		}
		if (amount.signum() <= 0) {
			throw new InvalidAmountException("Amount must be greater than zero.");
		}
		if (amount.stripTrailingZeros().scale() > 2) {
			throw new InvalidAmountException("Amount can have at most two decimal places.");
		}
		return amount.setScale(2);
	}

	@Override
	public String toString() {
		return String.format("Account No: %d | Customer ID : %d | Type: %s | Balance: %s | Created: %s", 
				accountNumber, customerID, getAccountType(), accountBalance, createdDate);
	}	
	

}