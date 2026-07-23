package com.emp.service;

import com.emp.dao.EmployeeDAO;
import com.emp.model.Employee;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class EmployeeService {
    private static final String DEFAULT_EMPLOYEE_PASSWORD = "123456";
    private static final CopyOnWriteArrayList<Runnable> EMPLOYEE_CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceService attendanceService = new AttendanceService();

    public static void addEmployeeChangeListener(Runnable listener) {
        if (listener != null) {
            EMPLOYEE_CHANGE_LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeEmployeeChangeListener(Runnable listener) {
        EMPLOYEE_CHANGE_LISTENERS.remove(listener);
    }

    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    public List<Employee> getRecentEmployees(int limit) {
        return employeeDAO.findRecent(limit);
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
        SecurityUtil.requireAdmin();
        if (employeeDAO.existsByCode(employee.getEmployeeCode())) {
            return false;
        }
        if (employeeDAO.existsByEmail(employee.getEmail())) {
            return false;
        }
        if (employeeDAO.existsByPhone(employee.getPhone())) {
            return false;
        }
        employee.setEmployeePassword(DEFAULT_EMPLOYEE_PASSWORD);
        int employeeId = employeeDAO.saveAndReturnId(employee);
        if (employeeId <= 0) {
            return false;
        }
        attendanceService.ensureTodayAttendanceForEmployee(employeeId);
        notifyEmployeeChanged();
        return true;
    }

    public boolean updateEmployee(Employee employee) {
        SecurityUtil.requireAdmin();
        if (employeeDAO.existsByCodeAndNotId(employee.getEmployeeCode(), employee.getId())) {
            return false;
        }
        if (employeeDAO.existsByEmailAndNotId(employee.getEmail(), employee.getId())) {
            return false;
        }
        if (employeeDAO.existsByPhoneAndNotId(employee.getPhone(), employee.getId())) {
            return false;
        }
        boolean updated = employeeDAO.update(employee);
        if (updated) {
            notifyEmployeeChanged();
        }
        return updated;
    }

    public boolean deleteEmployee(int id) {
        SecurityUtil.requireAdmin();
        boolean deleted = employeeDAO.delete(id);
        if (deleted) {
            notifyEmployeeChanged();
        }
        return deleted;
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

    private void notifyEmployeeChanged() {
        for (Runnable listener : EMPLOYEE_CHANGE_LISTENERS) {
            try {
                listener.run();
            } catch (RuntimeException ignored) {
                // A stale UI listener must not change the employee operation result.
            }
        }
    }
}
