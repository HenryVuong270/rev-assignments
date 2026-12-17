# Banking Management System

Console application built with Core Java 8, JDBC and MySQL.

## Setup
1. In MySQL (Workbench), run `resources/schema.sql` to create `banking_db` and its tables.
2. Copy `resources/db.properties.example` to `resources/db.properties` and enter your MySQL username and password.
   (`db.properties` is git-ignored so your password is never committed.)
3. Run `com.banking.Main` from your IDE (working directory = project folder), or `mvn compile exec:java`.

## Tests and coverage
- Put JUnit 5 tests in `test/` (mirroring the `com.banking` packages).
- `mvn clean test` runs them; open `target/site/jacoco/index.html` for the JaCoCo coverage report.
