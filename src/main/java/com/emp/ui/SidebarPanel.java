package com.emp.ui;

import com.emp.config.DatabaseConnection;
import com.emp.model.Admin;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    private static final String[][] MENU_ITEMS = {
            { "dashboard", "Dashboard" },
            { "employees", "Employees" },
            { "departments", "Departments" },
            { "positions", "Positions" },
            { "attendance", "Attendance" },
            { "leave", "Leave Requests" },
            { "payroll", "Salary" },
            { "reports", "Reports" }
    };

    private final Map<String, JButton> buttons = new LinkedHashMap<>();

    public SidebarPanel(Admin admin, Consumer<String> navigator, Runnable logoutAction) {
        setLayout(new BorderLayout());
        // បានបង្កើនទំហំទទឹងពី 220 ទៅ 250 ដើម្បីកុំឲ្យដាច់អក្សរ (ឧទាហរណ៍៖ Leave
        // Requests)
        setPreferredSize(new Dimension(250, 0));
        setBackground(UITheme.PRIMARY);
        setBorder(new EmptyBorder(22, 16, 22, 16));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel logo = UITheme.circularLogo("/img/school_logo-removebg-preview.png", 72);

        if (logo != null) {
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);

            Box logoRow = Box.createHorizontalBox();
            logoRow.add(Box.createHorizontalGlue());
            logoRow.add(logo);
            logoRow.add(Box.createHorizontalGlue());

            content.add(logoRow);
            content.add(Box.createVerticalStrut(14));
        }

        JLabel title = new JLabel("EMS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel user = new JLabel(admin.getFullName());
        user.setFont(UITheme.NORMAL_FONT);
        user.setForeground(new Color(225, 233, 244));
        user.setAlignmentX(Component.CENTER_ALIGNMENT);
        user.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel modeBadge = new JLabel("DB: " + DatabaseConnection.getModeLabel());
        modeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        modeBadge.setForeground(new Color(167, 243, 208));
        modeBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        modeBadge.setHorizontalAlignment(SwingConstants.CENTER);

        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(user);
        content.add(Box.createVerticalStrut(4));
        content.add(modeBadge);
        content.add(Box.createVerticalStrut(22));

        for (String[] item : MENU_ITEMS) {
            JButton button = createMenuButton(item[1]);
            String key = item[0];
            button.addActionListener(e -> {
                setActive(key);
                navigator.accept(key);
            });
            buttons.put(key, button);
            content.add(button);
            content.add(Box.createVerticalStrut(8));
        }

        add(content, BorderLayout.NORTH);

        JButton settingsButton = createMenuButton("Settings");
        settingsButton.addActionListener(e -> {
            setActive("settings");
            navigator.accept("settings");
        });
        buttons.put("settings", settingsButton);

        JButton logoutButton = createMenuButton("Logout");
        logoutButton.addActionListener(e -> logoutAction.run());
        buttons.put("logout", logoutButton);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(settingsButton);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(logoutButton);
        add(bottom, BorderLayout.SOUTH);

        setActive("dashboard");
    }

    public void setActive(String key) {
        for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            JButton button = entry.getValue();
            button.setBackground(active ? UITheme.SECONDARY : UITheme.PRIMARY);
            button.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(active ? Color.WHITE : new Color(255, 255, 255, 70), 1, true),
                    new EmptyBorder(9, 14, 9, 14)));
        }
    }

    /**
     * Custom-painted menu button.
     */
    private JButton createMenuButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        // កំណត់ឲ្យប៊ូតុងរត់មកនៅចំកណ្តាល Panel (ដោះស្រាយបញ្ហាអក្សររេឆ្វេងស្តាំ)
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setFont(UITheme.BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 255, 255, 70), 1, true),
                new EmptyBorder(9, 14, 9, 14)));
        button.setContentAreaFilled(false);
        button.setBorderPainted(true);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }
}
