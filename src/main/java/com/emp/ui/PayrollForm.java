package com.emp.ui;

import com.emp.model.Employee;
import com.emp.model.Payroll;
import com.emp.service.EmployeeService;
import com.emp.service.PayrollService;
import com.emp.util.ValidationUtil;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PayrollForm extends JFrame {
    private final PayrollService payrollService = new PayrollService();
    private final EmployeeService employeeService = new EmployeeService();

    private JComboBox<Employee> employeeCombo;
    private JTextField positionField;
    private JTextField basicSalaryField;
    private JTextField bonusField;
    private JTextField deductionField;
    private JTextField netSalaryField;
    private JTextField paymentDateField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> monthFilterCombo;
    private JComboBox<String> yearFilterCombo;
    private int selectedPayrollId;
    private LocalDate selectedPaymentDate;

    public PayrollForm() {
        setTitle("Employee Management - Salary");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 580));
        initComponents();
        loadEmployees();
        loadPayroll(payrollService.getAllPayroll());
        
        PayrollService.addChangeListener(() -> {
            SwingUtilities.invokeLater(this::refreshPayroll);
        });
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Salary"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildFormPanel(), BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Salary Details"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        employeeCombo = new JComboBox<>();
        employeeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                           boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Employee employee) {
                    setText(employee.getId() + " - " + employee.getFullName());
                } else {
                    setText("");
                }
                return this;
            }
        });
        UITheme.styleCombo(employeeCombo);

        positionField = textField();
        positionField.setEditable(false);
        basicSalaryField = textField();
        basicSalaryField.setEditable(false);
        bonusField = textField();
        bonusField.setText("0");
        deductionField = textField();
        deductionField.setText("0");
        netSalaryField = textField();
        netSalaryField.setEditable(false);
        paymentDateField = textField();
        paymentDateField.setText(LocalDate.now().toString());

        employeeCombo.addActionListener(e -> updateSalaryFromSelectedEmployee());
        
        javax.swing.event.DocumentListener docListener = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { autoCalculateNetSalary(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { autoCalculateNetSalary(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { autoCalculateNetSalary(); }
        };
        basicSalaryField.getDocument().addDocumentListener(docListener);
        bonusField.getDocument().addDocumentListener(docListener);
        deductionField.getDocument().addDocumentListener(docListener);

        addField(fields, "Employee", employeeCombo, 0, 0);
        addField(fields, "Position", positionField, 2, 0);
        addField(fields, "Basic Salary", basicSalaryField, 0, 1);
        addField(fields, "Bonus", bonusField, 2, 1);
        addField(fields, "Deduction", deductionField, 0, 2);
        addField(fields, "Net Salary", netSalaryField, 2, 2);
        addField(fields, "Payment Date", paymentDateField, 0, 3);
        panel.add(fields, BorderLayout.CENTER);

        JButton addButton = UITheme.addButton();
        JButton updateButton = UITheme.updateButton();
        // JButton deleteButton = UITheme.deleteButton();
        // deleteButton.setEnabled(false);
        // deleteButton.setToolTipText("Payroll history cannot be deleted");
        JButton clearButton = UITheme.clearButton();
        JButton exportButton = UITheme.primaryButton("Export to Excel");
        JButton generateAllButton = UITheme.successButton("Generate All");
        JButton refreshButton = UITheme.refreshButton();

        addButton.addActionListener(e -> addPayroll());
        updateButton.addActionListener(e -> updatePayroll());
        generateAllButton.addActionListener(e -> generateAllPayroll());
        clearButton.addActionListener(e -> clearForm());
        exportButton.addActionListener(e -> exportPayrollToExcel());
        refreshButton.addActionListener(e -> searchPayroll());

        panel.add(UITheme.buttonRow(addButton, updateButton, generateAllButton, clearButton, exportButton, refreshButton), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UITheme.panel();

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchPayroll());
        searchField.addActionListener(e -> searchPayroll());
        UITheme.installLiveSearch(searchField, this::searchPayroll);

        monthFilterCombo = new JComboBox<>(new String[]{
            "All Months", "January", "February", "March", "April", "May", "June", 
            "July", "August", "September", "October", "November", "December"
        });
        
        int currentYear = LocalDate.now().getYear();
        yearFilterCombo = new JComboBox<>(new String[]{
            "All Years", String.valueOf(currentYear - 1), String.valueOf(currentYear), String.valueOf(currentYear + 1)
        });
        
        monthFilterCombo.setSelectedIndex(0); // All Months
        yearFilterCombo.setSelectedIndex(2);  // Current Year
        
        monthFilterCombo.addActionListener(e -> searchPayroll());
        yearFilterCombo.addActionListener(e -> searchPayroll());

        JPanel filterPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(UITheme.label("Month:"));
        filterPanel.add(monthFilterCombo);
        filterPanel.add(UITheme.label("Year:"));
        filterPanel.add(yearFilterCombo);
        filterPanel.add(UITheme.searchBar(searchField, searchButton));

        panel.add(UITheme.listHeader("Salary History", filterPanel), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
            "Payroll ID", "Employee ID", "Employee Name", "Department", "Position",
            "Basic Salary", "Bonus", "Deduction", "Net Salary", "Payment Date"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 1) return Integer.class;
                return String.class;
            }
        };
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(70);
            table.getColumnModel().getColumn(1).setPreferredWidth(80);
            table.getColumnModel().getColumn(2).setPreferredWidth(130);
            table.getColumnModel().getColumn(3).setPreferredWidth(100);
            table.getColumnModel().getColumn(4).setPreferredWidth(100);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                selectedPayrollId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                selectEmployeeById(Integer.parseInt(tableModel.getValueAt(row, 1).toString()));
                basicSalaryField.setText(valueAt(row, 5));
                bonusField.setText(valueAt(row, 6));
                deductionField.setText(valueAt(row, 7));
                netSalaryField.setText(valueAt(row, 8));
                paymentDateField.setText(valueAt(row, 9));
                selectedPaymentDate = parseDateOrNull(valueAt(row, 9));
            }
        });

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return panel;
    }

    private JTextField textField() {
        JTextField field = new JTextField();
        UITheme.styleField(field);
        return field;
    }

    private void addField(JPanel panel, String label, JComponent field, int x, int y) {
        panel.add(UITheme.label(label), UITheme.gbc(x, y));
        panel.add(field, UITheme.gbc(x + 1, y));
    }

    private void loadEmployees() {
        int selectedId = selectedEmployeeId();
        employeeCombo.removeAllItems();
        for (Employee employee : employeeService.getAllEmployees()) {
            employeeCombo.addItem(employee);
        }
        if (selectedId > 0) {
            selectEmployeeById(selectedId);
        }
        updateSalaryFromSelectedEmployee();
    }

    private void loadPayroll(List<Payroll> payrolls) {
        table.clearSelection();
        tableModel.setRowCount(0);
        for (Payroll payroll : payrolls) {
            tableModel.addRow(new Object[]{
                payroll.getId(),
                payroll.getEmployeeId(),
                value(payroll.getEmployeeName()),
                value(payroll.getDepartmentName()),
                value(payroll.getPositionName()),
                money(payroll.getBasicSalary()),
                money(payroll.getBonus()),
                money(payroll.getDeduction()),
                money(payroll.getNetSalary()),
                payroll.getPaymentDate()
            });
        }
    }

    private void refreshPayroll() {
        try {
            loadEmployees();
            loadPayroll(payrollService.getAllPayroll());
        } catch (RuntimeException ex) {
            UITheme.showError(this, "Unable to refresh payroll data. Please check the database connection.");
        }
    }

    private void addPayroll() {
        Payroll payroll = buildPayroll(false);
        if (payroll == null) return;

        if (payrollService.savePayroll(payroll)) {
            loadPayroll(payrollService.getAllPayroll());
            clearForm();
            UITheme.showSuccess(this, "Payroll record added successfully");
        } else {
            UITheme.showError(this, "Failed to add payroll record");
        }
    }

    private void updatePayroll() {
        if (selectedPayrollId == 0) {
            UITheme.showError(this, "Please select a payroll record to update");
            return;
        }
        Payroll payroll = buildPayroll(true);
        if (payroll == null) return;

        if (payrollService.updatePayroll(payroll)) {
            loadPayroll(payrollService.getAllPayroll());
            clearForm();
            UITheme.showSuccess(this, "Payroll record updated successfully");
        } else {
            UITheme.showError(this, "Failed to update payroll record");
        }
    }

    /** Intentionally blocked: payroll is an append-only history. */
    private void deletePayroll() {
        UITheme.showError(this, "Payroll history cannot be deleted. Add a new monthly record instead.");
    }

    private void searchPayroll() {
        String lower = searchField.getText().trim().toLowerCase();
        int selectedMonthIndex = monthFilterCombo.getSelectedIndex();
        String selectedYearStr = (String) yearFilterCombo.getSelectedItem();
        boolean filterMonth = selectedMonthIndex > 0;
        boolean filterYear = yearFilterCombo.getSelectedIndex() > 0;
        int selectedYear = filterYear ? Integer.parseInt(selectedYearStr) : 0;

        table.clearSelection();
        tableModel.setRowCount(0);
        for (Payroll payroll : payrollService.getAllPayroll()) {
            if (filterMonth && payroll.getPaymentDate().getMonthValue() != selectedMonthIndex) {
                continue;
            }
            if (filterYear && payroll.getPaymentDate().getYear() != selectedYear) {
                continue;
            }

            String rowText = (payroll.getEmployeeId() + " " + value(payroll.getEmployeeName()) + " "
                + value(payroll.getDepartmentName()) + " " + value(payroll.getPositionName()) + " "
                + money(payroll.getBasicSalary()) + " " + money(payroll.getNetSalary()) + " "
                + payroll.getPaymentDate()).toLowerCase();

            if (lower.isEmpty() || rowText.contains(lower)) {
                tableModel.addRow(new Object[]{
                    payroll.getId(), payroll.getEmployeeId(), value(payroll.getEmployeeName()),
                    value(payroll.getDepartmentName()), value(payroll.getPositionName()),
                    money(payroll.getBasicSalary()), money(payroll.getBonus()), money(payroll.getDeduction()),
                    money(payroll.getNetSalary()), payroll.getPaymentDate()
                });
            }
        }
    }

    private void generateAllPayroll() {
        int selectedMonthIndex = monthFilterCombo.getSelectedIndex();
        String selectedYearStr = (String) yearFilterCombo.getSelectedItem();
        
        if (selectedMonthIndex == 0 || yearFilterCombo.getSelectedIndex() == 0) {
            UITheme.showError(this, "Please select a specific Month and Year from the filters to generate payroll.");
            return;
        }
        
        int year = Integer.parseInt(selectedYearStr);
        int generatedCount = payrollService.generatePayrollForMonth(selectedMonthIndex, year, employeeService.getAllEmployees());
        
        if (generatedCount > 0) {
            UITheme.showSuccess(this, "Successfully generated " + generatedCount + " payroll records for " + monthFilterCombo.getSelectedItem() + " " + year + ".");
            searchPayroll();
        } else {
            JOptionPane.showMessageDialog(this, "No new payroll records needed. All active employees already have a record for this month.", "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Payroll buildPayroll(boolean updating) {
        if (!validateForm()) return null;
        try {
            Employee employee = (Employee) employeeCombo.getSelectedItem();
            BigDecimal basic = employee.getSalary();
            BigDecimal bonus = amount(bonusField);
            BigDecimal deduction = amount(deductionField);
            BigDecimal net = payrollService.calculateNetSalary(basic, bonus, deduction, BigDecimal.ZERO);
            netSalaryField.setText(net.toPlainString());

            Payroll payroll = new Payroll();
            if (updating) payroll.setId(selectedPayrollId);
            payroll.setEmployeeId(employee.getId());
            payroll.setBasicSalary(basic);
            payroll.setBonus(bonus);
            payroll.setDeduction(deduction);
            payroll.setTax(BigDecimal.ZERO);
            payroll.setNetSalary(net);
            payroll.setPaymentDate(LocalDate.parse(paymentDateField.getText().trim()));
            return payroll;
        } catch (DateTimeParseException ex) {
            UITheme.showError(this, "Payment Date must use YYYY-MM-DD format");
        } catch (RuntimeException ex) {
            UITheme.showError(this, "Please check payroll details: " + ex.getMessage());
        }
        return null;
    }

    private boolean validateForm() {
        if (!(employeeCombo.getSelectedItem() instanceof Employee employee)) {
            UITheme.showError(this, "Employee is required");
            return false;
        }
        if (employee.getSalary() == null || employee.getSalary().signum() < 0) {
            UITheme.showError(this, "The selected employee does not have a valid basic salary");
            return false;
        }
        if (!validAmount(bonusField) || !validAmount(deductionField)) {
            UITheme.showError(this, "Bonus and Deduction must be valid non-negative amounts");
            return false;
        }
        try {
            LocalDate.parse(paymentDateField.getText().trim());
        } catch (Exception ex) {
            UITheme.showError(this, "Payment Date must use YYYY-MM-DD format");
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedPayrollId = 0;
        selectedPaymentDate = null;
        if (employeeCombo.getItemCount() > 0) employeeCombo.setSelectedIndex(0);
        positionField.setText("");
        basicSalaryField.setText("");
        bonusField.setText("0");
        deductionField.setText("0");
        netSalaryField.setText("");
        paymentDateField.setText(LocalDate.now().toString());
        table.clearSelection();
        searchField.setText("");
        loadPayroll(payrollService.getAllPayroll());
        updateSalaryFromSelectedEmployee();
        employeeCombo.requestFocusInWindow();
    }

    private void updateSalaryFromSelectedEmployee() {
        Employee employee = (Employee) employeeCombo.getSelectedItem();
        if (employee != null) {
            positionField.setText(employee.getPositionName() != null ? employee.getPositionName() : "");
            basicSalaryField.setText(employee.getSalary() != null ? employee.getSalary().toPlainString() : "0");
            autoCalculateNetSalary();
        } else {
            positionField.setText("");
            basicSalaryField.setText("0");
            netSalaryField.setText("0");
        }
    }

    private void autoCalculateNetSalary() {
        try {
            BigDecimal basic = amount(basicSalaryField);
            BigDecimal bonus = amount(bonusField);
            BigDecimal deduction = amount(deductionField);
            BigDecimal net = payrollService.calculateNetSalary(basic, bonus, deduction, BigDecimal.ZERO);
            netSalaryField.setText(net.toPlainString());
        } catch (Exception ex) {
            // Ignore parse errors while typing
        }
    }

    private int selectedEmployeeId() {
        Employee employee = (Employee) employeeCombo.getSelectedItem();
        return employee == null ? 0 : employee.getId();
    }

    private void selectEmployeeById(int employeeId) {
        for (int i = 0; i < employeeCombo.getItemCount(); i++) {
            Employee employee = employeeCombo.getItemAt(i);
            if (employee != null && employee.getId() == employeeId) {
                employeeCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private boolean validAmount(JTextField field) {
        try {
            return amount(field).signum() >= 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private BigDecimal amount(JTextField field) {
        String text = field.getText().trim();
        return new BigDecimal(text.isEmpty() ? "0" : text);
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private String money(BigDecimal amount) {
        return amount == null ? "0.00" : amount.toPlainString();
    }

    private String valueAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private LocalDate parseDateOrNull(String text) {
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            return null;
        }
    }

    private void exportPayrollToExcel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Payroll History");
        chooser.setSelectedFile(new File("payroll-history.xlsx"));
        chooser.setFileFilter(new FileNameExtensionFilter("Excel Workbook (*.xlsx)", "xlsx"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new File(file.getParentFile(), file.getName() + ".xlsx");
        }

        try (Workbook workbook = new XSSFWorkbook(); FileOutputStream output = new FileOutputStream(file)) {
            Sheet sheet = workbook.createSheet("Payroll History");
            Row header = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int column = 0; column < tableModel.getColumnCount(); column++) {
                Cell cell = header.createCell(column);
                cell.setCellValue(tableModel.getColumnName(column));
                cell.setCellStyle(headerStyle);
            }
            for (int rowIndex = 0; rowIndex < tableModel.getRowCount(); rowIndex++) {
                Row row = sheet.createRow(rowIndex + 1);
                for (int column = 0; column < tableModel.getColumnCount(); column++) {
                    Object value = tableModel.getValueAt(rowIndex, column);
                    row.createCell(column).setCellValue(value == null ? "" : value.toString());
                }
            }
            for (int column = 0; column < tableModel.getColumnCount(); column++) {
                sheet.autoSizeColumn(column);
            }
            workbook.write(output);
            UITheme.showSuccess(this, "Payroll exported successfully to " + file.getName());
        } catch (IOException ex) {
            UITheme.showError(this, "Unable to export payroll: " + ex.getMessage());
        }
    }
}
