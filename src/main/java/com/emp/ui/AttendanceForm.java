package com.emp.ui;

import com.emp.model.Attendance;
import com.emp.model.Employee;
import com.emp.service.AttendanceService;
import com.emp.service.EmployeeService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AttendanceForm extends JFrame {
    private final AttendanceService attendanceService = new AttendanceService();
    private final EmployeeService employeeService = new EmployeeService();
    private final Runnable employeeChangeListener = this::refreshAfterEmployeeChange;

    private JTextField idField;
    private JTextField dateField;
    private JTextField checkInField;
    private JTextField checkOutField;
    private JComboBox<Employee> employeeCombo;
    private JComboBox<String> statusCombo;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField dateFilterField;
    private JComboBox<String> monthFilterCombo;

    public AttendanceForm() {
        setTitle("Employee Management - Attendance");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(820, 540));
        initComponents();
        EmployeeService.addEmployeeChangeListener(employeeChangeListener);
        loadEmployees();
        refreshAttendance();
        AttendanceService.addChangeListener(() -> {
            SwingUtilities.invokeLater(this::refreshAttendance);
        });
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Attendance"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildFormPanel(), BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Attendance Details"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        idField = new JTextField();
        idField.setEditable(false);
        UITheme.styleField(idField);
        employeeCombo = new JComboBox<>();
        employeeCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                           boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Employee employee) {
                    setText(employee.getId() + " - " + employee.getEmployeeCode() + " - " + employee.getFullName());
                } else {
                    setText("");
                }
                return this;
            }
        });
        UITheme.styleCombo(employeeCombo);
        dateField = new JTextField(LocalDate.now().toString());
        UITheme.styleField(dateField);
        checkInField = new JTextField();
        UITheme.styleField(checkInField);
        checkOutField = new JTextField();
        UITheme.styleField(checkOutField);
        statusCombo = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LATE", "HALF_DAY"});
        UITheme.styleCombo(statusCombo);

        addField(fields, "Attendance ID", idField, 0, 0);
        addField(fields, "Employee", employeeCombo, 2, 0);
        addField(fields, "Date", dateField, 0, 1);
        addField(fields, "Status", statusCombo, 2, 1);
        addField(fields, "Check In (HH:mm)", checkInField, 0, 2);
        addField(fields, "Check Out (HH:mm)", checkOutField, 2, 2);
        panel.add(fields, BorderLayout.CENTER);

        JButton checkInButton = UITheme.successButton("Check In");
        JButton checkOutButton = UITheme.primaryButton("Check Out");
        JButton updateButton = UITheme.updateButton();
        JButton deleteButton = UITheme.deleteButton();
        JButton clearButton = UITheme.clearButton();
        JButton refreshButton = UITheme.refreshButton();

        checkInButton.addActionListener(e -> checkInSelectedEmployee());
        checkOutButton.addActionListener(e -> checkOutSelectedEmployee());
        updateButton.addActionListener(e -> updateAttendance());
        deleteButton.addActionListener(e -> deleteAttendance());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> searchAttendance());

        panel.add(UITheme.buttonRow(checkInButton, checkOutButton, updateButton, deleteButton, clearButton, refreshButton), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UITheme.panel();

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchAttendance());
        searchField.addActionListener(e -> searchAttendance());
        UITheme.installLiveSearch(searchField, this::searchAttendance);

        dateFilterField = new JTextField(LocalDate.now().toString());
        dateFilterField.setPreferredSize(new Dimension(100, 30));
        UITheme.installLiveSearch(dateFilterField, this::searchAttendance);

        monthFilterCombo = new JComboBox<>(new String[]{
            "All Months", "January", "February", "March", "April", "May", "June", 
            "July", "August", "September", "October", "November", "December"
        });
        monthFilterCombo.addActionListener(e -> searchAttendance());

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(UITheme.label("Date:"));
        filterPanel.add(dateFilterField);
        filterPanel.add(UITheme.label("Month:"));
        filterPanel.add(monthFilterCombo);
        filterPanel.add(UITheme.searchBar(searchField, searchButton));

        panel.add(UITheme.listHeader("Attendance List", filterPanel), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{
            "Attendance ID", "Employee Code", "Employee Name", "Attendance Date",
            "Check In", "Check Out", "Working Hours", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };
        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);

        // Adjust column widths
        if (table.getColumnModel().getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID
            table.getColumnModel().getColumn(1).setPreferredWidth(100); // Code
            table.getColumnModel().getColumn(2).setPreferredWidth(160); // Name
            table.getColumnModel().getColumn(3).setPreferredWidth(100); // Date
            table.getColumnModel().getColumn(4).setPreferredWidth(80);  // Check In
            table.getColumnModel().getColumn(5).setPreferredWidth(80);  // Check Out
            table.getColumnModel().getColumn(6).setPreferredWidth(100); // Working Hours
            table.getColumnModel().getColumn(7).setPreferredWidth(100); // Status
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                idField.setText(tableModel.getValueAt(row, 0).toString());
                selectEmployee(tableModel.getValueAt(row, 1).toString());
                dateField.setText(tableModel.getValueAt(row, 3).toString());
                checkInField.setText(valueAt(row, 4));
                checkOutField.setText(valueAt(row, 5));
                statusCombo.setSelectedItem(tableModel.getValueAt(row, 7).toString());
            }
        });

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, String label, JComponent field, int x, int y) {
        GridBagConstraints gbcLabel = UITheme.gbc(x, y);
        gbcLabel.insets = new Insets(8, 16, 8, 8);
        panel.add(UITheme.label(label), gbcLabel);

        GridBagConstraints gbcField = UITheme.gbc(x + 1, y);
        gbcField.insets = new Insets(8, 0, 8, 16);
        gbcField.weightx = 1.0;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbcField);
    }

    private void loadEmployees() {
        employeeCombo.removeAllItems();
        for (Employee employee : employeeService.getAllEmployees()) {
            employeeCombo.addItem(employee);
        }
    }

    private void loadAttendance(List<Attendance> records) {
        table.clearSelection();
        tableModel.setRowCount(0);
        for (Attendance attendance : records) {
            addAttendanceRow(attendance);
        }
    }



    private void updateAttendance() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an attendance record to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Attendance attendance = buildAttendance(true);
        if (attendance == null) return;

        if (attendanceService.updateAttendance(attendance)) {
            JOptionPane.showMessageDialog(this, "Attendance updated successfully");
            refreshAttendance();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update attendance", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAttendance() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select an attendance record to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected attendance record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && attendanceService.deleteAttendance(Integer.parseInt(idField.getText()))) {
            UITheme.showSuccess(this, "Attendance deleted successfully");
            refreshAttendance();
            clearForm();
        } else if (confirm == JOptionPane.YES_OPTION) {
            UITheme.showError(this, "Failed to delete attendance record");
        }
    }

    private void searchAttendance() {
        String searchLower = searchField.getText().trim().toLowerCase();
        String dateFilter = dateFilterField.getText().trim();
        int monthIndex = monthFilterCombo.getSelectedIndex(); // 0 = All, 1 = Jan, 2 = Feb...

        table.clearSelection();
        tableModel.setRowCount(0);
        for (Attendance attendance : attendanceService.getAllAttendance()) {
            boolean matchSearch = searchLower.isEmpty();
            if (!matchSearch) {
                String rowText = (attendance.getEmployeeCode() + " " + attendance.getEmployeeName() + " "
                    + attendance.getAttendanceDate() + " " + attendance.getStatus()).toLowerCase();
                matchSearch = rowText.contains(searchLower);
            }

            boolean matchDate = dateFilter.isEmpty() || attendance.getAttendanceDate().toString().equals(dateFilter);
            boolean matchMonth = monthIndex == 0 || attendance.getAttendanceDate().getMonthValue() == monthIndex;

            if (matchSearch && matchDate && matchMonth) {
                addAttendanceRow(attendance);
            }
        }
    }

    private void addAttendanceRow(Attendance attendance) {
        tableModel.addRow(new Object[]{
            attendance.getId(),
            attendance.getEmployeeCode(),
            attendance.getEmployeeName(),
            attendance.getAttendanceDate(),
            attendance.getCheckIn(),
            attendance.getCheckOut(),
            attendance.getWorkingHours().toPlainString(),
            attendance.getStatus()
        });
    }

    private Attendance buildAttendance(boolean updating) {
        if (!validateForm()) return null;
        try {
            Attendance attendance = new Attendance();
            if (updating) {
                attendance.setId(Integer.parseInt(idField.getText()));
            }
            attendance.setEmployeeId(comboId(employeeCombo));
            attendance.setAttendanceDate(LocalDate.parse(dateField.getText().trim()));
            attendance.setCheckIn(parseTime(checkInField.getText()));
            attendance.setCheckOut(parseTime(checkOutField.getText()));
            attendance.setStatus(statusCombo.getSelectedItem().toString());
            return attendance;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please check attendance details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private boolean validateForm() {
        if (employeeCombo.getSelectedItem() == null || comboId(employeeCombo) <= 0) {
            JOptionPane.showMessageDialog(this, "Employee is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!ValidationUtil.isNotEmpty(dateField.getText())) {
            JOptionPane.showMessageDialog(this, "Date is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            LocalDate.parse(dateField.getText().trim());
            LocalTime checkIn = parseTime(checkInField.getText());
            LocalTime checkOut = parseTime(checkOutField.getText());
            if (checkOut != null && checkIn == null) {
                JOptionPane.showMessageDialog(this, "Check In is required before Check Out", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (checkIn != null && checkOut != null && checkOut.isBefore(checkIn)) {
                JOptionPane.showMessageDialog(this, "Check Out cannot be before Check In", "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid date (YYYY-MM-DD) and time as HH:mm or HH:mm:ss", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        idField.setText("");
        if (employeeCombo.getItemCount() > 0) employeeCombo.setSelectedIndex(0);
        dateField.setText(LocalDate.now().toString());
        checkInField.setText("");
        checkOutField.setText("");
        statusCombo.setSelectedIndex(0);
        table.clearSelection();
        searchField.setText("");
        employeeCombo.requestFocusInWindow();
    }

    private void checkInSelectedEmployee() {
        if (employeeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int employeeId = comboId(employeeCombo);
        if (attendanceService.checkIn(employeeId)) {
            JOptionPane.showMessageDialog(this, "Check In recorded successfully");
            refreshAttendance();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Check In failed. Please verify the selected employee and try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkOutSelectedEmployee() {
        if (employeeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int employeeId = comboId(employeeCombo);
        Attendance today = attendanceService.getEmployeeAttendanceByDate(employeeId, LocalDate.now());
        if (today == null || today.getCheckIn() == null) {
            JOptionPane.showMessageDialog(this, "Check Out requires a Check In for today.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (LocalTime.now().isBefore(today.getCheckIn())) {
            JOptionPane.showMessageDialog(this, "Check Out cannot be before Check In.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (attendanceService.checkOut(employeeId)) {
            JOptionPane.showMessageDialog(this, "Check Out recorded successfully");
            refreshAttendance();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Check Out failed. Please verify today's attendance and try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAttendance() {
        loadEmployees();
        searchAttendance();
    }

    private void refreshAfterEmployeeChange() {
        if (SwingUtilities.isEventDispatchThread()) {
            refreshAttendance();
        } else {
            SwingUtilities.invokeLater(this::refreshAttendance);
        }
    }

    private int comboId(JComboBox<Employee> combo) {
        Employee employee = (Employee) combo.getSelectedItem();
        return employee == null ? 0 : employee.getId();
    }

    private void selectEmployee(String employeeCode) {
        for (int i = 0; i < employeeCombo.getItemCount(); i++) {
            Employee employee = employeeCombo.getItemAt(i);
            if (employee != null && employeeCode.equals(employee.getEmployeeCode())) {
                employeeCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private LocalTime parseTime(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return LocalTime.parse(trimmed.length() == 5 ? trimmed + ":00" : trimmed);
    }

    private String valueAt(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }
}
