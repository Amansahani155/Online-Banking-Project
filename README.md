# Online Banking System (Jakarta EE / Tomcat 10)

## 1. Project Description

The **Online Banking System** is a full-stack, MVC web application built with **Jakarta Servlets, JSP, JSTL, JDBC, BCrypt, and an embedded H2 database**. It replaces an insecure legacy prototype with a production-structured Maven web project compatible with **Apache Tomcat 10 (10.0 and 10.1)** and **Java 17–25**.

Every database query uses parameterized `PreparedStatement` calls, all passwords are salted and hashed with **BCrypt**, all financial updates use **`BigDecimal`** arithmetic inside atomic JDBC transactions (`commit` / `rollback`) with deterministic row locking (`FOR UPDATE`), and all state-changing forms are protected by **per-session CSRF tokens** and **role-based access control filters**.

---

## 2. Features

### Customer Portal (`/customer/*`)
- **Self-Registration & Authentication:** Register with strong password rules; automatically opens a starter Checking account; secure login/logout with session fixation protection.
- **Dashboard & Account Overview:** View total portfolio balance, Checking and Savings account cards, interest rates, account statuses, and open additional Checking or Savings accounts.
- **Deposits & Withdrawals:** Server-validated positive `BigDecimal` amounts, configurable min/max transaction limits, and overdraft protection preventing withdrawals beyond available balance.
- **Money Transfers:** Transfer between own Checking/Savings accounts or to another customer's account number with ownership verification, same-account prevention, atomic debit/credit, dual-entry (`TRANSFER_OUT` / `TRANSFER_IN`) transaction logging, and deadlock-free row locking.
- **Transaction History:** Search and filter by account, transaction type, date range, and keyword/reference number.
- **Profile & Security:** Update personal contact information and change password (requiring current password verification).

### Administrator Console (`/admin/*`)
- **Operational Dashboard:** Live metrics for total/active customers, total deposits held, Checking vs. Savings totals, and transaction volumes.
- **User Management:** Search/filter users, create new customers or admins, edit roles/statuses (`ACTIVE`, `LOCKED`, `INACTIVE`), and delete users (with protection against deleting self or the last active admin).
- **Account Oversight:** View all customer accounts, open new accounts for customers, freeze/close/reactivate accounts, and configure savings interest rates.
- **Transaction Monitoring:** Global audit ledger with multi-criteria filters (type, username, account number, date range, min/max amount, keyword).
- **Reports & Statistics:** Breakdown of transaction counts and dollar volumes by transaction type.
- **System Settings:** Configure bank display name, transaction limits, default savings interest rate, and public registration toggle.

---

## 3. Technology Stack

| Component | Technology |
|---|---|
| Language / Runtime | Java (compiled with `--release 17`, verified on JDK 25) |
| Build Tool | Apache Maven 3.10.2 |
| Application Server | Apache Tomcat 10.0 / 10.1 (Jakarta EE 9/10 compatible) |
| Web Layer | Jakarta Servlet API 5.0, JSP 3.0, JSTL 2.0 |
| Database | Embedded H2 Database (`com.h2database:h2:2.2.224`) via JDBC |
| Security | BCrypt (`org.mindrot:jbcrypt:0.4`), CSRF Filter, Auth/Role Filters, HTTP Security Headers |
| Frontend | Responsive HTML5, CSS3, Vanilla JavaScript (zero inline scripts) |
| Testing | JUnit 5 (`junit-jupiter`), Mockito |

---

## 4. Project Folder Structure

```text
OnlineBankingProject-main/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
└── src/
    ├── main/
    │   ├── java/com/onlinebanking/
    │   │   ├── config/
    │   │   │   ├── AppContextListener.java
    │   │   │   ├── DBConnection.java
    │   │   │   └── DatabaseInitializer.java
    │   │   ├── dao/
    │   │   │   ├── AccountDAO.java
    │   │   │   ├── SystemSettingDAO.java
    │   │   │   ├── TransactionDAO.java
    │   │   │   └── UserDAO.java
    │   │   ├── filter/
    │   │   │   ├── AdminFilter.java
    │   │   │   ├── AuthFilter.java
    │   │   │   ├── CsrfFilter.java
    │   │   │   ├── CustomerFilter.java
    │   │   │   └── SecurityHeadersFilter.java
    │   │   ├── model/
    │   │   │   ├── BankAccount.java
    │   │   │   ├── DashboardStats.java
    │   │   │   ├── ServiceResult.java
    │   │   │   ├── SystemSetting.java
    │   │   │   ├── Transaction.java
    │   │   │   └── User.java
    │   │   ├── service/
    │   │   │   ├── AdminService.java
    │   │   │   ├── AuthService.java
    │   │   │   └── BankingService.java
    │   │   ├── servlet/
    │   │   │   ├── AccountServlet.java
    │   │   │   ├── AdminAccountServlet.java
    │   │   │   ├── AdminServlet.java
    │   │   │   ├── AdminTransactionServlet.java
    │   │   │   ├── ChangePasswordServlet.java
    │   │   │   ├── DashboardServlet.java
    │   │   │   ├── DepositServlet.java
    │   │   │   ├── LoginServlet.java
    │   │   │   ├── LogoutServlet.java
    │   │   │   ├── ProfileServlet.java
    │   │   │   ├── SignUpServlet.java
    │   │   │   ├── SuccessServlet.java
    │   │   │   ├── SystemSettingsServlet.java
    │   │   │   ├── TransactionServlet.java
    │   │   │   ├── TransferServlet.java
    │   │   │   ├── UserManagementServlet.java
    │   │   │   └── WithdrawServlet.java
    │   │   └── util/
    │   │       ├── CsrfUtil.java
    │   │       ├── PasswordUtil.java
    │   │       ├── ServletHelper.java
    │   │       └── ValidationUtil.java
    │   ├── resources/
    │   │   ├── db.properties
    │   │   └── schema.sql
    │   └── webapp/
    │       ├── index.jsp
    │       ├── assets/
    │       │   ├── css/style.css
    │       │   └── js/app.js
    │       └── WEB-INF/
    │           ├── web.xml
    │           └── jsp/
    │               ├── admin/
    │               ├── auth/
    │               ├── common/
    │               └── customer/
    └── test/java/com/onlinebanking/
        ├── AdminServiceTest.java
        ├── AuthServiceTest.java
        ├── BankingServiceTest.java
        ├── SecurityAndServletTest.java
        └── TestDatabaseHelper.java
```

---

## 5. Software Installation Requirements

1. **Java Development Kit (JDK):** JDK 17 or newer (tested with JDK 25).
2. **Apache Maven:** Maven 3.8+ (tested with Apache Maven 3.10.2).
3. **Apache Tomcat:** Tomcat 10.0.x or 10.1.x (tested with Tomcat 10.1.62).
   > **Important:** Do **not** use Tomcat 9 or older, because Tomcat 9 uses `javax.servlet.*`, whereas this application uses `jakarta.servlet.*` for Tomcat 10+.

---

## 6. Maven Setup

Verify Java and Maven are available on your `PATH`:

```bash
java -version
mvn -version
```

All dependencies (Jakarta Servlet 5.0 API, JSP 3.0 API, JSTL 2.0, H2, jBCrypt, JUnit 5, Mockito) are declared in `pom.xml`. Maven downloads them automatically during the build.

---

## 7. Database Configuration

The application uses an **embedded H2 database**—no separate MySQL or SQL Server installation is required.

Default settings in `src/main/resources/db.properties`:
- `db.driver=org.h2.Driver`
- `db.url=jdbc:h2:file:~/onlinebanking-data/onlinebanking;DB_CLOSE_DELAY=-1`
- `db.user=sa`
- `db.password=`

You can override database and initial seed settings via environment variables:
- `BANK_DB_URL`
- `BANK_DB_USER`
- `BANK_DB_PASSWORD`
- `BANK_ADMIN_INITIAL_PASSWORD`
- `BANK_DEMO_INITIAL_PASSWORD`

On application startup, `AppContextListener` triggers `DatabaseInitializer`, which automatically creates the tables (`users`, `accounts`, `transactions`, `system_settings`) from `schema.sql` and seeds initial demo data if the `users` table is empty. The standalone schema file is also available at `database/schema.sql`.

---

## 8. How to Build the Project

Run the following command from the project root directory:

```bash
mvn clean package
```

This command:
1. Cleans `target/`.
2. Compiles all Java source files.
3. Executes the automated JUnit 5 test suite.
4. Packages the deployable web archive at:
   ```text
   target/OnlineBanking.war
   ```

---

## 9. How to Deploy on Apache Tomcat 10

1. Copy `target/OnlineBanking.war` into your Tomcat `webapps/` directory:
   ```bash
   cp target/OnlineBanking.war <TOMCAT_HOME>/webapps/OnlineBanking.war
   ```
   *(On Windows PowerShell: `Copy-Item target\OnlineBanking.war <TOMCAT_HOME>\webapps\OnlineBanking.war`)*
2. Start Tomcat:
   - **Windows:** `<TOMCAT_HOME>\bin\startup.bat`
   - **Linux/macOS:** `<TOMCAT_HOME>/bin/startup.sh`
3. Tomcat automatically extracts the WAR and initializes the H2 database on startup.
4. To stop Tomcat cleanly:
   - **Windows:** `<TOMCAT_HOME>\bin\shutdown.bat`
   - **Linux/macOS:** `<TOMCAT_HOME>/bin/shutdown.sh`

---

## 10. How to Access the Application

Once Tomcat is running, open your browser and navigate to:

```text
http://localhost:8080/OnlineBanking/
```

---

## 11. Default Admin & Demo Customer Credentials

The embedded database is automatically seeded on first startup with BCrypt-hashed passwords:

| Role | Username | Initial Password | Notes |
|---|---|---|---|
| **Administrator** | `admin` | `Admin@1234` | Full access to `/admin/*` console |
| **Customer** | `alice` | `Bank@1234` | Has Checking (`CHK-1001-0001`, \$2,500.00) & Savings (`SAV-1001-0002`, \$8,750.00) |
| **Customer** | `bob` | `Bank@1234` | Has Checking (`CHK-1002-0001`, \$1,200.00) & Savings (`SAV-1002-0002`, \$4,500.00) |

> **Security Note:** Change the default admin password or set `BANK_ADMIN_INITIAL_PASSWORD` before any non-local deployment.

---

## 12. Customer Registration Instructions

1. On the login page (`/login`), click **Create an online banking account** (`/signup`).
2. Enter:
   - **Username** (3–50 characters; letters, digits, `.`, `_`, `-`)
   - **Full Name**
   - **Email Address**
   - **Phone & Mailing Address** (optional)
   - **Password** (minimum 8 characters containing at least one uppercase letter, one lowercase letter, and one digit)
3. Submit the form. A starter **Checking account** is automatically opened with a \$0.00 balance, and you are redirected to `/login` to sign in.

---

## 13. How to Test Every Banking Operation

1. **Login / Logout:** Sign in as `alice` / `Bank@1234`. Verify you land on `/customer/dashboard`. Click **Sign Out** in the sidebar and confirm protected URLs (`/customer/dashboard`) redirect back to `/login`.
2. **Open Account:** Go to **Accounts & Open New** (`/customer/accounts`), select `SAVINGS`, enter opening deposit `250.00`, and submit. Verify the new account appears with the configured APY.
3. **Deposit:** Go to **Deposit Funds** (`/customer/deposit`), select an active account, deposit `100.00`, and verify the receipt on `/customer/success` and updated balance. Try entering `0` or `-10` to confirm validation rejects it.
4. **Withdraw:** Go to **Withdraw Funds** (`/customer/withdraw`), withdraw `50.00`, and verify balance decreases. Attempt to withdraw more than the available balance to confirm overdraft prevention.
5. **Money Transfer:** Go to **Transfer Money** (`/customer/transfer`):
   - Transfer `100.00` between your Checking and Savings accounts.
   - Switch **Recipient Type** to **Another Account Number** and transfer `50.00` to `CHK-1002-0001` (Bob's Checking).
   - Verify both `TRANSFER_OUT` (for Alice) and `TRANSFER_IN` (for Bob) appear in transaction histories.
6. **Transaction History & Filters:** Go to **Transaction History** (`/customer/transactions`) and filter by date range, account, type, or keyword.
7. **Profile & Password:** Update profile details on **My Profile** (`/customer/profile`) and change password on **Change Password** (`/customer/change-password`).
8. **Admin Operations:** Log out and sign in as `admin` / `Admin@1234`. Verify `/admin/dashboard`, create/edit/delete a test customer on `/admin/users`, freeze/reactivate an account on `/admin/accounts`, filter all transactions on `/admin/transactions`, view `/admin/reports`, and update limits on `/admin/settings`.
9. **Role Isolation:** While signed in as `alice`, navigate to `/admin/dashboard` and verify a **403 Access Denied** page is returned.

---

## 14. Common Errors and Solutions

- **`UnsupportedClassVersionError` or `java.lang.NoClassDefFoundError: javax/servlet/...`**
  - **Cause:** Deploying to Tomcat 9 or older.
  - **Solution:** Deploy on **Apache Tomcat 10.0 or 10.1**, which implement `jakarta.servlet.*`.
- **`403 Security Validation Failed` on form submit**
  - **Cause:** Session expired or missing `_csrf` token (e.g., submitting a stale browser tab after restarting Tomcat).
  - **Solution:** Reload the page to obtain a fresh CSRF token and resubmit.
- **H2 database locked (`Database may be already in use`)**
  - **Cause:** Another Tomcat process or H2 console is still holding a lock on `~/onlinebanking-data/onlinebanking.mv.db`.
  - **Solution:** Stop the previous Tomcat process cleanly before restarting.
- **Port `8080` already in use**
  - **Solution:** Either stop the process using port `8080` or change the `<Connector port="8080" ...>` in `<TOMCAT_HOME>/conf/server.xml`.
#   O n l i n e - B a n k i n g - P r o j e c t  
 