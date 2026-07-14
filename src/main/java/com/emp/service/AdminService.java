package com.emp.service;

import com.emp.dao.AdminDAO;
import com.emp.model.Admin;
import com.emp.util.PasswordUtil;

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

        if (admin != null) {
            String storedPassword = admin.getPassword();
            boolean verified = PasswordUtil.verifyPassword(password, storedPassword);
            if (!verified) {
                verified = storedPassword != null && storedPassword.equals(password);
            }

            if (verified) {
                this.currentAdmin = admin;
                return admin;
            }
        }
        return null;
    }

    private boolean isDefaultAdminCredentials(String username, String password) {
        return DEFAULT_ADMIN_USERNAME.equals(username) && DEFAULT_ADMIN_PASSWORD.equals(password);
    }

    private Admin createDefaultAdmin() {
        Admin admin = new Admin();
        admin.setUsername(DEFAULT_ADMIN_USERNAME);
        admin.setPassword(PasswordUtil.hashPassword(DEFAULT_ADMIN_PASSWORD));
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

        if (admin != null && passwordMatches(oldPassword, admin.getPassword())) {
            String hashedPassword = PasswordUtil.hashPassword(newPassword);
            boolean updated = adminDAO.updatePassword(adminId, hashedPassword);
            if (updated && currentAdmin != null && currentAdmin.getId() == adminId) {
                currentAdmin.setPassword(hashedPassword);
            }
            return updated;
        }
        return false;
    }

    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }
        try {
            if (PasswordUtil.verifyPassword(rawPassword, storedPassword)) {
                return true;
            }
        } catch (Exception ignored) {
            // Older sample data may contain plain text passwords.
        }
        return storedPassword.equals(rawPassword);
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }
}
