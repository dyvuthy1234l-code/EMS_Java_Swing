package com.emp.ui;

import com.emp.model.Attendance;
import com.emp.model.Employee;
import com.emp.model.LeaveRequest;
import com.emp.model.Payroll;
import com.emp.service.AttendanceService;
import com.emp.service.EmployeeService;
import com.emp.service.LeaveRequestService;
import com.emp.service.PayrollService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeePortalFrame extends JFrame {
    private final Employee employee;
    private final AttendanceService attendanceService = new AttendanceService();
    private final PayrollService payrollService = new PayrollService();
    private final EmployeeService employeeService = new EmployeeService();
    private final LeaveRequestService leaveRequestService = new LeaveRequestService();

    private final JPanel cards = new JPanel(new CardLayout());
    private final CardLayout cardLayout = (CardLayout) cards.getLayout();
    private final Map<String, JPanel> loadedCards = new HashMap<>();
    private EmployeeSidebarPanel sidebar;

    private JPasswordField oldPasswordField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    private DefaultTableModel leaveTableModel;
    private JComboBox<String> leaveTypeCombo;
    private JTextField leaveStartField;
    private JTextField leaveEndField;
    private JTextField leaveReasonField;
    private DefaultTableModel attendanceTableModel;

    public EmployeePortalFrame(Employee employee) {
        this.employee = employee;
        setTitle("Employee Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        initComponents();

        this.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowGainedFocus(java.awt.event.WindowEvent e) {
                if (SwingUtilities.isEventDispatchThread()) {
                    refreshCurrentModule();
                } else {
                    SwingUtilities.invokeLater(() -> refreshCurrentModule());
                }
            }
        });
    }

    private void refreshCurrentModule() {
        loadMyAttendance();
        loadLeaveRequests();
        if (loadedCards.containsKey("salary")) {
            // Salary is loaded once when tab opens, we should rebuild or reload it if needed.
            // Currently Salary doesn't have a reload method, it populates on build.
            // It's simpler to just clear and re-add in showModule, but here let's at least reload the others.
        }
    }

    private void initComponents() {
        sidebar = new EmployeeSidebarPanel(employee, this::showModule, this::logout);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(sidebar, BorderLayout.WEST);
        root.add(cards, BorderLayout.CENTER);
        setContentPane(root);

        showModule("info");
    }

    private void showModule(String key) {
        sidebar.setActive(key);
        if (!loadedCards.containsKey(key)) {
            JPanel card = createCard(key);
            loadedCards.put(key, card);
            cards.add(card, key);
        } else {
            // Refresh data when switching to existing card
            if (key.equals("attendance")) loadMyAttendance();
            if (key.equals("leave")) loadLeaveRequests();
            if (key.equals("salary")) {
                // To easily refresh salary, we rebuild it
                JPanel newCard = buildSalaryPanel();
                cards.remove(loadedCards.get(key));
                loadedCards.put(key, newCard);
                cards.add(newCard, key);
            }
        }
        cardLayout.show(cards, key);
    }

    private JPanel createCard(String key) {
        switch (key) {
            case "attendance":
                return buildAttendancePanel();
            case "salary":
                return buildSalaryPanel();
            case "leave":
                return buildLeavePanel();
            case "password":
                return buildPasswordPanel();
            case "info":
            default:
                return buildInformationPanel();
        }
    }

    private JPanel buildInformationPanel() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("My Information"), BorderLayout.NORTH);

        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Profile"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addReadOnlyField(form, "Username", employee.getEmployeeCode(), 0, 0);
        addReadOnlyField(form, "Full Name", employee.getFullName(), 2, 0);
        addReadOnlyField(form, "Gender", employee.getGender(), 0, 1);
        addReadOnlyField(form, "Phone", employee.getPhone(), 2, 1);
        addReadOnlyField(form, "Email", employee.getEmail(), 0, 2);
        addReadOnlyField(form, "Department", employee.getDepartmentName(), 2, 2);
        addReadOnlyField(form, "Position", employee.getPositionName(), 0, 3);
        addReadOnlyField(form, "Salary", employee.getSalary() == null ? "" : employee.getSalary().toPlainString(), 2, 3);
        addReadOnlyField(form, "Hire Date", employee.getHireDate() == null ? "" : employee.getHireDate().toString(), 0, 4);
        addReadOnlyField(form, "Status", employee.getStatus(), 2, 4);

        panel.add(form, BorderLayout.NORTH);
        page.add(panel, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildAttendancePanel() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("My Attendance"), BorderLayout.NORTH);

        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Attendance History"), BorderLayout.NORTH);

        attendanceTableModel = new DefaultTableModel(new String[]{"Date", "Check In", "Check Out", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(attendanceTableModel);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(120); // Date
            table.getColumnModel().getColumn(1).setPreferredWidth(100); // Check In
            table.getColumnModel().getColumn(2).setPreferredWidth(100); // Check Out
            table.getColumnModel().getColumn(3).setPreferredWidth(150); // Status
        }

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);

        JButton refreshButton = UITheme.refreshButton();
        refreshButton.addActionListener(e -> loadMyAttendance());
        panel.add(UITheme.buttonRow(refreshButton), BorderLayout.SOUTH);
        loadMyAttendance();
        page.add(panel, BorderLayout.CENTER);
        return page;
    }

    private void loadMyAttendance() {
        if (attendanceTableModel == null) {
            return;
        }
        attendanceTableModel.setRowCount(0);
        List<Attendance> records = attendanceService.getAttendanceByEmployee(employee.getId());
        for (Attendance record : records) {
            attendanceTableModel.addRow(new Object[]{
                record.getAttendanceDate(),
                record.getCheckIn(),
                record.getCheckOut(),
                record.getStatus()
            });
        }
    }

    private JPanel buildSalaryPanel() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("My Salary"), BorderLayout.NORTH);

        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Payroll History"), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Basic Salary", "Bonus", "Deduction", "Net Salary", "Payment Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Payroll> payrolls = payrollService.getAllPayroll();
        for (Payroll payroll : payrolls) {
            if (payroll.getEmployeeId() == employee.getId()) {
                model.addRow(new Object[]{
                    payroll.getBasicSalary(),
                    payroll.getBonus(),
                    payroll.getDeduction(),
                    payroll.getNetSalary(),
                    payroll.getPaymentDate()
                });
            }
        }

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(100); // Basic Salary
            table.getColumnModel().getColumn(1).setPreferredWidth(100); // Bonus
            table.getColumnModel().getColumn(2).setPreferredWidth(100); // Deduction
            table.getColumnModel().getColumn(3).setPreferredWidth(100); // Net Salary
            table.getColumnModel().getColumn(4).setPreferredWidth(120); // Payment Date
        }

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        page.add(panel, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildLeavePanel() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("My Leave"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(buildLeaveRequestForm(), BorderLayout.NORTH);
        center.add(buildLeaveHistoryTable(), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildLeaveRequestForm() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Request Leave"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        leaveTypeCombo = new JComboBox<>(new String[]{"Annual Leave", "Sick Leave", "Personal Leave", "Maternity Leave", "Other"});
        UITheme.styleCombo(leaveTypeCombo);
        form.add(UITheme.label("Leave Type"), UITheme.gbc(0, 0));
        form.add(leaveTypeCombo, UITheme.gbc(1, 0));

        leaveStartField = new JTextField(LocalDate.now().toString());
        UITheme.styleField(leaveStartField);
        form.add(UITheme.label("Start Date"), UITheme.gbc(2, 0));
        form.add(leaveStartField, UITheme.gbc(3, 0));

        leaveEndField = new JTextField();
        UITheme.styleField(leaveEndField);
        form.add(UITheme.label("End Date"), UITheme.gbc(0, 1));
        form.add(leaveEndField, UITheme.gbc(1, 1));

        leaveReasonField = new JTextField();
        UITheme.styleField(leaveReasonField);
        form.add(UITheme.label("Reason"), UITheme.gbc(2, 1));
        form.add(leaveReasonField, UITheme.gbc(3, 1));

        panel.add(form, BorderLayout.CENTER);

        JButton submitButton = UITheme.button("Submit Request", UITheme.PRIMARY);
        submitButton.addActionListener(e -> submitLeaveRequest());
        panel.add(UITheme.buttonRow(submitButton), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildLeaveHistoryTable() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("My Leave Requests"), BorderLayout.NORTH);

        leaveTableModel = new DefaultTableModel(
            new String[]{"Leave Type", "Start Date", "End Date", "Reason", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(leaveTableModel);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(120); // Type
            table.getColumnModel().getColumn(1).setPreferredWidth(100); // Start
            table.getColumnModel().getColumn(2).setPreferredWidth(100); // End
            table.getColumnModel().getColumn(3).setPreferredWidth(250); // Reason
            table.getColumnModel().getColumn(4).setPreferredWidth(100); // Status
        }

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);

        loadLeaveRequests();
        return panel;
    }

    private void loadLeaveRequests() {
        if (leaveTableModel == null) {
            return;
        }
        leaveTableModel.setRowCount(0);
        List<LeaveRequest> leaves = leaveRequestService.getAllLeaveRequests();
        for (LeaveRequest leave : leaves) {
            if (leave.getEmployeeId() == employee.getId()) {
                leaveTableModel.addRow(new Object[]{
                    leave.getLeaveType(),
                    leave.getStartDate(),
                    leave.getEndDate(),
                    leave.getReason(),
                    leave.getStatus()
                });
            }
        }
    }

    private void submitLeaveRequest() {
        String startText = leaveStartField.getText().trim();
        String endText = leaveEndField.getText().trim();
        String reason = leaveReasonField.getText().trim();

        if (!ValidationUtil.validateDate(startText)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Start Date (YYYY-MM-DD)", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!ValidationUtil.validateDate(endText)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid End Date (YYYY-MM-DD)", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate startDate = LocalDate.parse(startText);
        LocalDate endDate = LocalDate.parse(endText);
        
        if (startDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Start Date cannot be in the past", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (endDate.isBefore(startDate)) {
            JOptionPane.showMessageDialog(this, "End Date cannot be before Start Date", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setEmployeeId(employee.getId());
        leaveRequest.setLeaveType((String) leaveTypeCombo.getSelectedItem());
        leaveRequest.setStartDate(startDate);
        leaveRequest.setEndDate(endDate);
        leaveRequest.setReason(reason);
        leaveRequest.setStatus("PENDING");

        if (leaveRequestService.saveLeaveRequest(leaveRequest)) {
            JOptionPane.showMessageDialog(this, "Leave request submitted successfully");
            leaveReasonField.setText("");
            leaveEndField.setText("");
            leaveStartField.setText(LocalDate.now().toString());
            leaveTypeCombo.setSelectedIndex(0);
            loadLeaveRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to submit leave request", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildPasswordPanel() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Change Password"), BorderLayout.NORTH);

        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Update Your Password"), BorderLayout.NORTH);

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

        JButton updateButton = UITheme.updateButton();
        updateButton.addActionListener(e -> changePassword());
        JButton clearButton = UITheme.clearButton();
        clearButton.addActionListener(e -> clearPasswordForm());

        panel.add(form, BorderLayout.NORTH);
        panel.add(UITheme.buttonRow(updateButton, clearButton), BorderLayout.CENTER);
        page.add(panel, BorderLayout.CENTER);
        return page;
    }

    private void addReadOnlyField(JPanel form, String label, String value, int x, int y) {
        JTextField field = new JTextField(value == null ? "" : value);
        field.setEditable(false);
        UITheme.styleField(field);
        form.add(UITheme.label(label), UITheme.gbc(x, y));
        form.add(field, UITheme.gbc(x + 1, y));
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
        if (employeeService.changeEmployeePassword(employee.getId(), oldPassword, newPassword)) {
            JOptionPane.showMessageDialog(this, "Password changed successfully");
            clearPasswordForm();
        } else {
            JOptionPane.showMessageDialog(this, "Old password is incorrect", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearPasswordForm() {
        oldPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }

    private void logout() {
        com.emp.util.SessionContext.clear();
        dispose();
        new LoginForm().setVisible(true);
    }
}
