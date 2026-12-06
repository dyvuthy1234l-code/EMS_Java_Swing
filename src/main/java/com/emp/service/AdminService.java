package com.emp.service;

import com.emp.dao.AdminDAO;
import com.emp.model.Admin;
import com.emp.util.PasswordUtil;
import com.emp.util.SessionContext;

public class AdminService {
    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final AdminDAO adminDAO = new AdminDAO();
    private Admin currentAdmin;

    public Admin authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        Admin admin = adminDAO.findByUsername(username);
        if (admin == null && isDefaultAdminCredentials(username, password)) {
            Admin defaultAdmin = createDefaultAdmin();
            if (adminDAO.save(defaultAdmin)) {
                admin = adminDAO.findByUsername(DEFAULT_ADMIN_USERNAME);
            }
        }

        if (admin != null && PasswordUtil.verify(password, admin.getPassword())) {
            if (PasswordUtil.needsRehash(admin.getPassword())) {
                String upgradedHash = PasswordUtil.hash(password);
                if (adminDAO.updatePassword(admin.getId(), upgradedHash)) {
                    admin.setPassword(upgradedHash);
                }
            }
            this.currentAdmin = admin;
            SessionContext.setAdmin(admin);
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
        admin.setPassword(PasswordUtil.hash(DEFAULT_ADMIN_PASSWORD));
        admin.setFullName("System Administrator");
        admin.setEmail("admin@company.com");
        admin.setPhone("0123456789");
        return admin;
    }

    public boolean updateProfile(Admin admin) {
        return adminDAO.update(admin);
    }

    public boolean changePassword(int adminId, String oldPassword, String newPassword) {
        if (oldPassword == null || newPassword == null || newPassword.length() < 6) {
            return false;
        }
        Admin admin = currentAdmin != null && currentAdmin.getId() == adminId
            ? currentAdmin
            : adminDAO.findById(adminId);

        if (admin != null && PasswordUtil.verify(oldPassword, admin.getPassword())) {
            String hashedNew = PasswordUtil.hash(newPassword);
            boolean updated = adminDAO.updatePassword(adminId, hashedNew);
            if (updated && currentAdmin != null && currentAdmin.getId() == adminId) {
                currentAdmin.setPassword(hashedNew);
            }
            return updated;
        }
        return false;
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }
}
