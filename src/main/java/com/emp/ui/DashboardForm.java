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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
        setLocationRelativeTo(null);

        initComponents();
        loadDashboardData();

        Runnable refreshTask = () -> SwingUtilities.invokeLater(this::refreshDashboard);
        EmployeeService.addEmployeeChangeListener(refreshTask);
        DepartmentService.addChangeListener(refreshTask);
        AttendanceService.addChangeListener(refreshTask);
        LeaveRequestService.addChangeListener(refreshTask);
        PayrollService.addChangeListener(refreshTask);
    }

    private void initComponents() {

        JPanel page = UITheme.page();
        page.add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 15));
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

        JPanel cards = new JPanel(new GridLayout(1, 5, 20, 0));
        cards.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        cards.setOpaque(false);

        employeeCountLabel = createValueLabel();
        departmentCountLabel = createValueLabel();
        attendanceCountLabel = createValueLabel();
        pendingLeaveLabel = createValueLabel();
        payrollCountLabel = createValueLabel();

        cards.add(createCard(
                "Employees",
                employeeCountLabel,
                new Color(225, 239, 254),
                new Color(25, 90, 170)));

        cards.add(createCard(
                "Departments",
                departmentCountLabel,
                new Color(230, 245, 233),
                new Color(0, 128, 0)));

        cards.add(createCard(
                "Attendance Today",
                attendanceCountLabel,
                new Color(255, 245, 200),
                new Color(200, 120, 0)));

        cards.add(createCard(
                "Pending Leave",
                pendingLeaveLabel,
                new Color(240, 225, 255),
                new Color(120, 40, 180)));

        cards.add(createCard(
                "Payroll Records",
                payrollCountLabel,
                new Color(255, 230, 235),
                new Color(180, 20, 90)));

        panel.add(cards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCard(String title,
            JLabel valueLabel,
            Color bg,
            Color valueColor) {

        JPanel card = new UITheme.RoundedPanel(10, bg, UITheme.BORDER);

        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.NORMAL_FONT);
        titleLabel.setForeground(UITheme.TEXT);

        valueLabel.setForeground(valueColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 24));

        return label;
    }

    private JPanel buildRecentEmployeesPanel() {

        JPanel panel = UITheme.panel();

        panel.add(UITheme.section("Recent Employees"), BorderLayout.NORTH);

        recentEmployeeModel = new DefaultTableModel(
                new String[] {
                        "Name",
                        "Gender",
                        "Phone",
                        "Email",
                        "Department",
                        "Position",
                        "Salary"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(recentEmployeeModel);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);

        JScrollPane scrollPane = UITheme.scrollableTable(table);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Load Dashboard Data
     */
    private void loadDashboardData() {

        int employeeCount = employeeService.countAllEmployees();
        employeeCountLabel.setText(String.valueOf(employeeCount));
        
        departmentCountLabel.setText(String.valueOf(departmentService.countAllDepartments()));
        attendanceCountLabel.setText(String.valueOf(attendanceService.countTodayAttendance()));
        pendingLeaveLabel.setText(String.valueOf(leaveRequestService.countPendingLeaveRequests()));
        payrollCountLabel.setText(String.valueOf(payrollService.countAllPayrolls()));

        recentEmployeeModel.setRowCount(0);

        List<Employee> recentEmployees = employeeService.getRecentEmployees(10);
        // Show recent Employees
        for (Employee emp : recentEmployees) {

            recentEmployeeModel.addRow(new Object[] {
                    emp.getFullName(),
                    emp.getGender(),
                    emp.getPhone(),
                    emp.getEmail(),
                    emp.getDepartmentName(),
                    emp.getPositionName(),
                    formatSalary(emp.getSalary())
            });
        }
    }

    public void refreshDashboard() {

        try {

            loadDashboardData();

        } catch (Exception ex) {

            UITheme.showError(
                    this,
                    "Unable to load dashboard data.\n\n" + ex.getMessage());

            ex.printStackTrace();
        }
    }

    private String formatSalary(BigDecimal salary) {

        if (salary == null) {
            return "";
        }

        return salary.toPlainString();
    }
}
