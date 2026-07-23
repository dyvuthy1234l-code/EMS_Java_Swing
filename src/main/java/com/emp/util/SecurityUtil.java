package com.emp.util;

import com.emp.model.Role;
import javax.swing.JOptionPane;

public class SecurityUtil {
    public static boolean hasAdminAccess() {
        return SessionContext.getCurrentRole() == Role.ADMIN;
    }

    public static void requireAdmin() {
        if (!hasAdminAccess()) {
            JOptionPane.showMessageDialog(null, "Access Denied: You do not have permission to perform this action.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            throw new AccessDeniedException("Access Denied: Admin permission required.");
        }
    }
}
