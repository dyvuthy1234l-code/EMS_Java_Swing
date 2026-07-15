# Project Structure

ឯកសារនេះពន្យល់ពីតួនាទីរបស់ folder និង file សំខាន់ៗក្នុង Employee Management System។

## Root Files

| File/Folder | តួនាទី |
| --- | --- |
| `pom.xml` | Maven config: project info, Java 21, MySQL connector, BCrypt និង plugin សម្រាប់ compile/run |
| `db.properties` | Database connection config ដែល `DatabaseConnection` អានពេល app ចាប់ផ្តើម |
| `schema.sql` | SQL សម្រាប់បង្កើត database និង tables |
| `sample_data.sql` | Data សាកល្បងសម្រាប់ admin, employees, departments, positions, attendance, leave និង payroll |
| `README.md` | សេចក្តីណែនាំ setup/run/use system |
| `UI_THEME_NOTES.md` | កំណត់ចំណាំអំពីការរចនា UI |
| `src/` | Source code និង resources របស់ Java project |
| `target/` | Output បន្ទាប់ពី Maven build |

## `src/main/java/com/emp`

| File/Folder | តួនាទី |
| --- | --- |
| `Main.java` | Entry point របស់ application។ វា run Swing UI នៅលើ Event Dispatch Thread ហើយបើក `LoginForm` |
| `model/` | Classes តំណាងឲ្យ data/entity |
| `dao/` | Data Access Objects សម្រាប់ query/insert/update/delete database |
| `service/` | Business layer ដែល UI ហៅមុនទៅ DAO |
| `ui/` | Java Swing screens, panels, sidebar, theme និង event handlers |
| `util/` | Helper classes សម្រាប់ database, password hashing និង validation |

## `model`

| File | តួនាទី |
| --- | --- |
| `Admin.java` | Data របស់ admin account |
| `Employee.java` | Data របស់ employee រួមទាំង code, department, position, salary និង password |
| `Department.java` | Data របស់ department |
| `Position.java` | Data របស់ position/job title |
| `Attendance.java` | Data របស់ attendance record |
| `LeaveRequest.java` | Data របស់ leave request និង status |
| `Payroll.java` | Data របស់ salary/payroll record |

## `dao`

| File | តួនាទី |
| --- | --- |
| `AdminDAO.java` | Save/find/update admin និង update password |
| `EmployeeDAO.java` | CRUD employee, search employee, authenticate employee និង update employee password |
| `DepartmentDAO.java` | CRUD/search department |
| `PositionDAO.java` | CRUD/search position |
| `AttendanceDAO.java` | CRUD attendance, count attendance today និង find by employee |
| `LeaveRequestDAO.java` | CRUD leave request, approve/reject និង count pending leave |
| `PayrollDAO.java` | CRUD payroll/salary |

DAO ទាំងនេះប្រើ `DatabaseConnection.getConnection()` ដើម្បីភ្ជាប់ MySQL ហើយប្រើ `PreparedStatement` សម្រាប់ SQL។

## `service`

| File | តួនាទី |
| --- | --- |
| `AdminService.java` | Login admin, create default admin, update profile និង change password |
| `EmployeeService.java` | CRUD employee, authenticate employee និង change employee password |
| `DepartmentService.java` | Business wrapper សម្រាប់ department |
| `PositionService.java` | Business wrapper សម្រាប់ position |
| `AttendanceService.java` | CRUD attendance និង helper សម្រាប់ check-in/check-out/count |
| `LeaveRequestService.java` | Save/update/approve/reject leave និង count pending |
| `PayrollService.java` | Save/update/delete payroll |

Service layer ជាកន្លែងដែល UI គួរហៅ ដើម្បីកុំឲ្យ UI ទាក់ទង DAO ដោយផ្ទាល់។

## `ui`

| File | តួនាទី |
| --- | --- |
| `LoginForm.java` | Login screen សម្រាប់ Admin និង Employee |
| `AppShellFrame.java` | Main window សម្រាប់ Admin។ វាគ្រប់គ្រង sidebar និង CardLayout module |
| `SidebarPanel.java` | Sidebar របស់ Admin: Dashboard, Employees, Departments, Positions, Attendance, Leave, Salary, Reports, Settings, Logout |
| `DashboardForm.java` | Dashboard data summary និង recent employees |
| `EmployeeForm.java` | Employee CRUD form |
| `DepartmentForm.java` | Department CRUD form |
| `PositionForm.java` | Position CRUD form |
| `AttendanceForm.java` | Attendance CRUD form |
| `LeaveForm.java` | Leave Management: approve, reject, update, search |
| `PayrollForm.java` | Payroll/Salary CRUD form |
| `ReportsForm.java` | Report tabs សម្រាប់ employee, attendance និង salary |
| `SettingsForm.java` | Admin change password screen |
| `ProfileForm.java` | Admin profile/update password UI ដែលនៅសល់ក្នុង project |
| `EmployeePortalFrame.java` | Main window សម្រាប់ Employee self-service |
| `EmployeeSidebarPanel.java` | Sidebar របស់ Employee Portal |
| `UITheme.java` | Shared UI colors, fonts, fields, buttons, panels, tables និង helper layout |
| `InternalFrameAdapter.java` | Adapter/helper class សម្រាប់ frame behavior |

## `util`

| File | តួនាទី |
| --- | --- |
| `DatabaseConnection.java` | Load MySQL driver, read `db.properties`, create/close JDBC connection |
| `PasswordUtil.java` | Hash និង verify password ដោយ BCrypt |
| `ValidationUtil.java` | Validate login, email, phone, salary និង date |
| `GenerateHash.java` | Utility សម្រាប់ generate password hash |

## `src/main/resources`

| File/Folder | តួនាទី |
| --- | --- |
| `img/bg.jpg` | Background image នៅ login brand panel |
| `img/school_logo.jpg` | Logo ប្រើនៅ login និង sidebar |
