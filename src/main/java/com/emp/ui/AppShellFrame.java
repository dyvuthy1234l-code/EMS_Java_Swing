package com.emp.ui;

import com.emp.model.Admin;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class AppShellFrame extends JFrame {
    private final Admin admin;
    private final JPanel cards = new JPanel(new CardLayout());
    private final CardLayout cardLayout = (CardLayout) cards.getLayout();
    private final Map<String, JPanel> loadedCards = new HashMap<>();
    private final SidebarPanel sidebar;
    private EmployeeForm employeeForm;
    private DashboardForm dashboardForm;

    public AppShellFrame(Admin admin) {
        this.admin = admin;
        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        sidebar = new SidebarPanel(admin, this::showModule, this::logout);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(sidebar, BorderLayout.WEST);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);

        showModule("dashboard");
    }

    private void showModule(String key) {
        sidebar.setActive(key);
        if (!loadedCards.containsKey(key)) {
            loadedCards.put(key, createCard(key));
            cards.add(loadedCards.get(key), key);
        }
        if ("employees".equals(key) && employeeForm != null) {
            employeeForm.refreshData();
        }
        if ("dashboard".equals(key) && dashboardForm != null) {
            dashboardForm.refreshDashboard();
        }
        cardLayout.show(cards, key);
    }

    private JPanel createCard(String key) {
        JFrame frame;
        switch (key) {
            case "employees":
                employeeForm = new EmployeeForm();
                frame = employeeForm;
                break;
            case "departments":
                frame = new DepartmentForm();
                break;
            case "positions":
                frame = new PositionForm();
                break;
            case "attendance":
                frame = new AttendanceForm();
                break;
            case "leave":
                frame = new LeaveForm();
                break;
            case "payroll":
                frame = new PayrollForm();
                break;
            case "reports":
                frame = new ReportsForm();
                break;
            case "settings":
                frame = new SettingsForm(admin);
                break;
            case "dashboard":
            default:
                dashboardForm = new DashboardForm();
                frame = dashboardForm;
                break;
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BACKGROUND);
        wrapper.add(frame.getContentPane(), BorderLayout.CENTER);
        frame.dispose();
        return wrapper;
    }

    private void logout() {
        com.emp.util.SessionContext.clear();
        dispose();
        new LoginForm().setVisible(true);
    }
}
