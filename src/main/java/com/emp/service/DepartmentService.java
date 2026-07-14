package com.emp.service;

import com.emp.dao.DepartmentDAO;
import com.emp.model.Department;

import java.util.List;

public class DepartmentService {
    private DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    public Department getDepartmentById(int id) {
        return departmentDAO.findById(id);
    }

    public boolean saveDepartment(Department department) {
        if (departmentDAO.existsByName(department.getDepartmentName())) {
            return false;
        }
        return departmentDAO.save(department);
    }

    public boolean updateDepartment(Department department) {
        return departmentDAO.update(department);
    }

    public boolean deleteDepartment(int id) {
        return departmentDAO.delete(id);
    }
}
