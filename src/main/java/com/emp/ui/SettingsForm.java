package com.emp.ui;

import com.emp.model.Admin;
import com.emp.service.AdminService;

import javax.swing.*;
import java.awt.*;

public class SettingsForm extends JFrame {
    private final Admin admin;
    private final AdminService adminService = new AdminService();

    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    public SettingsForm(Admin admin) {
        this.admin = admin;
        setTitle("Employee Management - Settings");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 520);
        initComponents();
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Settings"), BorderLayout.NORTH);

        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Change Password"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        oldPasswordField = new JPasswordField();
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        UITheme.styleField(oldPasswordField);
        UITheme.styleField(newPasswordField);
        UITheme.styleField(confirmPasswordField);

        addField(form, "Old Password", oldPasswordField, 0);
        addField(form, "New Password", newPasswordField, 1);
        addField(form, "Confirm Password", confirmPasswordField, 2);

        panel.add(form, BorderLayout.CENTER);

        JButton updateButton = UITheme.updateButton();
        JButton clearButton = UITheme.clearButton();
        updateButton.setText("Update");
        updateButton.addActionListener(e -> changePassword());
        clearButton.addActionListener(e -> clearForm());
        panel.add(UITheme.buttonRow(updateButton, clearButton), BorderLayout.SOUTH);

        page.add(panel, BorderLayout.NORTH);
        setContentPane(page);
    }

    private void addField(JPanel form, String label, JComponent field, int row) {
        form.add(UITheme.label(label), UITheme.gbc(0, row));
        form.add(field, UITheme.gbc(1, row));
    }

    private void changePassword() {
        String oldPassword = new String(oldPasswordField.getPassword());
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All password fields are required", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (adminService.changePassword(admin.getId(), oldPassword, newPassword)) {
            JOptionPane.showMessageDialog(this, "Password changed successfully");
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Old password is incorrect", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        oldPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }
}
