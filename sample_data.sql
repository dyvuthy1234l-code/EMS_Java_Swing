-- Sample Data for Employee Management System
USE employee_management_system;

-- Insert Admin (password: admin123 - BCrypt hashed)
-- Valid BCrypt hash for "admin123" with cost factor 12 (verified to match)
INSERT INTO admins (username, password, full_name, email, phone) VALUES
('admin', '$2b$12$xp.JTxj0oB2QtuAts8UgJOHqWf5o/R5PCEunf.jVSA55HsPXjLcGG', 'System Administrator', 'admin@company.com', '0123456789');

-- Insert Departments
INSERT INTO departments (department_name, description) VALUES
('Human Resources', 'HR department managing employee relations'),
('Information Technology', 'IT department managing software and hardware'),
('Finance', 'Finance department managing company finances'),
('Marketing', 'Marketing department managing brand and sales'),
('Operations', 'Operations department managing daily operations');

-- Insert Positions
INSERT INTO positions (position_name, description) VALUES
('HR Manager', 'Manages human resources operations'),
('Software Engineer', 'Develops and maintains software applications'),
('Accountant', 'Manages financial records and transactions'),
('Marketing Manager', 'Oversees marketing campaigns'),
('Operations Manager', 'Manages day-to-day operations');

-- Insert Employees
INSERT INTO employees (employee_code, first_name, last_name, gender, dob, phone, email, address, department_id, position_id, salary, hire_date, status) VALUES
('EMP001', 'John', 'Smith', 'MALE', '1985-06-15', '0123456789', 'john.smith@company.com', '123 Main St, City', 1, 1, 75000.00, '2020-01-15', 'ACTIVE'),
('EMP002', 'Jane', 'Doe', 'FEMALE', '1990-08-20', '0123456790', 'jane.doe@company.com', '456 Oak Ave, City', 2, 2, 85000.00, '2021-03-20', 'ACTIVE'),
('EMP003', 'Mike', 'Johnson', 'MALE', '1988-04-10', '0123456791', 'mike.johnson@company.com', '789 Pine Rd, City', 3, 3, 65000.00, '2019-07-10', 'ACTIVE'),
('EMP004', 'Sarah', 'Williams', 'FEMALE', '1992-12-05', '0123456792', 'sarah.williams@company.com', '321 Elm St, City', 4, 4, 70000.00, '2022-01-05', 'ACTIVE'),
('EMP005', 'David', 'Brown', 'MALE', '1995-03-25', '0123456793', 'david.brown@company.com', '654 Maple Dr, City', 5, 5, 60000.00, '2023-06-01', 'ACTIVE');

-- Insert Attendance
INSERT INTO attendance (employee_id, attendance_date, check_in, check_out, status) VALUES
(1, CURDATE(), '08:30:00', '17:30:00', 'PRESENT'),
(2, CURDATE(), '08:45:00', '17:15:00', 'PRESENT'),
(3, CURDATE(), '09:00:00', '17:00:00', 'LATE'),
(4, CURDATE(), '08:00:00', '16:00:00', 'HALF_DAY'),
(5, CURDATE(), NULL, NULL, 'ABSENT');

-- Insert Leave Requests
INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) VALUES
(1, 'Annual Leave', '2025-07-15', '2025-07-20', 'Vacation with family', 'PENDING'),
(2, 'Sick Leave', '2025-07-10', '2025-07-12', 'Medical appointment', 'APPROVED'),
(3, 'Personal Leave', '2025-07-20', '2025-07-22', 'Personal matters', 'REJECTED');

-- Insert Payroll
INSERT INTO payroll (employee_id, basic_salary, bonus, deduction, tax, net_salary, payment_date) VALUES
(1, 75000.00, 5000.00, 2000.00, 5000.00, 73000.00, '2025-06-30'),
(2, 85000.00, 7500.00, 3000.00, 6500.00, 86000.00, '2025-06-30'),
(3, 65000.00, 3000.00, 1500.00, 4500.00, 62000.00, '2025-06-30'),
(4, 70000.00, 4000.00, 2000.00, 5000.00, 67000.00, '2025-06-30'),
(5, 60000.00, 2000.00, 1000.00, 4000.00, 57000.00, '2025-06-30');
