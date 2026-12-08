
# ATM Banking Simulator - Campus Bank

## 1. Project Overview

This project is a desktop ATM Banking Simulator developed
using JavaFX, JDBC, MySQL, and Multithreading.

The application allows users to log in, check their balance,
deposit money, withdraw money, and view transaction history.
It also prevents overdrafts during concurrent withdrawals.

## 2. Technologies Used

- Java 25
- JavaFX SDK 25.0.5
- MySQL Server 8.0
- MySQL Workbench
- MySQL Connector/J 9.7.0
- Eclipse IDE
- JDBC
- Java Multithreading

## 3. Application Features

- Account number and PIN verification
- Balance inquiry
- Deposit and withdrawal
- Transaction history
- Refresh balance
- Logout
- Input validation
- Background database operations
- Database transaction management
- Concurrent withdrawal protection

## 4. Project Structure

- application: Main application
- application.controller: Login and dashboard interfaces
- application.model: Account and transaction models
- application.dao: Database connection and SQL operations
- application.service: Business logic and concurrency testing

## 5. Database Setup

1. Open MySQL Workbench.
2. Connect to the local MySQL Server.
3. Open the campus_atm_db.sql file.
4. Execute the script on a fresh database setup.
5. The script creates the campus_atm_db database,
   accounts table, transactions table, and sample accounts.

## 6. Eclipse Project Setup

1. Import the Java project into Eclipse.
2. Configure JDK 25.
3. Add the JavaFX SDK JAR files to the Modulepath.
4. Add MySQL Connector/J to the Classpath.
5. Make sure module-info.java includes requires java.sql.
6. Open DBConnection.java in the application.dao package.
7. Configure the database connection using:

   URL: jdbc:mysql://localhost:3306/campus_atm_db
   Username: root
   Password: Your local MySQL password

8. Make sure the MySQL Server is running.
9. Update external library paths if necessary.

## 7. How to Run the Application

1. Open Main.java in the application package.
2. Right-click and select Run As > Java Application.
3. Enter a valid sample account number and PIN.
4. Click Login to open the ATM dashboard.
5. Select the required ATM operation.

## 8. Sample Login Credentials

| Account Number | Customer Name | PIN |
|----------------|---------------|-----|
| 100001 | John Smith | 1234 |
| 100002 | Sarah Lee | 5678 |

These accounts are fictional and used for testing only.

## 9. Database Connection Test

Run TestConnection.java in the application.dao package.

Expected output:

Database connected successfully!

## 10. Concurrent Withdrawal Test

Run ConcurrencyTest.java in the application.service package.

Before running, make sure account ID 1 has a balance
of at least $1000 but less than $2000.

The test creates two threads that each attempt to
withdraw $1000 from the same account.

Actual test result:

- Starting Balance: $1350.25
- ATM-1 Withdrawal Request: $1000.00
- ATM-2 Withdrawal Request: $1000.00
- ATM-1: Successful
- ATM-2: Rejected due to insufficient funds
- Final Balance: $350.25
- Result: TEST PASSED - Overdraft prevented

Either ATM thread may succeed first.

The test changes the database balance. Restore a suitable
test balance before running the test again.

## 11. Educational Purpose

This application was developed for a Java Programming
course assignment. It is an educational simulation and
does not connect to any real banking system.
