package com.emp.service;

import com.emp.dao.EmployeeDAO;
import com.emp.model.Employee;

import java.util.List;

public class EmployeeService {
    private static final String DEFAULT_EMPLOYEE_PASSWORD = "123456";
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private AttendanceService attendanceService = new AttendanceService();

    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    public Employee getEmployeeById(int id) {
        return employeeDAO.findById(id);
    }

    public Employee getEmployeeByCode(String code) {
        return employeeDAO.findByCode(code);
    }

    public List<Employee> searchEmployees(String keyword) {
        return employeeDAO.search(keyword);
    }

    public boolean saveEmployee(Employee employee) {
        if (employeeDAO.existsByCode(employee.getEmployeeCode())) {
            return false;
        }
        if (employeeDAO.existsByEmail(employee.getEmail())) {
            return false;
        }
        employee.setEmployeePassword(DEFAULT_EMPLOYEE_PASSWORD);
        int employeeId = employeeDAO.saveAndReturnId(employee);
        return employeeId > 0 && attendanceService.ensureTodayAttendanceForEmployee(employeeId);
    }

    public boolean updateEmployee(Employee employee) {
        return employeeDAO.update(employee);
    }

    public boolean deleteEmployee(int id) {
        return employeeDAO.delete(id);
    }

    public int countAllEmployees() {
        return employeeDAO.countAll();
    }

    public Employee authenticateEmployee(String username, String password) {
        Employee employee = employeeDAO.findByCode(username);
        if (employee == null || employee.getStatus() == null || !"ACTIVE".equalsIgnoreCase(employee.getStatus())) {
            return null;
        }

        String storedPassword = employee.getEmployeePassword();
        if (storedPassword == null || storedPassword.isEmpty()) {
            if (DEFAULT_EMPLOYEE_PASSWORD.equals(password)) {
                return employee;
            }
            return null;
        }
        if (password.equals(storedPassword)) {
            return employee;
        }
        return null;
    }

    public boolean changeEmployeePassword(int employeeId, String oldPassword, String newPassword) {
        Employee employee = employeeDAO.findById(employeeId);
        if (employee == null) {
            return false;
        }

        String storedPassword = employee.getEmployeePassword();
        boolean defaultPasswordValid = (storedPassword == null || storedPassword.isEmpty())
            && DEFAULT_EMPLOYEE_PASSWORD.equals(oldPassword);
        if (!defaultPasswordValid && !oldPassword.equals(storedPassword)) {
            return false;
        }

        return employeeDAO.updateEmployeePassword(employeeId, newPassword);
    }
}
