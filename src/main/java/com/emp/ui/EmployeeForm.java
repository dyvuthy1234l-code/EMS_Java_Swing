package com.emp.ui;

import com.emp.model.Department;
import com.emp.model.Employee;
import com.emp.model.Position;
import com.emp.service.DepartmentService;
import com.emp.service.EmployeeService;
import com.emp.service.PositionService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EmployeeForm extends JFrame {
    private final EmployeeService employeeService = new EmployeeService();
    private final DepartmentService departmentService = new DepartmentService();
    private final PositionService positionService = new PositionService();

    private JTextField employeeIdField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField salaryField;
    private JComboBox<String> genderCombo;
    private JComboBox<String> departmentCombo;
    private JComboBox<String> positionCombo;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private int selectedEmployeeId;
    private Employee selectedEmployee;

    public EmployeeForm() {
        setTitle("Employee Management - Employees");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 620));
        initComponents();
        loadDepartments();
        loadPositions();
        loadEmployees(employeeService.getAllEmployees());
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Employees"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildFormPanel(), BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);

        setContentPane(page);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Employee Details"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        employeeIdField = textField();
        firstNameField = textField();
        lastNameField = textField();
        phoneField = textField();
        emailField = textField();
        salaryField = textField();
        genderCombo = combo(new String[]{"MALE", "FEMALE", "OTHER"});
        departmentCombo = combo(new String[]{});
        positionCombo = combo(new String[]{});

        // Reference data can be changed from the Departments/Positions
        // screens while this cached Employee form is still alive. Refresh
        // when either combo is used so newly-created records are available
        // without requiring the whole application to restart.
        FocusAdapter referenceDataFocusListener = new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                refreshReferenceData();
            }
        };
        departmentCombo.addFocusListener(referenceDataFocusListener);
        positionCombo.addFocusListener(referenceDataFocusListener);

        addField(fields, "Employee ID", employeeIdField, 0, 0);
        addField(fields, "First Name", firstNameField, 2, 0);
        addField(fields, "Last Name", lastNameField, 0, 1);
        addField(fields, "Gender", genderCombo, 2, 1);
        addField(fields, "Phone", phoneField, 0, 2);
        addField(fields, "Email", emailField, 2, 2);
        addField(fields, "Department", departmentCombo, 0, 3);
        addField(fields, "Position", positionCombo, 2, 3);
        addField(fields, "Salary", salaryField, 0, 4);

        panel.add(fields, BorderLayout.CENTER);

        JButton addButton = UITheme.addButton();
        JButton updateButton = UITheme.updateButton();
        JButton deleteButton = UITheme.deleteButton();
        JButton clearButton = UITheme.clearButton();
        JButton refreshButton = UITheme.refreshButton();

        addButton.addActionListener(e -> addEmployee());
        updateButton.addActionListener(e -> updateEmployee());
        deleteButton.addActionListener(e -> deleteEmployee());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> refreshData());

        panel.add(UITheme.buttonRow(addButton, updateButton, deleteButton, clearButton, refreshButton), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UITheme.panel();

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchEmployees());
        searchField.addActionListener(e -> searchEmployees());
        UITheme.installLiveSearch(searchField, this::searchEmployees);

        panel.add(UITheme.listHeader("Employee List", UITheme.searchBar(searchField, searchButton)), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[]{"ID", "Employee Code", "First Name", "Last Name", "Gender", "Phone", "Email", "Department", "Position", "Salary"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                loadSelectedEmployee(table.convertRowIndexToModel(table.getSelectedRow()));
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

    private JComboBox<String> combo(String[] values) {
        JComboBox<String> combo = new JComboBox<>(values);
        UITheme.styleCombo(combo);
        return combo;
    }

    private void addField(JPanel panel, String label, JComponent field, int x, int y) {
        panel.add(UITheme.label(label), UITheme.gbc(x, y));
        panel.add(field, UITheme.gbc(x + 1, y));
    }

    private void loadDepartments() {
        departmentCombo.removeAllItems();
        for (Department department : departmentService.getAllDepartments()) {
            departmentCombo.addItem(department.getId() + " - " + department.getDepartmentName());
        }
    }

    private void loadPositions() {
        positionCombo.removeAllItems();
        for (Position position : positionService.getAllPositions()) {
            positionCombo.addItem(position.getId() + " - " + position.getPositionName());
        }
    }

    /**
     * Reloads departments and positions after they are created or changed in
     * their own screens. The selected values are restored when they still
     * exist, so refreshing does not unexpectedly change an employee's data.
     */
    public void refreshData() {
        refreshReferenceData();
        loadEmployees(employeeService.getAllEmployees());
    }

    private void refreshReferenceData() {
        int departmentId = comboId(departmentCombo);
        int positionId = comboId(positionCombo);

        loadDepartments();
        loadPositions();

        if (departmentId > 0) {
            selectComboById(departmentCombo, departmentId);
        }
        if (positionId > 0) {
            selectComboById(positionCombo, positionId);
        }
    }

    private void loadEmployees(List<Employee> employees) {
        tableModel.setRowCount(0);
        for (Employee employee : employees) {
            tableModel.addRow(new Object[]{
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getGender(),
                employee.getPhone(),
                employee.getEmail(),
                employee.getDepartmentName(),
                employee.getPositionName(),
                employee.getSalary()
            });
        }
    }

    private void loadSelectedEmployee(int row) {
        selectedEmployeeId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        selectedEmployee = employeeService.getEmployeeById(selectedEmployeeId);
        if (selectedEmployee == null) {
            return;
        }
        employeeIdField.setText(selectedEmployee.getEmployeeCode());
        firstNameField.setText(selectedEmployee.getFirstName());
        lastNameField.setText(selectedEmployee.getLastName());
        genderCombo.setSelectedItem(selectedEmployee.getGender());
        phoneField.setText(value(selectedEmployee.getPhone()));
        emailField.setText(value(selectedEmployee.getEmail()));
        salaryField.setText(selectedEmployee.getSalary() != null ? selectedEmployee.getSalary().toString() : "");
        selectComboById(departmentCombo, selectedEmployee.getDepartmentId());
        selectComboById(positionCombo, selectedEmployee.getPositionId());
    }

    private void addEmployee() {
        Employee employee = buildEmployee(false);
        if (employee == null) return;

        if (employeeService.saveEmployee(employee)) {
            JOptionPane.showMessageDialog(this, "Employee added successfully");
            loadEmployees(employeeService.getAllEmployees());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add employee. Employee ID or email may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEmployee() {
        if (selectedEmployeeId == 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Employee employee = buildEmployee(true);
        if (employee == null) return;
        employee.setId(selectedEmployeeId);

        if (employeeService.updateEmployee(employee)) {
            JOptionPane.showMessageDialog(this, "Employee updated successfully");
            loadEmployees(employeeService.getAllEmployees());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update employee", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEmployee() {
        if (selectedEmployeeId == 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected employee?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && employeeService.deleteEmployee(selectedEmployeeId)) {
            JOptionPane.showMessageDialog(this, "Employee deleted successfully");
            loadEmployees(employeeService.getAllEmployees());
            clearForm();
        }
    }

    private void searchEmployees() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadEmployees(employeeService.getAllEmployees());
        } else {
            loadEmployees(employeeService.searchEmployees(keyword));
        }
    }

    private Employee buildEmployee(boolean updating) {
        if (!validateForm()) return null;

        try {
            Employee employee = new Employee();
            employee.setEmployeeCode(employeeIdField.getText().trim());
            employee.setFirstName(firstNameField.getText().trim());
            employee.setLastName(lastNameField.getText().trim());
            employee.setGender(genderCombo.getSelectedItem().toString());
            employee.setPhone(phoneField.getText().trim());
            employee.setEmail(emailField.getText().trim());
            employee.setDepartmentId(comboId(departmentCombo));
            employee.setPositionId(comboId(positionCombo));
            employee.setSalary(new BigDecimal(salaryField.getText().trim()));

            Employee source = updating && selectedEmployee != null ? selectedEmployee : null;
            employee.setDob(source != null && source.getDob() != null ? source.getDob() : LocalDate.now());
            employee.setHireDate(source != null && source.getHireDate() != null ? source.getHireDate() : LocalDate.now());
            employee.setStatus(source != null && source.getStatus() != null ? source.getStatus() : "ACTIVE");
            employee.setAddress(source != null ? source.getAddress() : "");
            employee.setPhoto(source != null ? source.getPhoto() : null);
            return employee;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please check employee details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private boolean validateForm() {
        if (!ValidationUtil.isNotEmpty(employeeIdField.getText())) {
            JOptionPane.showMessageDialog(this, "Employee ID is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isNotEmpty(firstNameField.getText())) {
            JOptionPane.showMessageDialog(this, "First Name is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isNotEmpty(lastNameField.getText())) {
            JOptionPane.showMessageDialog(this, "Last Name is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.validatePhone(phoneField.getText())) {
            JOptionPane.showMessageDialog(this, "Phone must be 10-15 digits or blank", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.validateEmail(emailField.getText())) {
            JOptionPane.showMessageDialog(this, "Valid Email is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (departmentCombo.getSelectedItem() == null || positionCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Department and Position are required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.validateSalary(salaryField.getText())) {
            JOptionPane.showMessageDialog(this, "Valid Salary is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        selectedEmployeeId = 0;
        selectedEmployee = null;
        employeeIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        salaryField.setText("");
        genderCombo.setSelectedIndex(0);
        if (departmentCombo.getItemCount() > 0) departmentCombo.setSelectedIndex(0);
        if (positionCombo.getItemCount() > 0) positionCombo.setSelectedIndex(0);
        table.clearSelection();
        searchField.setText("");
        loadEmployees(employeeService.getAllEmployees());
        employeeIdField.requestFocusInWindow();
    }

    private int comboId(JComboBox<String> combo) {
        String value = (String) combo.getSelectedItem();
        return value == null || value.isEmpty() ? 0 : Integer.parseInt(value.split(" - ")[0]);
    }

    private void selectComboById(JComboBox<String> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(id + " - ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private String value(String text) {
        return text == null ? "" : text;
    }
}
