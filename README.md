# Employee Management System - Java Swing

ប្រព័ន្ធនេះជា Desktop Application សម្រាប់គ្រប់គ្រងបុគ្គលិក ដោយប្រើ Java Swing, JDBC និង MySQL។ វាមានផ្នែក Admin សម្រាប់គ្រប់គ្រងទិន្នន័យសំខាន់ៗ និង Employee Portal សម្រាប់បុគ្គលិកមើលព័ត៌មានផ្ទាល់ខ្លួន ស្នើសុំច្បាប់ និងប្ដូរពាក្យសម្ងាត់។

## មុខងារសំខាន់ៗ

- Login ជា Admin ឬ Employee
- Dashboard បង្ហាញចំនួនបុគ្គលិក, department, attendance ថ្ងៃនេះ និង leave request ដែលកំពុងរង់ចាំ
- CRUD បុគ្គលិក, department, position, attendance, leave request និង payroll
- Reports សម្រាប់ employee, attendance និង salary
- Settings សម្រាប់ Admin ប្ដូរពាក្យសម្ងាត់
- Employee Portal សម្រាប់មើល profile, attendance, salary, submit leave request និង change password

## Technology

- Java 21
- Java Swing
- JDBC
- MySQL
- Maven
- BCrypt password hashing

## តម្រូវការមុន Run

1. ដំឡើង JDK 21
2. ដំឡើង Maven
3. ដំឡើង MySQL ឬ Laragon/MySQL
4. បើក MySQL server ឲ្យដំណើរការ

## Database Setup

បង្កើត database និង table:

```bash
mysql -u root -p < schema.sql
```

បញ្ចូល sample data:

```bash
mysql -u root -p employee_management_system < sample_data.sql
```

កែ database connection នៅ file `db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/employee_management_system?useSSL=false&serverTimezone=UTC
db.username=root
db.password=
```

បើ MySQL របស់អ្នកមាន password សូមដាក់នៅ `db.password`។ Project នេះអាន config ពី `db.properties` មុនគេ ដូច្នេះមិនចាំបាច់កែ Java code ក្នុង `DatabaseConnection.java` ទេ។

## របៀប Run Project

Run ដោយ Maven:

```bash
mvn clean compile exec:java
```

ឬ build project:

```bash
mvn package
```

Entry point របស់ app គឺ:

```text
src/main/java/com/emp/Main.java
```

## Default Login

Admin:

```text
Username: admin
Password: admin123
```

Employee sample:

```text
Username: EMP001
Password: 123456
```

ចំណាំ៖ employee នៅ sample data អាច login ដោយ `123456` ទោះ `employee_password` នៅទទេក៏ដោយ ព្រោះ `EmployeeService` មាន fallback default password។ បន្ទាប់ពី employee ប្ដូរពាក្យសម្ងាត់ ប្រព័ន្ធនឹងរក្សាទុក password ថ្មីជា BCrypt hash។

## របៀបប្រើ System

1. បើក application នឹងឃើញ Login screen។
2. បញ្ចូល username និង password។
3. ចុច `Admin` ដើម្បីចូល Admin Dashboard ឬចុច `Employee` ដើម្បីចូល Employee Portal។
4. នៅ Admin screen ប្រើ sidebar ខាងឆ្វេងដើម្បីប្ដូរ module។
5. នៅ form CRUD ជ្រើស row ក្នុង table មុនពេល update/delete។
6. នៅ Leave Management ជ្រើស leave request រួច approve/reject/update។
7. នៅ Employee Portal បុគ្គលិកអាច submit leave request និងមើលប្រវត្តិផ្ទាល់ខ្លួនបាន។

## Documentation បន្ថែម

- `PROJECT_STRUCTURE.md` ពន្យល់ពីតួនាទី folder និង file នីមួយៗ
- `PROJECT_FLOW.md` ពន្យល់ពី flow របស់ project និងរបៀប class/function ហៅគ្នា
- `PROJECT_EVENTS.md` ពន្យល់ពី events/listeners នៅក្នុង UI និងដំណើរការរបស់វា
- `UI_THEME_NOTES.md` កំណត់ចំណាំអំពី UI theme

## Architecture សង្ខេប

Project បែងចែកជា 4 layer ចម្បង:

- `ui` បង្ហាញ screen និងចាប់ event ពី user
- `service` ដាក់ business logic និង validation ជាមូលដ្ឋាន
- `dao` ទាក់ទង database ដោយ JDBC
- `model` តំណាងឲ្យទិន្នន័យពី table

Flow ទូទៅ:

```text
User clicks UI -> UI Form -> Service -> DAO -> MySQL -> DAO -> Service -> UI refresh/message
```

## License

Project នេះសម្រាប់ការសិក្សា និងអភិវឌ្ឍជំនាញ Java Swing/MySQL។
