package com.emp.service;

import com.emp.dao.AdminDAO;
import com.emp.model.Admin;

public class AdminService {
    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private AdminDAO adminDAO = new AdminDAO();
    private Admin currentAdmin;

    public Admin authenticate(String username, String password) {
        Admin admin = adminDAO.findByUsername(username);
        if (admin == null && isDefaultAdminCredentials(username, password)) {
            Admin defaultAdmin = createDefaultAdmin();
            if (adminDAO.save(defaultAdmin)) {
                admin = adminDAO.findByUsername(DEFAULT_ADMIN_USERNAME);
            }
        }

        if (admin != null && password.equals(admin.getPassword())) {
            this.currentAdmin = admin;
            return admin;
        }
        return null;
    }

    private boolean isDefaultAdminCredentials(String username, String password) {
        return DEFAULT_ADMIN_USERNAME.equals(username) && DEFAULT_ADMIN_PASSWORD.equals(password);
    }

    private Admin createDefaultAdmin() {
        Admin admin = new Admin();
        admin.setUsername(DEFAULT_ADMIN_USERNAME);
        admin.setPassword(DEFAULT_ADMIN_PASSWORD);
        admin.setFullName("System Administrator");
        admin.setEmail("admin@company.com");
        admin.setPhone("0123456789");
        return admin;
    }

    public boolean updateProfile(Admin admin) {
        return adminDAO.update(admin);
    }

    public boolean changePassword(int adminId, String oldPassword, String newPassword) {
        Admin admin = currentAdmin != null && currentAdmin.getId() == adminId
            ? currentAdmin
            : adminDAO.findById(adminId);

        if (admin != null && oldPassword.equals(admin.getPassword())) {
            boolean updated = adminDAO.updatePassword(adminId, newPassword);
            if (updated && currentAdmin != null && currentAdmin.getId() == adminId) {
                currentAdmin.setPassword(newPassword);
            }
            return updated;
        }
        return false;
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }
}
