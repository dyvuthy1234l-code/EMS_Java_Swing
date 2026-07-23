package com.emp.ui;

import com.emp.model.Department;
import com.emp.service.DepartmentService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class DepartmentForm extends JFrame {
    private final DepartmentService departmentService = new DepartmentService();
    private JTextField idField;
    private JTextField nameField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public DepartmentForm() {
        setTitle("Employee Management - Departments");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 620);
        setMinimumSize(new Dimension(760, 520));
        initComponents();
        loadDepartments(departmentService.getAllDepartments());

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                loadDepartments(departmentService.getAllDepartments());
            }
        });
        
        DepartmentService.addChangeListener(() -> {
            SwingUtilities.invokeLater(() -> loadDepartments(departmentService.getAllDepartments()));
        });
    }

    private void initComponents() {
        JPanel page = UITheme.page();
        page.add(UITheme.title("Departments"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(buildFormPanel(), BorderLayout.NORTH);
        content.add(buildTablePanel(), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        setContentPane(page);
    }

    private JPanel buildFormPanel() {
        JPanel panel = UITheme.panel();
        panel.add(UITheme.section("Department Details"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        idField = new JTextField();
        idField.setEditable(false);
        UITheme.styleField(idField);
        nameField = new JTextField();
        UITheme.styleField(nameField);

        addField(fields, "Department ID", idField, 0, 0);
        addField(fields, "Department Name", nameField, 2, 0);
        panel.add(fields, BorderLayout.CENTER);

        JButton addButton = UITheme.addButton();
        JButton updateButton = UITheme.updateButton();
        JButton deleteButton = UITheme.deleteButton();
        JButton clearButton = UITheme.clearButton();
        JButton refreshButton = UITheme.refreshButton();

        addButton.addActionListener(e -> addDepartment());
        updateButton.addActionListener(e -> updateDepartment());
        deleteButton.addActionListener(e -> deleteDepartment());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> searchDepartments());

        panel.add(UITheme.buttonRow(addButton, updateButton, deleteButton, clearButton, refreshButton), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = UITheme.panel();

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchDepartments());
        searchField.addActionListener(e -> searchDepartments());
        UITheme.installLiveSearch(searchField, this::searchDepartments);

        panel.add(UITheme.listHeader("Department List", UITheme.searchBar(searchField, searchButton)), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Department ID", "Department Name"}, 0) {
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
                idField.setText(tableModel.getValueAt(row, 0).toString());
                nameField.setText(tableModel.getValueAt(row, 1).toString());
            }
        });

        panel.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return panel;
    }

    private void addField(JPanel panel, String label, JComponent field, int x, int y) {
        panel.add(UITheme.label(label), UITheme.gbc(x, y));
        panel.add(field, UITheme.gbc(x + 1, y));
    }

    private void loadDepartments(List<Department> departments) {
        table.clearSelection();
        tableModel.setRowCount(0);
        for (Department department : departments) {
            tableModel.addRow(new Object[]{department.getId(), department.getDepartmentName()});
        }
    }

    private void addDepartment() {
        if (!validateForm()) return;

        Department department = new Department();
        department.setDepartmentName(nameField.getText().trim());
        department.setDescription("");

        if (departmentService.saveDepartment(department)) {
            UITheme.showSuccess(this, "Department added successfully");
            loadDepartments(departmentService.getAllDepartments());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add department. Name may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDepartment() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a department to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!validateForm()) return;

        Department department = new Department();
        department.setId(Integer.parseInt(idField.getText()));
        department.setDepartmentName(nameField.getText().trim());
        department.setDescription("");

        if (departmentService.updateDepartment(department)) {
            UITheme.showSuccess(this, "Department updated successfully");
            loadDepartments(departmentService.getAllDepartments());
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update department", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDepartment() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a department to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected department?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && departmentService.deleteDepartment(Integer.parseInt(idField.getText()))) {
            UITheme.showSuccess(this, "Department deleted successfully");
            loadDepartments(departmentService.getAllDepartments());
            clearForm();
        } else if (confirm == JOptionPane.YES_OPTION) {
            UITheme.showError(this, "Unable to delete department. It may be used by an employee.");
        }
    }

    private void searchDepartments() {
        String lower = searchField.getText().trim().toLowerCase();
        if (lower.isEmpty()) {
            loadDepartments(departmentService.getAllDepartments());
            return;
        }
        table.clearSelection();
        tableModel.setRowCount(0);
        for (Department department : departmentService.getAllDepartments()) {
            if (department.getDepartmentName() != null && department.getDepartmentName().toLowerCase().contains(lower)) {
                tableModel.addRow(new Object[]{department.getId(), department.getDepartmentName()});
            }
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        table.clearSelection();
        searchField.setText("");
        loadDepartments(departmentService.getAllDepartments());
        nameField.requestFocusInWindow();
    }

    private boolean validateForm() {
        if (!ValidationUtil.isNotEmpty(nameField.getText())) {
            JOptionPane.showMessageDialog(this, "Department Name is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
