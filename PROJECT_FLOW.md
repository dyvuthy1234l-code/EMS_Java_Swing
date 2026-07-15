# Project Flow

ឯកសារនេះពន្យល់ពីរបៀប project ដំណើរការ និង class/function ហៅគ្នា។

## Flow ចាប់ផ្តើម Application

```text
Main.main()
 -> SwingUtilities.invokeLater(...)
 -> UIManager.setLookAndFeel(...)
 -> new LoginForm().setVisible(true)
```

`Main.java` បើក UI នៅលើ Swing Event Dispatch Thread ដើម្បីឲ្យ UI ដំណើរការត្រឹមត្រូវ។

## Login Flow

```text
LoginForm
 -> user enters username/password
 -> Admin button calls adminLoginAction()
 -> Employee button calls employeeLoginAction()
 -> Enter key calls smartLoginAction()
```

Admin login:

```text
adminLoginAction()
 -> ValidationUtil.validateLogin()
 -> AdminService.authenticate()
 -> AdminDAO find/verify password
 -> openAdminShell()
 -> AppShellFrame
```

Employee login:

```text
employeeLoginAction()
 -> ValidationUtil.validateLogin()
 -> EmployeeService.authenticateEmployee()
 -> EmployeeDAO find/verify employee password
 -> openEmployeePortal()
 -> EmployeePortalFrame
```

Enter key flow:

```text
smartLoginAction()
 -> try EmployeeService.authenticateEmployee()
 -> if fail try AdminService.authenticate()
 -> if both fail show "Invalid username or password"
```

## Admin Shell Flow

`AppShellFrame` ជា main window របស់ Admin។ វាប្រើ `CardLayout` ដើម្បីប្ដូរ screen តាម sidebar។

```text
AppShellFrame(admin)
 -> new SidebarPanel(admin, this::showModule, this::logout)
 -> showModule("dashboard")
```

ពេលចុច menu:

```text
SidebarPanel button click
 -> setActive(key)
 -> navigator.accept(key)
 -> AppShellFrame.showModule(key)
 -> createCard(key) if not loaded
 -> cardLayout.show(cards, key)
```

Mapping module:

| Key | Form |
| --- | --- |
| `dashboard` | `DashboardForm` |
| `employees` | `EmployeeForm` |
| `departments` | `DepartmentForm` |
| `positions` | `PositionForm` |
| `attendance` | `AttendanceForm` |
| `leave` | `LeaveForm` |
| `payroll` | `PayrollForm` |
| `reports` | `ReportsForm` |
| `settings` | `SettingsForm` |

Logout flow:

```text
SidebarPanel Logout
 -> AppShellFrame.logout()
 -> dispose current frame
 -> new LoginForm().setVisible(true)
```

## CRUD Flow ទូទៅ

ស្ទើរតែ form CRUD ទាំងអស់ប្រើ pattern ដូចគ្នា:

```text
User clicks Add/Update/Delete/Search
 -> UI method in Form
 -> validate/read input
 -> create/update Model object
 -> call Service
 -> Service calls DAO
 -> DAO executes SQL with DatabaseConnection
 -> return boolean/list
 -> UI shows message and reloads table
```

ឧទាហរណ៍ Employee add:

```text
EmployeeForm.addEmployee()
 -> read text fields/combo boxes
 -> ValidationUtil checks important fields
 -> EmployeeService.saveEmployee(employee)
 -> EmployeeDAO.save(employee)
 -> INSERT INTO employees ...
 -> loadEmployees()
```

ឧទាហរណ៍ Delete:

```text
table row selected
 -> selected id stored/read from hidden id field or selected variable
 -> user clicks Delete
 -> JOptionPane confirm
 -> Service.delete...
 -> DAO.delete(id)
 -> reload table
```

## Dashboard Flow

```text
DashboardForm()
 -> initComponents()
 -> loadDashboardData()
 -> EmployeeService.getAllEmployees()
 -> DepartmentService.getAllDepartments()
 -> AttendanceService.countTodayAttendance()
 -> LeaveRequestService.countPendingLeaveRequests()
 -> update labels and recent employee table
```

Dashboard មិនសរសេរ data ទេ។ វាអាន data ពី service layer ដើម្បីបង្ហាញ summary។

## Leave Management Flow

Admin side:

```text
LeaveForm
 -> loadLeaveRequests()
 -> table displays leave rows
 -> row selection fills form
```

Approve:

```text
Approve button
 -> approveLeave()
 -> check selected id
 -> confirm dialog
 -> LeaveRequestService.approveLeaveRequest(id)
 -> LeaveRequestDAO.approve(id)
 -> UPDATE leave_requests SET status='APPROVED', approved_date=NOW()
 -> reload table
```

Reject:

```text
Reject button
 -> rejectLeave()
 -> LeaveRequestService.rejectLeaveRequest(id)
 -> LeaveRequestDAO.reject(id)
 -> UPDATE leave_requests SET status='REJECTED', approved_date=NOW()
 -> reload table
```

Employee side:

```text
EmployeePortalFrame.buildLeavePanel()
 -> employee fills leave type/start/end/reason
 -> Submit Request button
 -> submitLeaveRequest()
 -> validate date and date order
 -> LeaveRequestService.saveLeaveRequest()
 -> status = PENDING
 -> reload employee leave table
```

## Employee Portal Flow

`EmployeePortalFrame` ប្រើ `EmployeeSidebarPanel` និង `CardLayout` ដូច Admin shell ប៉ុន្តែ module តិចជាង និងសម្រាប់ self-service។

| Key | Purpose |
| --- | --- |
| `info` | មើលព័ត៌មានផ្ទាល់ខ្លួន read-only |
| `attendance` | មើល attendance history |
| `leave` | Submit leave request និងមើល leave history |
| `salary` | មើល payroll/salary history |
| `password` | ប្ដូរពាក្យសម្ងាត់ |

Password change:

```text
Change Password form
 -> changePassword()
 -> check empty fields
 -> check new password == confirm password
 -> EmployeeService.changeEmployeePassword(employeeId, oldPassword, newPassword)
 -> DAO update hashed password
 -> clear form
```

## Database Flow

```text
DatabaseConnection static block
 -> load MySQL driver
 -> read db.properties from project root
 -> fallback to classpath/default values
```

ពេល DAO ត្រូវការ database:

```text
DatabaseConnection.getConnection()
 -> DriverManager.getConnection(URL, USERNAME, PASSWORD)
 -> DAO runs SQL
 -> try-with-resources closes statement/resultset/connection
```

## Data Tables

| Table | ប្រើសម្រាប់ |
| --- | --- |
| `admins` | Admin login/profile/password |
| `employees` | Employee info និង employee login password |
| `departments` | Department list |
| `positions` | Position/job title list |
| `attendance` | Attendance records |
| `leave_requests` | Leave request workflow |
| `payroll` | Salary/payroll records |
