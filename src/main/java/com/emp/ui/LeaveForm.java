package com.emp.ui;

import com.emp.model.LeaveRequest;
import com.emp.model.Employee;
import com.emp.service.LeaveRequestService;
import com.emp.service.EmployeeService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class LeaveForm extends JFrame {
    private LeaveRequestService leaveRequestService = new LeaveRequestService();
    private EmployeeService employeeService = new EmployeeService();

    private JTextField idField, startDateField, endDateField, reasonField;
    private JComboBox<String> employeeCombo, leaveTypeCombo, statusCombo;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public LeaveForm() {
        setTitle("Employee Management - Leave Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.SURFACE);

        initComponents();
        loadLeaveRequests();

        LeaveRequestService.addChangeListener(() -> {
            SwingUtilities.invokeLater(this::loadLeaveRequests);
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel page = UITheme.page();
        page.add(UITheme.header("Leave Management", "Review, approve and track leave requests"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        add(page, BorderLayout.CENTER);
    }

    private JPanel buildFormCard() {
        JPanel formCard = UITheme.card();
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(UITheme.sectionLabel("Leave Request"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(UITheme.formLabel("Leave ID"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(10);
        idField.setEditable(false);
        idField.setEnabled(false);
        UITheme.styleField(idField);
        formPanel.add(idField, gbc);

        gbc.gridx = 2;
        formPanel.add(UITheme.formLabel("Employee"), gbc);
        gbc.gridx = 3;
        employeeCombo = new JComboBox<>();
        UITheme.styleCombo(employeeCombo);
        loadEmployees();
        formPanel.add(employeeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(UITheme.formLabel("Leave Type"), gbc);
        gbc.gridx = 1;
        leaveTypeCombo = new JComboBox<>(new String[]{"Annual Leave", "Sick Leave", "Personal Leave", "Maternity Leave", "Other"});
        UITheme.styleCombo(leaveTypeCombo);
        formPanel.add(leaveTypeCombo, gbc);

        gbc.gridx = 2;
        formPanel.add(UITheme.formLabel("Status"), gbc);
        gbc.gridx = 3;
        statusCombo = new JComboBox<>(new String[]{"PENDING", "APPROVED", "REJECTED"});
        UITheme.styleCombo(statusCombo);
        formPanel.add(statusCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(UITheme.formLabel("Start Date"), gbc);
        gbc.gridx = 1;
        startDateField = new JTextField(15);
        startDateField.setText(LocalDate.now().toString());
        UITheme.styleField(startDateField);
        formPanel.add(startDateField, gbc);

        gbc.gridx = 2;
        formPanel.add(UITheme.formLabel("End Date"), gbc);
        gbc.gridx = 3;
        endDateField = new JTextField(15);
        UITheme.styleField(endDateField);
        formPanel.add(endDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(UITheme.formLabel("Reason"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        reasonField = new JTextField(20);
        UITheme.styleField(reasonField);
        formPanel.add(reasonField, gbc);
        gbc.gridwidth = 1;

        formCard.add(formPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton approveButton = UITheme.successButton("Approve");
        JButton rejectButton = UITheme.dangerButton("Reject");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.deleteButton();
        JButton clearButton = UITheme.neutralButton("Clear");
        JButton refreshButton = UITheme.refreshButton();

        approveButton.addActionListener(e -> approveLeave());
        rejectButton.addActionListener(e -> rejectLeave());
        updateButton.addActionListener(e -> updateLeave());
        deleteButton.addActionListener(e -> deleteLeave());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadLeaveRequests());

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        formCard.add(buttonPanel, BorderLayout.SOUTH);
        return formCard;
    }

    private JPanel buildTableCard() {
        JPanel tableCard = UITheme.card();
        tableCard.setLayout(new BorderLayout(0, 12));

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchLeave());
        searchField.addActionListener(e -> searchLeave());
        UITheme.installLiveSearch(searchField, this::searchLeave);

        tableCard.add(UITheme.listHeader("All Leave Requests", UITheme.searchBar(searchField, searchButton)), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Employee", "Leave Type", "Start Date", "End Date", "Reason", "Status"}, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !table.getSelectionModel().isSelectionEmpty()) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                loadLeaveToForm(row);
            }
        });

        tableCard.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return tableCard;
    }

    private void loadEmployees() {
        employeeCombo.removeAllItems();
        List<Employee> employees = employeeService.getAllEmployees();
        for (Employee emp : employees) {
            employeeCombo.addItem(emp.getId() + " - " + emp.getFullName());
        }
    }

    private void loadLeaveRequests() {
        tableModel.setRowCount(0);
        List<LeaveRequest> leaves = leaveRequestService.getAllLeaveRequests();
        for (LeaveRequest leave : leaves) {
            Object[] row = {
                leave.getId(),
                leave.getEmployeeName(),
                leave.getLeaveType(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void loadLeaveToForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        String empName = tableModel.getValueAt(row, 1).toString();
        for (int i = 0; i < employeeCombo.getItemCount(); i++) {
            if (employeeCombo.getItemAt(i).contains(empName)) {
                employeeCombo.setSelectedIndex(i);
                break;
            }
        }
        leaveTypeCombo.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        startDateField.setText(tableModel.getValueAt(row, 3).toString());
        endDateField.setText(tableModel.getValueAt(row, 4).toString());
        reasonField.setText(tableModel.getValueAt(row, 5) != null ? tableModel.getValueAt(row, 5).toString() : "");
        statusCombo.setSelectedItem(tableModel.getValueAt(row, 6).toString());
    }

    private void approveLeave() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a leave request to approve", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to approve this leave request?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (leaveRequestService.approveLeaveRequest(Integer.parseInt(idField.getText()))) {
                UITheme.showSuccess(this, "Leave request approved successfully!");
                loadLeaveRequests();
                clearForm();
            } else {
                UITheme.showError(this, "Failed to approve leave request");
            }
        }
    }

    private void rejectLeave() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a leave request to reject", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to reject this leave request?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (leaveRequestService.rejectLeaveRequest(Integer.parseInt(idField.getText()))) {
                UITheme.showSuccess(this, "Leave request rejected successfully!");
                loadLeaveRequests();
                clearForm();
            } else {
                UITheme.showError(this, "Failed to reject leave request");
            }
        }
    }

    private void updateLeave() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a leave request to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!validateForm()) return;

        LeaveRequest leave = new LeaveRequest();
        leave.setId(Integer.parseInt(idField.getText()));
        String empText = (String) employeeCombo.getSelectedItem();
        if (empText != null && !empText.isEmpty()) {
            leave.setEmployeeId(Integer.parseInt(empText.split(" - ")[0]));
        }
        leave.setLeaveType(leaveTypeCombo.getSelectedItem().toString());
        leave.setStartDate(LocalDate.parse(startDateField.getText().trim()));
        leave.setEndDate(LocalDate.parse(endDateField.getText().trim()));
        leave.setReason(reasonField.getText().trim());
        leave.setStatus(statusCombo.getSelectedItem().toString());

        if (leaveRequestService.updateLeaveRequest(leave)) {
            JOptionPane.showMessageDialog(this, "Leave request updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadLeaveRequests();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update leave request", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteLeave() {
        if (idField.getText().isEmpty()) {
            UITheme.showError(this, "Please select a leave request to delete");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this leave request?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (leaveRequestService.deleteLeaveRequest(Integer.parseInt(idField.getText()))) {
            loadLeaveRequests();
            clearForm();
            UITheme.showSuccess(this, "Leave request deleted successfully");
        } else {
            UITheme.showError(this, "Failed to delete leave request");
        }
    }

    private void searchLeave() {
        String lower = searchField.getText().trim().toLowerCase();
        if (lower.isEmpty()) {
            loadLeaveRequests();
            return;
        }
        tableModel.setRowCount(0);
        for (LeaveRequest leave : leaveRequestService.getAllLeaveRequests()) {
            String rowText = (leave.getEmployeeName() + " " + leave.getLeaveType() + " " + leave.getStatus()).toLowerCase();
            if (rowText.contains(lower)) {
                tableModel.addRow(new Object[]{
                    leave.getId(),
                    leave.getEmployeeName(),
                    leave.getLeaveType(),
                    leave.getStartDate(),
                    leave.getEndDate(),
                    leave.getReason(),
                    leave.getStatus()
                });
            }
        }
    }

    private void clearForm() {
        idField.setText("");
        if (employeeCombo.getItemCount() > 0) employeeCombo.setSelectedIndex(0);
        leaveTypeCombo.setSelectedIndex(0);
        startDateField.setText(LocalDate.now().toString());
        endDateField.setText("");
        reasonField.setText("");
        statusCombo.setSelectedIndex(0);
        searchField.setText("");
        table.clearSelection();
        loadLeaveRequests();
        employeeCombo.requestFocusInWindow();
    }

    private boolean validateForm() {
        if (employeeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Employee is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isNotEmpty(startDateField.getText())) {
            JOptionPane.showMessageDialog(this, "Start Date is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isNotEmpty(endDateField.getText())) {
            JOptionPane.showMessageDialog(this, "End Date is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            LocalDate start = LocalDate.parse(startDateField.getText().trim());
            LocalDate end = LocalDate.parse(endDateField.getText().trim());
            if (end.isBefore(start)) {
                JOptionPane.showMessageDialog(this, "End Date cannot be before Start Date", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Dates must use YYYY-MM-DD format", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
