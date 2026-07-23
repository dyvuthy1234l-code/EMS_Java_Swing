package com.emp.service;

import com.emp.dao.DepartmentDAO;
import com.emp.model.Department;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class DepartmentService {
    private static final CopyOnWriteArrayList<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private DepartmentDAO departmentDAO = new DepartmentDAO();

    public static void addChangeListener(Runnable listener) {
        if (listener != null) {
            CHANGE_LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeChangeListener(Runnable listener) {
        CHANGE_LISTENERS.remove(listener);
    }

    private void notifyChanged() {
        for (Runnable listener : CHANGE_LISTENERS) {
            listener.run();
        }
    }

    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    public int countAllDepartments() {
        return departmentDAO.countAll();
    }

    public Department getDepartmentById(int id) {
        return departmentDAO.findById(id);
    }

    public boolean saveDepartment(Department department) {
        SecurityUtil.requireAdmin();
        if (departmentDAO.existsByName(department.getDepartmentName())) {
            return false;
        }
        boolean success = departmentDAO.save(department);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean updateDepartment(Department department) {
        SecurityUtil.requireAdmin();
        if (departmentDAO.existsByNameAndNotId(department.getDepartmentName(), department.getId())) {
            return false;
        }
        boolean success = departmentDAO.update(department);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean deleteDepartment(int id) {
        SecurityUtil.requireAdmin();
        com.emp.dao.EmployeeDAO employeeDAO = new com.emp.dao.EmployeeDAO();
        if (employeeDAO.existsByDepartmentId(id)) {
            return false;
        }
        boolean success = departmentDAO.delete(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }
}
