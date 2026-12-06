package com.emp.util;

import com.emp.model.Role;
import javax.swing.JOptionPane;
import java.awt.GraphicsEnvironment;

public class SecurityUtil {
    private static volatile boolean showDialogs = true;

    public static void setShowDialogs(boolean enabled) {
        showDialogs = enabled;
    }

    public static boolean hasAdminAccess() {
        return SessionContext.getCurrentRole() == Role.ADMIN;
    }

    public static void requireAdmin() {
        if (!hasAdminAccess()) {
            if (showDialogs && !GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(
                    null,
                    "Access Denied: You do not have permission to perform this action.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
                );
            }
            throw new AccessDeniedException("Access Denied: Admin permission required.");
        }
    }
}
