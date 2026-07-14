package com.emp.ui;

import com.emp.model.Admin;
import com.emp.service.AdminService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ProfileForm extends JFrame {
    private Admin admin;
    private AdminService adminService = new AdminService();

    private JTextField fullNameField, emailField, phoneField;
    private JPasswordField oldPasswordField, newPasswordField, confirmPasswordField;

    public ProfileForm(Admin admin) {
        this.admin = admin;
        setTitle("Employee Management - Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 680);
        setMinimumSize(new Dimension(520, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.SURFACE);

        initComponents();
        loadProfile();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel page = UITheme.page();
        page.add(UITheme.header("My Profile", "Manage your account details and password"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildProfileCard(), BorderLayout.NORTH);
        center.add(buildPasswordCard(), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        add(page, BorderLayout.CENTER);
    }

    private JPanel buildProfileCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UITheme.sectionLabel("Account Details"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(UITheme.formLabel("Username"), gbc);
        gbc.gridy = 1;
        JTextField usernameField = new JTextField(admin.getUsername());
        usernameField.setEditable(false);
        UITheme.styleField(usernameField);
        formPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        formPanel.add(UITheme.formLabel("Full Name"), gbc);
        gbc.gridy = 3;
        fullNameField = new JTextField(20);
        UITheme.styleField(fullNameField);
        formPanel.add(fullNameField, gbc);

        gbc.gridy = 4;
        formPanel.add(UITheme.formLabel("Email"), gbc);
        gbc.gridy = 5;
        emailField = new JTextField(20);
        UITheme.styleField(emailField);
        formPanel.add(emailField, gbc);

        gbc.gridy = 6;
        formPanel.add(UITheme.formLabel("Phone"), gbc);
        gbc.gridy = 7;
        phoneField = new JTextField(20);
        UITheme.styleField(phoneField);
        formPanel.add(phoneField, gbc);

        card.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton updateButton = UITheme.primaryButton("Update Profile");
        updateButton.addActionListener(e -> updateProfile());
        buttonPanel.add(updateButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildPasswordCard() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(UITheme.sectionLabel("Change Password"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(UITheme.formLabel("Old Password"), gbc);
        gbc.gridy = 1;
        oldPasswordField = new JPasswordField(20);
        UITheme.styleField(oldPasswordField);
        formPanel.add(oldPasswordField, gbc);

        gbc.gridy = 2;
        formPanel.add(UITheme.formLabel("New Password"), gbc);
        gbc.gridy = 3;
        newPasswordField = new JPasswordField(20);
        UITheme.styleField(newPasswordField);
        formPanel.add(newPasswordField, gbc);

        gbc.gridy = 4;
        formPanel.add(UITheme.formLabel("Confirm Password"), gbc);
        gbc.gridy = 5;
        confirmPasswordField = new JPasswordField(20);
        UITheme.styleField(confirmPasswordField);
        formPanel.add(confirmPasswordField, gbc);

        card.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton changePasswordButton = UITheme.primaryButton("Change Password");
        changePasswordButton.addActionListener(e -> changePassword());
        buttonPanel.add(changePasswordButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private void loadProfile() {
        fullNameField.setText(admin.getFullName());
        emailField.setText(admin.getEmail());
        phoneField.setText(admin.getPhone() != null ? admin.getPhone() : "");
    }

    private void updateProfile() {
        if (!ValidationUtil.validateEmail(emailField.getText())) {
            JOptionPane.showMessageDialog(this, "Valid Email is required", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        admin.setFullName(fullNameField.getText().trim());
        admin.setEmail(emailField.getText().trim());
        admin.setPhone(phoneField.getText().trim());

        if (adminService.updateProfile(admin)) {
            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile", "Error", JOptionPane.ERROR_MESSAGE);
        }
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
            JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            oldPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to change password. Check old password.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
