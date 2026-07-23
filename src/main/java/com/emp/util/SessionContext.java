package com.emp.util;

import com.emp.model.Admin;
import com.emp.model.Employee;
import com.emp.model.Role;

public class SessionContext {
    private static Role currentRole;
    private static Admin currentAdmin;
    private static Employee currentEmployee;

    public static void setAdmin(Admin admin) {
        currentRole = Role.ADMIN;
        currentAdmin = admin;
        currentEmployee = null;
    }

    public static void setEmployee(Employee employee) {
        currentRole = Role.EMPLOYEE;
        currentEmployee = employee;
        currentAdmin = null;
    }

    public static void clear() {
        currentRole = null;
        currentAdmin = null;
        currentEmployee = null;
    }

    public static Role getCurrentRole() {
        return currentRole;
    }
    
    public static Employee getCurrentEmployee() {
        return currentEmployee;
    }
    
    public static Admin getCurrentAdmin() {
        return currentAdmin;
    }
}
