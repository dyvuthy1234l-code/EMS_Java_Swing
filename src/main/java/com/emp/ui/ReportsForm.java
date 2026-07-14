package com.emp.ui;

import com.emp.model.Attendance;
import com.emp.model.Employee;
import com.emp.model.Payroll;
import com.emp.service.AttendanceService;
import com.emp.service.EmployeeService;
import com.emp.service.PayrollService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ReportsForm extends JFrame {
    private final EmployeeService employeeService = new EmployeeService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final PayrollService payrollService = new PayrollService();

    public ReportsForm() {
        setTitle("Employee Management - Reports");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(980, 680);
        initComponents();
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.header("Reports", "Review employee, attendance and salary summaries"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Employees", employeeReport());
        tabs.addTab("Attendance", attendanceReport());
        tabs.addTab("Salary", salaryReport());

        page.add(tabs, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel employeeReport() {
        JPanel panel = UITheme.panel();
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Code", "Name", "Department", "Position", "Phone", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Employee employee : employeeService.getAllEmployees()) {
            model.addRow(new Object[]{
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getDepartmentName(),
                employee.getPositionName(),
                employee.getPhone(),
                employee.getStatus()
            });
        }

        panel.add(UITheme.scrollableTable(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel attendanceReport() {
        JPanel panel = UITheme.panel();
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee", "Date", "Check In", "Check Out", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Attendance attendance : attendanceService.getAllAttendance()) {
            model.addRow(new Object[]{
                attendance.getEmployeeName(),
                attendance.getAttendanceDate(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getStatus()
            });
        }

        panel.add(UITheme.scrollableTable(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel salaryReport() {
        JPanel panel = UITheme.panel();
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee", "Basic Salary", "Bonus", "Deduction", "Net Salary", "Payment Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        BigDecimal total = BigDecimal.ZERO;
        List<Payroll> payrolls = payrollService.getAllPayroll();
        for (Payroll payroll : payrolls) {
            total = total.add(payroll.getNetSalary() == null ? BigDecimal.ZERO : payroll.getNetSalary());
            model.addRow(new Object[]{
                payroll.getEmployeeName(),
                payroll.getBasicSalary(),
                payroll.getBonus(),
                payroll.getDeduction(),
                payroll.getNetSalary(),
                payroll.getPaymentDate()
            });
        }

        panel.add(UITheme.section("Total Net Salary: " + total.toPlainString()), BorderLayout.NORTH);
        panel.add(UITheme.scrollableTable(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }
}
