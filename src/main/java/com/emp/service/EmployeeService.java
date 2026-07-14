package com.emp.service;

import com.emp.dao.EmployeeDAO;
import com.emp.model.Employee;
import com.emp.util.PasswordUtil;

import java.util.List;

public class EmployeeService {
    private static final String DEFAULT_EMPLOYEE_PASSWORD = "123456";
    private EmployeeDAO employeeDAO = new EmployeeDAO();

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
        employee.setEmployeePassword(PasswordUtil.hashPassword(DEFAULT_EMPLOYEE_PASSWORD));
        return employeeDAO.save(employee);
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
        if ((storedPassword == null || storedPassword.isBlank()) && DEFAULT_EMPLOYEE_PASSWORD.equals(password)) {
            return employee;
        }
        if (passwordMatches(password, storedPassword)) {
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
        boolean defaultPasswordValid = (storedPassword == null || storedPassword.isBlank())
            && DEFAULT_EMPLOYEE_PASSWORD.equals(oldPassword);
        if (!defaultPasswordValid && !passwordMatches(oldPassword, storedPassword)) {
            return false;
        }

        return employeeDAO.updateEmployeePassword(employeeId, PasswordUtil.hashPassword(newPassword));
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        try {
            if (PasswordUtil.verifyPassword(rawPassword, storedPassword)) {
                return true;
            }
        } catch (Exception ignored) {
            // Supports old plain text values if any were inserted manually.
        }
        return storedPassword.equals(rawPassword);
    }
}
