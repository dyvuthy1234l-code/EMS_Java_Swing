package com.emp.ui;

import com.emp.model.Employee;
import com.emp.service.AttendanceService;
import com.emp.service.DepartmentService;
import com.emp.service.EmployeeService;
import com.emp.service.LeaveRequestService;
import com.emp.service.PayrollService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class DashboardForm extends JFrame {
    private final EmployeeService employeeService = new EmployeeService();
    private final DepartmentService departmentService = new DepartmentService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final LeaveRequestService leaveRequestService = new LeaveRequestService();
    private final PayrollService payrollService = new PayrollService();

    private JLabel employeeCountLabel;
    private JLabel departmentCountLabel;
    private JLabel attendanceCountLabel;
    private JLabel pendingLeaveLabel;
    private JLabel payrollCountLabel;
    private DefaultTableModel recentEmployeeModel;

    public DashboardForm() {
        setTitle("Employee Management System - Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 680);
        initComponents();
        loadDashboardData();
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildSummaryPanel(), BorderLayout.NORTH);
        content.add(buildRecentEmployeesPanel(), BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UITheme.title("Dashboard"), BorderLayout.WEST);
        JButton refreshButton = UITheme.refreshButton();
        refreshButton.addActionListener(e -> refreshDashboard());
        header.add(refreshButton, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("System Overview"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setOpaque(false);

        employeeCountLabel = valueLabel();
        departmentCountLabel = valueLabel();
        attendanceCountLabel = valueLabel();
        pendingLeaveLabel = valueLabel();
        payrollCountLabel = valueLabel();

        cards.add(summaryCard("Employees", employeeCountLabel, new Color(225, 239, 254), new Color(24, 76, 120)));
        cards.add(summaryCard("Departments", departmentCountLabel, new Color(230, 245, 233), new Color(27, 94, 32)));
        cards.add(summaryCard("Attendance Today", attendanceCountLabel, new Color(254, 243, 199), new Color(143, 89, 2)));
        cards.add(summaryCard("Pending Leave", pendingLeaveLabel, new Color(243, 232, 255), new Color(74, 20, 140)));
        cards.add(summaryCard("Payroll Records", payrollCountLabel, new Color(254, 231, 235), new Color(136, 14, 79)));

        panel.add(cards, BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryCard(String title, JLabel valueLabel, Color background, Color valueColor) {
        JPanel card = new UITheme.RoundedPanel(10, background, UITheme.BORDER);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        valueLabel.setForeground(valueColor);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.NORMAL_FONT);
        titleLabel.setForeground(UITheme.TEXT);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel valueLabel() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return label;
    }

    private JPanel buildRecentEmployeesPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Recent Employees"), BorderLayout.NORTH);

        recentEmployeeModel = new DefaultTableModel(
            new String[]{"Name", "Gender", "Phone", "Email", "Department", "Position", "Salary"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(recentEmployeeModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadDashboardData() {
        List<Employee> employees = employeeService.getAllEmployees();

        employeeCountLabel.setText(String.valueOf(employees.size()));
        departmentCountLabel.setText(String.valueOf(departmentService.getAllDepartments().size()));
        attendanceCountLabel.setText(String.valueOf(attendanceService.countTodayAttendance()));
        pendingLeaveLabel.setText(String.valueOf(leaveRequestService.countPendingLeaveRequests()));
        payrollCountLabel.setText(String.valueOf(payrollService.getAllPayroll().size()));

        recentEmployeeModel.setRowCount(0);
        int limit = Math.min(8, employees.size());
        for (int i = 0; i < limit; i++) {
            Employee employee = employees.get(i);
            recentEmployeeModel.addRow(new Object[]{
                employee.getFullName(),
                employee.getGender(),
                employee.getPhone(),
                employee.getEmail(),
                employee.getDepartmentName(),
                employee.getPositionName(),
                formatSalary(employee.getSalary())
            });
        }
    }

    public void refreshDashboard() {
        try {
            loadDashboardData();
        } catch (RuntimeException ex) {
            UITheme.showError(this, "Unable to refresh dashboard data. Please check the database connection.");
        }
    }

    private String formatSalary(BigDecimal salary) {
        return salary == null ? "" : salary.toPlainString();
    }
}
