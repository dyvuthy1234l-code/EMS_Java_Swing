# Employee Management System

A professional HR desktop application built with Java Swing, JDBC, and MySQL.

## Technology Stack

- **Java 21** - Programming language
- **Java Swing** - UI Framework
- **JDBC** - Database connectivity
- **MySQL** - Database
- **Maven** - Build tool
- **FlatLaf** - Modern Look and Feel

## Features

### Login
- Modern UI with company branding
- Username and password authentication
- Show password toggle
- BCrypt password hashing

### Admin Dashboard
- Summary cards showing:
  - Total Employees
  - Total Departments
  - Attendance Today
  - Pending Leave Requests
- Recent employees table

### Modules
1. **Employees** - Full CRUD operations for employee management
2. **Departments** - Department management
3. **Positions** - Position management
4. **Attendance** - Attendance tracking with check-in/check-out times
5. **Leave Management** - Leave request approval/rejection
6. **Payroll** - Salary management with calculation
7. **Reports** - Employee, Attendance, and Payroll reports
8. **Profile** - Admin profile management and password change

## Database Setup

1. Create the database and tables:
```bash
mysql -u root -p < schema.sql
```

2. Insert sample data:
```bash
mysql -u root -p < sample_data.sql
```

3. Update database connection in `src/main/java/com/emp/util/DatabaseConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/employee_management_system?useSSL=false&serverTimezone=UTC";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

## Running the Application

```bash
mvn clean compile exec:java
```

Or run the JAR file:
```bash
mvn package
java -jar target/employee-management-system-1.0.0.jar
```

## Default Credentials

- Username: `admin`
- Password: `admin123`

Employee portal sample login:
- Username: `EMP001`
- Password: `123456`

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── emp/
│   │           ├── Main.java           # Application entry point
│   │           ├── model/              # Entity classes
│   │           │   ├── Admin.java
│   │           │   ├── Department.java
│   │           │   ├── Position.java
│   │           │   ├── Employee.java
│   │           │   ├── Attendance.java
│   │           │   ├── LeaveRequest.java
│   │           │   └── Payroll.java
│   │           ├── dao/                # Data Access Objects
│   │           │   ├── AdminDAO.java
│   │           │   ├── DepartmentDAO.java
│   │           │   ├── PositionDAO.java
│   │           │   ├── EmployeeDAO.java
│   │           │   ├── AttendanceDAO.java
│   │           │   ├── LeaveRequestDAO.java
│   │           │   └── PayrollDAO.java
│   │           ├── service/            # Service layer
│   │           │   ├── AdminService.java
│   │           │   ├── DepartmentService.java
│   │           │   ├── PositionService.java
│   │           │   ├── EmployeeService.java
│   │           │   ├── AttendanceService.java
│   │           │   ├── LeaveRequestService.java
│   │           │   └── PayrollService.java
│   │           ├── ui/                 # UI Components
│   │           │   ├── LoginForm.java
│   │           │   ├── DashboardForm.java
│   │           │   ├── EmployeeForm.java
│   │           │   ├── DepartmentForm.java
│   │           │   ├── PositionForm.java
│   │           │   ├── AttendanceForm.java
│   │           │   ├── LeaveForm.java
│   │           │   ├── PayrollForm.java
│   │           │   ├── ReportsForm.java
│   │           │   └── ProfileForm.java
│   │           └── util/               # Utility classes
│   │               ├── DatabaseConnection.java
│   │               ├── PasswordUtil.java
│   │               └── ValidationUtil.java
│   └── resources/
└── test/
```

## Architecture

- **MVC Pattern** - Model-View-Controller separation
- **DAO Pattern** - Data Access Objects for database operations
- **Service Layer** - Business logic layer
- **PreparedStatement** - Secure SQL queries
- **SOLID Principles** - Clean code practices

## License

This project is for educational purposes.
