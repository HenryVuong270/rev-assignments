# BankingProject Tests

This test suite covers key validation and behavior smells:

- deposit and withdrawal behavior
- savings minimum balance rules
- insufficient funds handling
- invalid amount and customer validation
- transfer same-account guard
- transaction filtering and summaries
- BigDecimal scale/precision normalization
- rollback behavior (DB-dependent)

## Run in Eclipse

- Right-click project -> **Run As** -> **Maven test** (if Maven is configured), or
- Right-click a test class under `test/` -> **Run As** -> **JUnit Test**.

## Run in terminal (if Maven is installed)

```powershell
cd C:\Users\Henry\Documents\workspace-spring-tools-for-eclipse-5.4.0.RELEASE\BankingProject
mvn test
```

## Note about rollback test

`BankingRollbackTest` uses `DBConnection.testConnection()` and skips automatically when a DB connection is unavailable.
