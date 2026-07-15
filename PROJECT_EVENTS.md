# Project Events

ឯកសារនេះពន្យល់ពី events/listeners ដែលមានក្នុង UI និងដំណើរការរបស់ event នីមួយៗ។

## Event Pattern សំខាន់

Project នេះប្រើ Java Swing event listeners ជាចម្បង:

- `addActionListener(...)` សម្រាប់ button, checkbox, text field Enter និង menu
- `addListSelectionListener(...)` សម្រាប់ table row selection
- `JOptionPane` សម្រាប់ confirmation និង message feedback
- `CardLayout` សម្រាប់ navigation event ពី sidebar ទៅ screen ផ្សេងៗ

Flow ទូទៅ:

```text
User action
 -> Swing listener
 -> private method in UI class
 -> Service
 -> DAO/database
 -> refresh table/card/message
```

## Login Events - `LoginForm.java`

| Event | Method/Code | ដំណើរការ |
| --- | --- | --- |
| Show password checkbox | `showPassword.addActionListener(...)` | បើ checkbox selected វាបង្ហាញ password ដោយ set echo char ទៅ `0`; បើ unselected វាត្រឡប់ទៅ echo char ដើម |
| Admin button | `adminButton.addActionListener(this::adminLoginAction)` | Validate username/password បន្ទាប់មកហៅ `AdminService.authenticate()`។ បើជោគជ័យបើក `AppShellFrame` |
| Employee button | `employeeButton.addActionListener(this::employeeLoginAction)` | Validate username/password បន្ទាប់មកហៅ `EmployeeService.authenticateEmployee()`។ បើជោគជ័យបើក `EmployeePortalFrame` |
| Press Enter in username/password field | `passwordField.addActionListener(enterSubmit)` និង `emailField.addActionListener(enterSubmit)` | ហៅ `smartLoginAction()` ដែលសាកល្បង Employee login មុន បន្ទាប់មក Admin login |

## Admin Navigation Events - `SidebarPanel.java` និង `AppShellFrame.java`

| Event | Location | ដំណើរការ |
| --- | --- | --- |
| Click Dashboard/Employees/Departments/etc. | `SidebarPanel` menu button listeners | `setActive(key)` ប្ដូរ active style ហើយ `navigator.accept(key)` ហៅទៅ `AppShellFrame.showModule(key)` |
| Show module | `AppShellFrame.showModule()` | បង្កើត form តាម key បើមិនទាន់ loaded រួចបង្ហាញ card ដោយ `CardLayout` |
| Click Settings | `SidebarPanel` bottom button | បើក `SettingsForm` តាម key `settings` |
| Click Logout | `SidebarPanel` bottom button | ហៅ `logoutAction.run()` -> `AppShellFrame.logout()` -> បិទ shell ហើយបើក `LoginForm` វិញ |

## Employee CRUD Events - `EmployeeForm.java`

| Event | ដំណើរការ |
| --- | --- |
| Add button | ហៅ `addEmployee()` អាន form, validate, create `Employee`, ហៅ `EmployeeService.saveEmployee()`, បង្ហាញ message និង reload table |
| Update button | ហៅ `updateEmployee()` ត្រូវមាន selected employee, update data តាម service/DAO ហើយ reload |
| Delete button | ហៅ `deleteEmployee()` ត្រូវមាន selected employee, សួរ confirm, delete តាម id ហើយ reload |
| Clear button | ហៅ `clearForm()` ដើម្បីសម្អាត input |
| Search button | ហៅ `searchEmployees()` ដើម្បី filter/search employee list |
| Press Enter in search field | ហៅ `searchEmployees()` ដូច Search button |
| Select table row | `table.getSelectionModel().addListSelectionListener(...)` បញ្ចូល data ពី row ទៅ form សម្រាប់ update/delete |

## Department Events - `DepartmentForm.java`

| Event | ដំណើរការ |
| --- | --- |
| Add | `addDepartment()` save department ថ្មី |
| Update | `updateDepartment()` update row ដែលបាន select |
| Delete | `deleteDepartment()` confirm ហើយ delete department |
| Clear | `clearForm()` សម្អាត field |
| Search/Enter | `searchDepartments()` |
| Select table row | បំពេញ id/name/description ទៅ form |

## Position Events - `PositionForm.java`

| Event | ដំណើរការ |
| --- | --- |
| Save | `savePosition()` បន្ថែម position |
| Update | `updatePosition()` កែ position ដែលបាន select |
| Delete | `deletePosition()` confirm ហើយ delete |
| Clear | `clearForm()` |
| Search/Enter | `searchPositions()` |
| Select table row | បំពេញ form ពី selected row |

## Attendance Events - `AttendanceForm.java`

| Event | ដំណើរការ |
| --- | --- |
| Add | `addAttendance()` បង្កើត attendance record |
| Update | `updateAttendance()` កែ attendance ដែលបាន select |
| Delete | `deleteAttendance()` confirm ហើយ delete |
| Clear | `clearForm()` |
| Search/Enter | `searchAttendance()` |
| Select table row | បំពេញ form ពី selected attendance record |

Attendance data ទាក់ទង table `attendance` ហើយ employee ត្រូវមាន `employee_id` ត្រឹមត្រូវ។

## Leave Management Events - `LeaveForm.java`

| Event | Method | ដំណើរការ |
| --- | --- | --- |
| Approve button | `approveLeave()` | ពិនិត្យ selected id, សួរ confirm, ហៅ `LeaveRequestService.approveLeaveRequest(id)`, DAO update status ទៅ `APPROVED`, reload table |
| Reject button | `rejectLeave()` | ពិនិត្យ selected id, សួរ confirm, ហៅ `LeaveRequestService.rejectLeaveRequest(id)`, DAO update status ទៅ `REJECTED`, reload table |
| Update button | `updateLeave()` | អាន field, create/update `LeaveRequest`, ហៅ `LeaveRequestService.updateLeaveRequest()` |
| Clear button | `clearForm()` | សម្អាត form |
| Search button | `searchLeave()` | ស្វែងរក leave request តាម keyword |
| Press Enter in search field | `searchLeave()` | ដំណើរការដូច Search button |
| Select table row | `ListSelectionListener` | បញ្ចូល leave data ទៅ form ដើម្បីឲ្យ approve/reject/update បាន |

## Payroll Events - `PayrollForm.java`

| Event | ដំណើរការ |
| --- | --- |
| Add | `addPayroll()` បន្ថែម salary/payroll record |
| Update | `updatePayroll()` កែ record ដែលបាន select |
| Delete | `deletePayroll()` confirm ហើយ delete |
| Clear | `clearForm()` |
| Search/Enter | `searchPayroll()` |
| Select table row | បំពេញ payroll form ពី selected row |

## Reports Events - `ReportsForm.java`

`ReportsForm` ប្រើ `JTabbedPane`។ Tab បីត្រូវបានបង្កើតពេល form load:

- Employees tab អាន data ពី `EmployeeService.getAllEmployees()`
- Attendance tab អាន data ពី `AttendanceService.getAllAttendance()`
- Salary tab អាន data ពី `PayrollService.getAllPayroll()` និងគណនា total net salary

វាមិនមាន CRUD button event ទេ។ វាជា read-only report screen។

## Settings/Profile Events

| File | Event | ដំណើរការ |
| --- | --- | --- |
| `SettingsForm.java` | Update button | ហៅ `changePassword()` សម្រាប់ Admin password change |
| `SettingsForm.java` | Clear button | ហៅ `clearForm()` |
| `ProfileForm.java` | Update Profile button | ហៅ `updateProfile()` ហើយ update admin profile |
| `ProfileForm.java` | Change Password button | ហៅ `changePassword()` |

## Employee Portal Events - `EmployeePortalFrame.java`

| Event | Method | ដំណើរការ |
| --- | --- | --- |
| Employee sidebar menu click | `showModule(key)` | ប្ដូរ card ទៅ info, attendance, leave, salary ឬ password |
| Submit Request button | `submitLeaveRequest()` | Validate date, check end date >= start date, save leave request ជា `PENDING`, reload leave table |
| Change Password Update button | `changePassword()` | Check empty fields, compare new/confirm password, ហៅ `EmployeeService.changeEmployeePassword()` |
| Change Password Clear button | `clearPasswordForm()` | សម្អាត password fields |
| Logout button | `logout()` | បិទ Employee Portal ហើយបើក `LoginForm` វិញ |

## Table Selection Events

Form CRUD ភាគច្រើនមាន event:

```java
table.getSelectionModel().addListSelectionListener(e -> { ... });
```

ដំណើរការ:

```text
User selects row
 -> listener reads selected row
 -> copies values into form fields
 -> update/delete buttons can use selected id
```

Event នេះសំខាន់ ព្រោះ update/delete ត្រូវដឹងថា record ណាដែល user បានជ្រើស។

## Confirmation/Dialog Events

ពេល delete, approve, reject ឬ action សំខាន់ៗ System ប្រើ:

```text
JOptionPane.showConfirmDialog(...)
```

បើ user ជ្រើស `YES` ទើប service/DAO ដំណើរការ។ បន្ទាប់ពី action ជោគជ័យ ឬបរាជ័យ វាបង្ហាញ message ដោយ:

```text
JOptionPane.showMessageDialog(...)
```
