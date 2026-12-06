package com.emp.ui;

import com.emp.model.Attendance;
import com.emp.model.Employee;
import com.emp.model.Payroll;
import com.emp.service.AttendanceService;
import com.emp.service.EmployeeService;
import com.emp.service.PayrollService;
import com.emp.util.CsvExportUtil;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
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
        page.add(UITheme.header("Reports & Exports", "Review employee, attendance, and payroll summaries with 1-click CSV export"), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Employees", employeeReport());
        tabs.addTab("Attendance", attendanceReport());
        tabs.addTab("Salary", salaryReport());

        page.add(tabs, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel reportToolbar(String summaryText, DefaultTableModel model, String defaultPrefix) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        bar.add(UITheme.section(summaryText), BorderLayout.WEST);

        JButton exportBtn = UITheme.button("Export CSV", UITheme.PRIMARY);
        exportBtn.addActionListener(e -> exportCsv(model, defaultPrefix));
        bar.add(exportBtn, BorderLayout.EAST);
        return bar;
    }

    private void exportCsv(DefaultTableModel model, String prefix) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report as CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Spreadsheet (*.csv)", "csv"));
        chooser.setSelectedFile(new java.io.File(prefix + "-" + LocalDate.now() + ".csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        if (!target.toString().toLowerCase().endsWith(".csv")) {
            target = Path.of(target + ".csv");
        }
        try {
            CsvExportUtil.exportTableModel(model, target);
            JOptionPane.showMessageDialog(
                this,
                "Exported " + model.getRowCount() + " rows to:\n" + target,
                "CSV Export Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Failed to export CSV: " + ex.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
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

        List<Employee> list = employeeService.getAllEmployees();
        for (Employee employee : list) {
            model.addRow(new Object[]{
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getDepartmentName(),
                employee.getPositionName(),
                employee.getPhone(),
                employee.getStatus()
            });
        }

        panel.add(reportToolbar("Total Employees: " + list.size(), model, "ems-employees"), BorderLayout.NORTH);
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

        List<Attendance> list = attendanceService.getAllAttendance();
        for (Attendance attendance : list) {
            model.addRow(new Object[]{
                attendance.getEmployeeName(),
                attendance.getAttendanceDate(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getStatus()
            });
        }

        panel.add(reportToolbar("Attendance Records: " + list.size(), model, "ems-attendance"), BorderLayout.NORTH);
        panel.add(UITheme.scrollableTable(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel salaryReport() {
        JPanel panel = UITheme.panel();
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Employee", "Basic Salary", "Bonus", "Deduction", "Tax", "Net Salary", "Payment Date"}, 0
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
                payroll.getTax(),
                payroll.getNetSalary(),
                payroll.getPaymentDate()
            });
        }

        panel.add(reportToolbar("Total Net Salary: $" + total.toPlainString(), model, "ems-payroll"), BorderLayout.NORTH);
        panel.add(UITheme.scrollableTable(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }
}
