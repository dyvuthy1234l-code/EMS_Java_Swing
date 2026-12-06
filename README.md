<div align="center">

<br />

# Employee Management System `v2.0`

### Enterprise Java Swing Desktop HR, Attendance & Payroll Suite

*Role-based desktop HR platform built with **Java 21**, **Swing**, **JDBC**, **MySQL 8**, **Apache POI (`.xlsx`)**, **RFC 4180 CSV Exports**, **PBKDF2-HMAC-SHA256 password security**, and a zero-config **Embedded H2 MySQL-Compatibility Demo Sandbox**.*

<br />

[![Java 21](https://img.shields.io/badge/Java-21_LTS-0f172a?style=for-the-badge&logo=openjdk&logoColor=f59e0b)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/Maven-3.9+-0f172a?style=for-the-badge&logo=apachemaven&logoColor=f43f5e)](https://maven.apache.org/)
[![MySQL 8](https://img.shields.io/badge/MySQL-8.0-0f172a?style=for-the-badge&logo=mysql&logoColor=38bdf8)](https://www.mysql.com/)
[![Embedded H2](https://img.shields.io/badge/Demo_Sandbox-Embedded_H2-10b981?style=for-the-badge)](./src/main/java/com/emp/config/DatabaseConnection.java)
[![JUnit 5](https://img.shields.io/badge/Tests-JUnit_5_Verified-6366f1?style=for-the-badge&logo=junit5&logoColor=white)](./src/test/java/com/emp/service/EmsIntegrationTest.java)

<br />

<img src="./docs/screenshots/dashboard.png" alt="EMS Java Swing v2.0 — HR Command Dashboard" width="100%" />

</div>

---

## Why EMS `v2.0`?

Most student Swing CRUD assignments hardcode plaintext database passwords, crash when MySQL isn't running, and store raw passwords in SQL tables. **EMS `v2.0`** applies real backend engineering discipline to desktop software:

- **PBKDF2-HMAC-SHA256 Security** (`PasswordUtil.java`) — 120,000-iteration salted password hashing with constant-time `MessageDigest.isEqual` verification and automatic transparent upgrade for legacy plaintext records.
- **Zero-Setup Embedded H2 Demo Sandbox** (`DatabaseConnection.java`) — Connects to MySQL via `DB_HOST` / `DB_USER` / `DB_PASSWORD` / `db.properties` with fast 2-second timeouts, and automatically falls back to a pre-seeded **H2 MySQL-compatibility database** (or 1-click **Demo Admin** login) so anyone can launch and test every SQL screen immediately.
- **Dual-Portal RBAC** (`SessionContext` & `SecurityUtil`) — Separate **Admin HR Workspace** (`AppShellFrame`) and **Employee Self-Service Portal** (`EmployeePortalFrame`) with strict service-layer admin guards.
- **Automated Payroll & Exports** (`PayrollService` + Apache POI + `CsvExportUtil`) — `BigDecimal` progressive tax computation, duplicate monthly payroll prevention, native `.xlsx` Excel workbooks, and UTF-8 BOM `.csv` exports on every report tab.
- **Verified JUnit 5 Suite** — Real SQL DAO/Service integration tests covering authentication, RBAC enforcement, employee CRUD, attendance seeding, progressive tax math, and CSV escaping.

---

## Visual Tour

<table>
  <tr>
    <td width="50%" valign="top">
      <h4>Dual-Role Login &amp; 1-Click Offline Demo</h4>
      <p>Clean split-pane Swing authentication supporting Admin &amp; Employee self-service login plus instant 1-click Demo Mode with zero external MySQL setup.</p>
      <img src="./docs/screenshots/login.png" alt="EMS Login Screen" width="100%" />
    </td>
    <td width="50%" valign="top">
      <h4>Payroll Ledger &amp; Excel (<code>.xlsx</code>) Export</h4>
      <p>Monthly batch payroll generation with progressive salary tax calculation, duplicate-period guards, net salary breakdown, and native Apache POI Excel exports.</p>
      <img src="./docs/screenshots/payroll.png" alt="EMS Payroll Management" width="100%" />
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h4>Multi-Tab Reports &amp; 1-Click CSV Export</h4>
      <p>Tabbed Employees, Attendance, and Salary reports backed by RFC 4180 UTF-8 BOM CSV exports (<code>CsvExportUtil.java</code>) ready for Excel and HR audits.</p>
      <img src="./docs/screenshots/reports.png" alt="EMS Reports and CSV Export" width="100%" />
    </td>
  </tr>
</table>

---

## Layered Architecture

```mermaid
flowchart TB
  UI["Swing UI Layer (com.emp.ui)\nLoginForm · AppShellFrame · EmployeePortalFrame · Dashboard · Payroll · Reports"]
  SVC["Service & RBAC Layer (com.emp.service + com.emp.util)\nAdminService · EmployeeService · AttendanceService · LeaveRequestService · PayrollService\nPasswordUtil (PBKDF2) · SecurityUtil · SessionContext · CsvExportUtil"]
  DAO["PreparedStatement DAO Layer (com.emp.dao)\nAdminDAO · EmployeeDAO · DepartmentDAO · PositionDAO · AttendanceDAO · LeaveRequestDAO · PayrollDAO"]
  CFG["DatabaseConnection (com.emp.config)\nExternalized Config · Fast Timeout · Auto Failover"]
  MYSQL[("MySQL 8.0\nProduction DB")]
  H2[("Embedded H2 (MODE=MySQL)\nOffline Demo & JUnit 5 DB")]

  UI --> SVC --> DAO --> CFG
  CFG -->|Primary| MYSQL
  CFG -->|Fallback / DB_MODE=demo| H2
```

---

## Database Schema (ERD)

```mermaid
erDiagram
  DEPARTMENTS ||--o{ EMPLOYEES : contains
  POSITIONS ||--o{ EMPLOYEES : assigns
  EMPLOYEES ||--o{ ATTENDANCE : logs
  EMPLOYEES ||--o{ LEAVE_REQUESTS : submits
  EMPLOYEES ||--o{ PAYROLL : receives

  ADMINS {
    int id PK
    varchar username UK
    varchar password
    varchar full_name
    varchar email UK
  }
  DEPARTMENTS {
    int id PK
    varchar department_name UK
    text description
  }
  POSITIONS {
    int id PK
    varchar position_name UK
    text description
  }
  EMPLOYEES {
    int id PK
    varchar employee_code UK
    varchar first_name
    varchar last_name
    decimal salary
    varchar status
    varchar employee_password
  }
  ATTENDANCE {
    int id PK
    int employee_id FK
    date attendance_date
    time check_in
    time check_out
    decimal working_hours
  }
  LEAVE_REQUESTS {
    int id PK
    int employee_id FK
    varchar leave_type
    date start_date
    date end_date
    varchar status
  }
  PAYROLL {
    int id PK
    int employee_id FK
    decimal basic_salary
    decimal bonus
    decimal deduction
    decimal tax
    decimal net_salary
    date payment_date
  }
```

---

## Quick Start

### Prerequisites
- **JDK 21+**
- **Apache Maven 3.9+**
- **MySQL 8.0** *(optional — app automatically runs in Embedded H2 Demo Mode if MySQL is offline)*

### Build, Test & Run

```bash
# 1. Clone the repository
git clone https://github.com/dyvuthy1234l-code/EMS_Java_Swing.git
cd EMS_Java_Swing

# 2. Run JUnit 5 unit & embedded SQL integration tests + build JAR
mvn clean test package

# 3. Launch immediately in Embedded H2 Demo Mode (zero MySQL setup)
mvn exec:java -DDB_MODE=demo

# 4. Or connect to your local MySQL 8 instance (import schema.sql first)
cp db.properties.example db.properties
# Edit db.properties with your MySQL credentials, then:
mvn exec:java
```

### Demo Credentials (Embedded H2 Sandbox)

| Role | Username / Code | Password |
| :--- | :--- | :--- |
| **HR Admin** | `admin` | `admin123` |
| **Employee Self-Service** | `EMP001` (through `EMP006`) | `123456` |

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/emp/
│   │   ├── config/     # DatabaseConnection (MySQL + Embedded H2 failover & seeding)
│   │   ├── dao/        # 7 parameterized JDBC PreparedStatement DAOs
│   │   ├── model/      # Admin, Employee, Department, Position, Attendance, LeaveRequest, Payroll, Role
│   │   ├── service/    # Business rules, RBAC enforcement & progressive payroll tax engine
│   │   ├── ui/         # Custom-themed Swing Admin Shell, Employee Portal, Payroll (.xlsx) & Reports (.csv)
│   │   ├── util/       # PasswordUtil (PBKDF2), CsvExportUtil, SecurityUtil, SessionContext, ValidationUtil
│   │   └── Main.java   # Application entry point
│   └── resources/img/  # Login artwork & branding assets
└── test/
    └── java/com/emp/   # JUnit 5 unit & H2 SQL integration tests
```

---

<div align="center">
  Engineered by <b>DY VUTHY</b> · Computer Science (Year 3, RUPP) · Java 21 · Swing · JDBC · MySQL
</div>
