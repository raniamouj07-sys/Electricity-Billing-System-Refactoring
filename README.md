# Electricity Billing System — Setup and User Guide

This guide explains how to install, configure, run and use the **refactored JavaFX version** of the Electricity Billing System, from an empty local database to a completed billing and simulated payment workflow.

---
## Table of contents

1. [Prerequisites](#1-prerequisites)
2. [Set up the MySQL database](#2-set-up-the-mysql-database)
3. [Configure database credentials](#3-configure-database-credentials)
4. [Run the application](#4-run-the-application)
5. [Administrator workflow](#5-administrator-workflow)
6. [Customer registration and login](#6-customer-registration-and-login)
7. [Customer workflow](#7-customer-workflow)
8. [Complete demonstration](#8-complete-demonstration)
9. [Run the tests](#9-run-the-tests)

---

## 1. Prerequisites

Install the following software before starting:

| Software | Purpose |
|---|---|
| JDK 17 | Java development and execution (the Maven project targets Java 17) |
| Apache Maven | Dependency management, compilation, tests and JavaFX execution |
| MySQL Server 8.x | Stores users, customer records, meters, tariffs and bills |
| MySQL Workbench | Recommended graphical tool for setting up and inspecting the database; alternatively use any MySQL client |
| IntelliJ IDEA | Recommended IDE; optional if using the terminal |  

**All Maven commands in this guide must be executed from the project root.**


## 2. Set up the MySQL database

### 2.1 Create the database and tables

Open MySQL Workbench, connect to your local MySQL Server using a MySQL account with permission to create databases and tables, and open a new SQL tab.

For a **fresh installation**, run the SQL script below to create the database, tables and initial data. The script avoids recreating existing tables or inserting duplicate initial records.

If you already have a working `Bill_system` database, simply verify that the required tables and data exist without deleting or resetting anything.

```sql
CREATE DATABASE IF NOT EXISTS Bill_system;
USE Bill_system;

CREATE TABLE IF NOT EXISTS new_customer (
    name       VARCHAR(100),
    meter_no   VARCHAR(100) PRIMARY KEY,
    address    VARCHAR(200),
    city       VARCHAR(100),
    state      VARCHAR(100),
    email      VARCHAR(100),
    phone_no   VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Signup (
    meter_no   VARCHAR(100),
    username   VARCHAR(100),
    name       VARCHAR(100),
    password   VARCHAR(100),
    usertype   VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS meter_info (
    meter_number   VARCHAR(100),
    meter_location VARCHAR(50),
    meter_type     VARCHAR(50),
    phase_code     VARCHAR(10),
    bill_type      VARCHAR(50),
    Days           INT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bill (
    meter_no   VARCHAR(100),
    month      VARCHAR(20),
    unit       INT,
    total_bill INT,
    status     VARCHAR(20)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tax (
    cost_per_unit  INT,
    meter_rent     INT,
    service_charge INT,
    service_tax    INT,
    swacch_bharat  INT,
    fixed_tax      INT
) ENGINE=InnoDB;

-- Insert the default tariff only if the tax table is empty.
INSERT INTO tax (cost_per_unit, meter_rent, service_charge,
                 service_tax, swacch_bharat, fixed_tax)
SELECT 5, 100, 50, 20, 10, 30
WHERE NOT EXISTS (SELECT 1 FROM tax);

-- Bootstrap a local demonstration administrator account.
INSERT INTO Signup (meter_no, username, name, password, usertype)
SELECT 'ADMIN001', 'admin', 'Administrator', 'admin123', 'Admin'
WHERE NOT EXISTS (
    SELECT 1 FROM Signup
    WHERE meter_no = 'ADMIN001'
       OR (username = 'admin' AND usertype = 'Admin')
);
```

**Important:** `tax` must contain exactly one row.If you are using an existing database, make sure there are no duplicate records.

### 2.2 Verify the database

Run:

```sql
USE Bill_system;
SHOW TABLES;
SELECT * FROM tax;
SELECT meter_no, username, name, usertype FROM Signup;
```

You should see the five tables (`new_customer`, `Signup`, `meter_info`, `bill`, `tax`), one tariff row and, on a fresh installation, the administrator account.

**Use the exact database and table capitalization shown above.**

## 3. Configure database credentials

The refactored connection class is located at:

```text
src/main/java/electricity/billing/system/Database/DatabaseConnection.java
```

It reads operating-system environment variables via `System.getenv()`:

| Variable | Value |
|---|---|
| `DB_URL` | JDBC URL; defaults to `jdbc:mysql://localhost:3306/Bill_system` |
| `DB_USER` | Your MySQL username (required) |
| `DB_PASSWORD` | Your MySQL password (required) |

These are **MySQL server credentials**, not the credentials entered on the application's login screen.


### 3.1 Windows PowerShell — temporary configuration

From the project root, run:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/Bill_system"
$env:DB_USER = "billing_app"
$env:DB_PASSWORD = Read-Host "MySQL password"
```

On macOS or Linux, the equivalent Bash commands are:

```bash
export DB_URL='jdbc:mysql://localhost:3306/Bill_system'
export DB_USER='billing_app'
read -rs -p 'MySQL password: ' DB_PASSWORD; echo
export DB_PASSWORD
```

### 3.2 Optional: local `.env` file (PowerShell)

Create `.env` in the project root using the following format (plain values, no quotes):

```dotenv
DB_URL=jdbc:mysql://localhost:3306/Bill_system
DB_USER=billing_app
DB_PASSWORD=REPLACE_WITH_YOUR_PASSWORD
```
The `.env` file allows you to store database credentials without entering them manually each time. It is excluded from Git through `.gitignore`, but must be loaded manually since the application does not read it automatically

Replace the example values. In PowerShell, from the project root, load the file before running the app:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^(DB_URL|DB_USER|DB_PASSWORD)=(.*)$') {
        Set-Item -Path "Env:$($Matches[1])" -Value $Matches[2]
    }
}
mvn javafx:run
```
Repeat these commands whenever you open a new terminal session.

**Important:** Never commit or share your `.env` file, as it contains your database credentials


## 4. Run the application

From the project root and a terminal with the database variables configured, execute:

```powershell
mvn javafx:run
```

Alternatively, use the IntelliJ Maven configuration described in section 3.2.

The JavaFX Maven plugin in `pom.xml` launches:

```text
electricity.billing.system.Main
```


The application displays a splash screen and then the login screen. The login screen includes **Username**, **Password**, **Login as**, **Login**, **Clear** and **Sign up**. The role defaults to Customer; select Admin for an administrator login.

For a freshly seeded local database, use:

| Field | Demo value |
|---|---|
| Username | `admin` |
| Password | `admin123` |
| Login as | `ADMIN` |

Click **Login** to open the administrator dashboard. These are publicly known demonstration credentials: use them only with a local test installation and change them for any shared environment. The project stores application passwords in plain text, so do not reuse real passwords.

To stop the application, close its window. If the Maven process remains active, press `Ctrl+C` in the terminal.

## 5. Administrator workflow

The Admin dashboard provides **New Customer**, **Customer Details**, **Calculate Bill**, **Deposit Details**, **Notepad**, **Calculator** and **Logout**.

### 5.1 Create a customer

1. Select **New Customer**. An available six-digit meter number should be generated automatically. **Generate** can request another number before saving.
2. Enter the customer's full name, address, city, state/region, email and phone number.
3. Click **Create Customer**. The application saves the customer and creates a corresponding, initially unregistered `Signup` record in one database transaction.
4. Continue to meter registration when prompted. If the page remains on the customer form, click **Continue to meter registration**.
5. Record the generated meter number and give it to the customer for account activation.

### 5.2 Register the meter

The **Meter Information** screen uses the meter number of the customer just created.

| Field | Available choices / example |
|---|---|
| Meter number | Automatically filled; not editable |
| Meter location | Inside or Outside |
| Meter type | Electric Meter, Solar Meter, Smart Meter |
| Phase code | `011`, `022`, `033`, `044`, `055`, `066`, `077`, `088`, `099` |
| Bill type | Normal or Industrial |
| Billing days | Positive integer; default `30` |

Select the appropriate options and click **Register Meter**. A successful operation returns to the dashboard.

**Important :** Complete meter registration before calculating bills or logging out. If you go back, reopen **New Customer** to resume registration.
Logging out clears the pending registration, and meters cannot be registered separately afterward.

### 5.3 View or search customers

1. Select **Customer Details** from the dashboard.
2. Inspect the table of registered customers.
3. Optionally select a meter number and/or customer name, then click **Search**.
4. Click **Reset** to clear filters or **Refresh** to reload the records from MySQL.
5. Click **Back** to return to the dashboard.

### 5.4 Calculate and save a bill

1. Select **Calculate Bill**.
2. Choose the customer's meter number. The screen displays the associated customer name and address.
3. Select the billing month (January through December).
4. Enter the units consumed as a nonnegative whole number.
5. Click **Calculate and save**.

The application retrieves the customer's meter configuration, chooses the billing strategy, reads the tariff from the `tax` table and saves a bill with status `Not Paid`.

With the supplied tariff, the total for 100 units is:

```text
Total = units × cost_per_unit + meter_rent + service_charge
        + swacch_bharat + fixed_tax
      = 100 × 5 + 100 + 50 + 10 + 30
      = 690
```

**Important :**
- The legacy formula deliberately excludes `service_tax`.
- Both Normal and Industrial strategies currently use this same formula.
- The application will reject a second bill for the same meter and month.
- To maintain compatibility with the legacy database schema, **no billing-year field was added**. As a result, the same meter cannot be billed for the same month again, even in a later year.

### 5.5 View deposit and payment records

1. Select **Deposit Details**.
2. The screen initially displays bills across all customers, including paid and unpaid records.
3. Optionally enter a meter number, select a month and/or choose `Paid` or `Not Paid`.
4. Click **Search** to apply filters. Choose **All months** and **All statuses** and clear the meter field to see all records again.
5. Use **Print** to open the system's printing workflow, or **Back** to return.

Deposit Details reflects bill status, not a separate financial transaction ledger.

## 6. Customer registration and login

A customer must first be created by an administrator. The customer cannot register an entirely new meter or customer profile independently from the login screen.

1. Log out of the administrator dashboard using **Logout**.
2. On the login screen, click **Sign up**.
3. Select the Customer role under **Register as**.
4. Enter the meter number provided by the administrator.
5. Click **Find**. The associated name is retrieved automatically.
6. Choose a username and password.
7. Click **Sign up**. Wait for `Account registered successfully.`
8. Click **Back** to return to login.
9. Enter the new username and password, select `CUSTOMER` and click **Login**.

**Important :** `Signup`activates an existing customer account. It does not create a new customer or meter. Each account can only be activated once.

Only customers can register through the signup screen.

## 7. Customer workflow

The Customer dashboard provides **Generate Bill**, **Pay Bill**, **Bill Details**, **View Information**, **Update Information**, **Notepad**, **Calculator** and **Logout**. Billing operations are restricted to the authenticated customer's own meter.

### 7.1 View personal information

1. Select **View Information**.
2. Review the meter number, full name, address, city, state/region, email and phone number.
3. Use **Refresh** to reload the data, or **Update Information** to edit the contact information.

### 7.2 Update personal information

1. Select **Update Information** from the dashboard or the personal information screen.
2. Edit the address, city, state/region, email and phone number. The meter number and full name are not editable on this screen.
3. Click **Save Changes**. Use **Refresh** or reopen View Information to verify the stored values.
4. Click **Reset** to restore the loaded values instead of saving your edits.

### 7.3 Generate a detailed bill

1. Select **Generate Bill**.
2. Choose a month for which the administrator has already saved a bill.
3. Click **Generate**.
4. Review the customer and meter details, current tariff, units consumed, stored total, status and amount due.
5. Click **Print** to print the statement using the system print dialog (PDF output depends on the installed printers).

Generating a statement does not create a new bill. The displayed tariff is the current tariff, not necessarily the tariff that was used when an older bill was calculated. The stored bill total is retained.

### 7.4 Pay an outstanding bill

1. Select **Pay Bill**.
2. Select an outstanding month from the list of unpaid bills.
3. Review the meter number, units and total amount.
4. Click **Review simulated payment**.
5. Verify the meter, month and amount in the confirmation screen.
6. Click **Confirm simulated payment**.
7. Verify the success message: `Simulated payment successful. Status: Paid`.
8. Click **Back** to return to the payment screen. The paid bill should no longer be available in the unpaid bill list.

**This is a simulation only.** No bank account, card information, external payment gateway or real transfer is involved. The database bill status changes from `Not Paid` to `Paid`. Repeated payment of the same bill is prevented by the service/repository checks.

### 7.5 Review billing history

1. Select **Bill Details**.
2. View all bills for your meter, including month, units, amount and payment status.
3. Click **Refresh** to reload the latest statuses.
4. Use **Print** if needed, or **Back** to return.

After paying a bill, generating its detailed statement again should show `Paid` and an amount due of `0`.

### 7.6 Utilities and logout

Both roles can open **Notepad** and **Calculator**. These commands launch `notepad.exe` and `calc.exe`, so they are intended for Windows and may be unavailable on other platforms. Use **Logout** to clear the session and return to the login page.

## 8. Complete demonstration

Use the following sample workflow to verify the main features end to end. All records and credentials below are fictional demonstration data.

### Step A — Administrator creates the customer and bill

Log in as the seeded administrator (`admin` / `admin123`, Admin role). Open **New Customer** and enter:

| Field | Sample value |
|---|---|
| Full name | Demo Customer |
| Address | 10 Example Street |
| City | Marrakech |
| State / Region | Marrakech-Safi |
| Email | demo@example.com |
| Phone | 0600000000 |
| Meter number | Use the actual automatically generated number |

Save the customer and register their meter with the default configuration: Inside, Electric Meter, `011`, Normal, 30 days.

Then use **Calculate Bill** to save a January bill for 100 units. With the default tariff, the expected amount is **690**, with status **Not Paid**. Open **Deposit Details** to check it. Log out.

### Step B — Customer activates their account and pays

Sign up using the recorded meter number, click Find and choose a demo username (e.g. `demo_customer`) and a unique local test password. Return to Login and sign in as Customer.

Generate the January statement, then open **Pay Bill**, select January, review and confirm the simulated payment. Use **Bill Details** to verify that the status is now **Paid**. Reopen **Generate Bill** and check that the amount due is 0. Log out.

### Step C — Administrator verifies the result

Log in as administrator again. Open **Deposit Details**, enter the recorded meter number, select January and `Paid`, then click Search. The same bill should appear as paid.

You can also verify the workflow using MySQL Workbench. Replace `YOUR_METER_NUMBER` with the actual generated meter number:

```sql
USE Bill_system;

SELECT meter_no, name, email FROM new_customer
WHERE meter_no = 'YOUR_METER_NUMBER';

SELECT meter_no, username, name, usertype FROM Signup
WHERE meter_no = 'YOUR_METER_NUMBER';

SELECT * FROM meter_info
WHERE meter_number = 'YOUR_METER_NUMBER';

SELECT meter_no, month, unit, total_bill, status FROM bill
WHERE meter_no = 'YOUR_METER_NUMBER';
```

Expected bill row: the generated meter number, `January`, `100`, `690`, `Paid` (assuming the default tariff was used). Use a newly created customer or an unused month for repeated demonstrations; do not delete existing bills just to rerun the example.

## 9. Run the tests

### Default unit tests

Run from the project root:

```powershell
mvn clean test
```

Run selected tests using the class name:

```powershell
mvn "-Dtest=NormalBillingStrategyTest" test
mvn "-Dtest=BillingServicesTest" test
mvn "-Dtest=DashboardActionsTest" test
```

Surefire test reports are written to `target/surefire-reports/`. Integration tests are excluded by default through `test.excludedGroups` in `pom.xml`.

### Optional integration tests

Integration tests require additional setup. Use a dedicated **`Bill_system_test`** schema, never the application's working database. Some repository/service tests insert and delete test records, and JavaFX controller tests need a graphical display.

1. Create `Bill_system_test` in MySQL Workbench. Execute the schema and tariff setup in section 3 against `Bill_system_test` instead of `Bill_system` (the demo admin seed is not required for the schema itself).
2. Ensure the test tariff row contains exactly `(5, 100, 50, 20, 10, 30)`; the JDBC billing integration test checks these values.
3. Give your test database account `SELECT`, `INSERT`, `UPDATE` and `DELETE` privileges on the test schema. The customer/authentication integration provider uses `DB_USER` and `DB_PASSWORD` and a hard-coded `jdbc:mysql://localhost:3306/Bill_system_test` URL.
4. Configure the billing integration test variables as well, in the same PowerShell session (assuming the existing credentials also have test-schema permissions):

```powershell
$env:TEST_DB_URL = "jdbc:mysql://localhost:3306/Bill_system_test"
$env:TEST_DB_USER = $env:DB_USER
$env:TEST_DB_PASSWORD = $env:DB_PASSWORD
```

5. To run integration tests rather than excluding them, override the excluded tag with an unused tag name:

```powershell
mvn clean test "-Dtest.excludedGroups=none"
```

To run just the billing JDBC integration class:

```powershell
mvn "-Dtest=JdbcBillingRepositoryTest" "-Dtest.excludedGroups=none" test
```

Without `TEST_DB_URL`, `TEST_DB_USER` and `TEST_DB_PASSWORD`, the latter test class skips its database tests. Check the reports for skips as well as failures. Do not point integration tests at a real or production database.



