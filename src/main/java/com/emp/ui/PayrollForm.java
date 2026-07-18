package com.emp.ui;

import com.emp.model.Employee;
import com.emp.model.Payroll;
import com.emp.service.EmployeeService;
import com.emp.service.PayrollService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PayrollForm extends JFrame {
    private final PayrollService payrollService = new PayrollService();
    private final EmployeeService employeeService = new EmployeeService();

    private JComboBox<String> employeeCombo;
    private JTextField basicSalaryField;
    private JTextField bonusField;
    private JTextField deductionField;
    private JTextField netSalaryField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private int selectedPayrollId;
    private LocalDate selectedPaymentDate;

    public PayrollForm() {
        setTitle("Employee Management - Salary");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(820, 540));
        initComponents();
        loadEmployees();
        loadPayroll(payrollService.getAllPayroll());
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
        UITheme.styleCombo(employeeCombo);
        basicSalaryField = textField();
        bonusField = textField();
        bonusField.setText("0");
        deductionField = textField();
        deductionField.setText("0");
        netSalaryField = textField();
        netSalaryField.setEditable(false);

        addField(fields, "Employee", employeeCombo, 0, 0);
        addField(fields, "Basic Salary", basicSalaryField, 2, 0);
        addField(fields, "Bonus", bonusField, 0, 1);
        addField(fields, "Deduction", deductionField, 2, 1);
        addField(fields, "Net Salary", netSalaryField, 0, 2);
        panel.add(fields, BorderLayout.CENTER);

        JButton addButton = UITheme.addButton();
        JButton updateButton = UITheme.updateButton();
        JButton deleteButton = UITheme.deleteButton();
        JButton clearButton = UITheme.clearButton();
        JButton refreshButton = UITheme.refreshButton();

        addButton.addActionListener(e -> addPayroll());
        updateButton.addActionListener(e -> updatePayroll());
        deleteButton.addActionListener(e -> deletePayroll());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadPayroll(payrollService.getAllPayroll()));

        panel.add(UITheme.buttonRow(addButton, updateButton, deleteButton, clearButton, refreshButton), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UITheme.panel();

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchPayroll());
        searchField.addActionListener(e -> searchPayroll());

        panel.add(UITheme.listHeader("Salary List", UITheme.searchBar(searchField, searchButton)), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Employee", "Basic Salary", "Bonus", "Deduction", "Net Salary", "Payment Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                selectedPayrollId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                selectEmployee(tableModel.getValueAt(row, 1).toString());
                basicSalaryField.setText(tableModel.getValueAt(row, 2).toString());
                bonusField.setText(tableModel.getValueAt(row, 3).toString());
                deductionField.setText(tableModel.getValueAt(row, 4).toString());
                netSalaryField.setText(tableModel.getValueAt(row, 5).toString());
                selectedPaymentDate = LocalDate.parse(tableModel.getValueAt(row, 6).toString());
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
        employeeCombo.removeAllItems();
        for (Employee employee : employeeService.getAllEmployees()) {
            employeeCombo.addItem(employee.getId() + " - " + employee.getFullName());
        }
    }

    private void loadPayroll(List<Payroll> payrolls) {
        tableModel.setRowCount(0);
        for (Payroll payroll : payrolls) {
            tableModel.addRow(new Object[]{
                payroll.getId(),
                payroll.getEmployeeName(),
                payroll.getBasicSalary(),
                payroll.getBonus(),
                payroll.getDeduction(),
                payroll.getNetSalary(),
                payroll.getPaymentDate()
            });
        }
    }

    private void addPayroll() {
        Payroll payroll = buildPayroll(false);
        if (payroll == null) return;

        if (payrollService.savePayroll(payroll)) {
            JOptionPane.showMessageDialog(this, "Salary added successfully");
            loadPayroll(payrollService.getAllPayroll());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add salary", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePayroll() {
        if (selectedPayrollId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a salary record to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Payroll payroll = buildPayroll(true);
        if (payroll == null) return;

        if (payrollService.updatePayroll(payroll)) {
            JOptionPane.showMessageDialog(this, "Salary updated successfully");
            loadPayroll(payrollService.getAllPayroll());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update salary", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePayroll() {
        if (selectedPayrollId == 0) {
            JOptionPane.showMessageDialog(this, "Please select a salary record to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected salary record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && payrollService.deletePayroll(selectedPayrollId)) {
            JOptionPane.showMessageDialog(this, "Salary deleted successfully");
            loadPayroll(payrollService.getAllPayroll());
            clearForm();
        }
    }

    private void searchPayroll() {
        String lower = searchField.getText().trim().toLowerCase();
        if (lower.isEmpty()) {
            loadPayroll(payrollService.getAllPayroll());
            return;
        }
        tableModel.setRowCount(0);
        for (Payroll payroll : payrollService.getAllPayroll()) {
            if (payroll.getEmployeeName() != null && payroll.getEmployeeName().toLowerCase().contains(lower)) {
                tableModel.addRow(new Object[]{
                    payroll.getId(),
                    payroll.getEmployeeName(),
                    payroll.getBasicSalary(),
                    payroll.getBonus(),
                    payroll.getDeduction(),
                    payroll.getNetSalary(),
                    payroll.getPaymentDate()
                });
            }
        }
    }

    private Payroll buildPayroll(boolean updating) {
        if (!validateForm()) return null;
        try {
            BigDecimal basic = amount(basicSalaryField);
            BigDecimal bonus = amount(bonusField);
            BigDecimal deduction = amount(deductionField);
            BigDecimal net = payrollService.calculateNetSalary(basic, bonus, deduction, BigDecimal.ZERO);
            netSalaryField.setText(net.toString());

            Payroll payroll = new Payroll();
            if (updating) {
                payroll.setId(selectedPayrollId);
            }
            payroll.setEmployeeId(comboId(employeeCombo));
            payroll.setBasicSalary(basic);
            payroll.setBonus(bonus);
            payroll.setDeduction(deduction);
            payroll.setTax(BigDecimal.ZERO);
            payroll.setNetSalary(net);
            payroll.setPaymentDate(updating && selectedPaymentDate != null ? selectedPaymentDate : LocalDate.now());
            return payroll;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please check salary details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private boolean validateForm() {
        if (employeeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Employee is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.validateSalary(basicSalaryField.getText())) {
            JOptionPane.showMessageDialog(this, "Valid Basic Salary is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedPayrollId = 0;
        selectedPaymentDate = null;
        if (employeeCombo.getItemCount() > 0) employeeCombo.setSelectedIndex(0);
        basicSalaryField.setText("");
        bonusField.setText("0");
        deductionField.setText("0");
        netSalaryField.setText("");
        table.clearSelection();
        searchField.setText("");
        loadPayroll(payrollService.getAllPayroll());
    }

    private BigDecimal amount(JTextField field) {
        String text = field.getText().trim();
        return new BigDecimal(text.isEmpty() ? "0" : text);
    }

    private int comboId(JComboBox<String> combo) {
        String value = (String) combo.getSelectedItem();
        return value == null || value.isEmpty() ? 0 : Integer.parseInt(value.split(" - ")[0]);
    }

    private void selectEmployee(String name) {
        for (int i = 0; i < employeeCombo.getItemCount(); i++) {
            if (employeeCombo.getItemAt(i).contains(name)) {
                employeeCombo.setSelectedIndex(i);
                return;
            }
        }
    }
}
