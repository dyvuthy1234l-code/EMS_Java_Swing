package com.emp.ui;

import com.emp.model.Position;
import com.emp.service.PositionService;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PositionForm extends JFrame {
    private PositionService positionService = new PositionService();
    private JTextField idField, nameField, descriptionField;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public PositionForm() {
        setTitle("Employee Management - Positions");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(920, 640);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.SURFACE);

        initComponents();
        loadPositions();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel page = UITheme.page();
        page.add(UITheme.header("Positions", "Define job positions used across the company"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        add(page, BorderLayout.CENTER);
    }

    private JPanel buildFormCard() {
        JPanel formCard = UITheme.card();
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.add(UITheme.sectionLabel("Position Details"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(UITheme.formLabel("Position ID"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(10);
        idField.setEditable(false);
        idField.setEnabled(false);
        UITheme.styleField(idField);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(UITheme.formLabel("Position Name"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        UITheme.styleField(nameField);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(UITheme.formLabel("Description"), gbc);
        gbc.gridx = 1;
        descriptionField = new JTextField(20);
        UITheme.styleField(descriptionField);
        formPanel.add(descriptionField, gbc);

        formCard.add(formPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        JButton saveButton = UITheme.primaryButton("Save");
        JButton updateButton = UITheme.primaryButton("Update");
        JButton deleteButton = UITheme.dangerButton("Delete");
        JButton clearButton = UITheme.neutralButton("Clear");
        JButton refreshButton = UITheme.refreshButton();

        saveButton.addActionListener(e -> savePosition());
        updateButton.addActionListener(e -> updatePosition());
        deleteButton.addActionListener(e -> deletePosition());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadPositions());

        buttonPanel.add(saveButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        formCard.add(buttonPanel, BorderLayout.SOUTH);
        return formCard;
    }

    private JPanel buildTableCard() {
        JPanel tableCard = UITheme.card();
        tableCard.setLayout(new BorderLayout(0, 12));

        searchField = UITheme.searchField();
        JButton searchButton = UITheme.searchButton();
        searchButton.addActionListener(e -> searchPositions());
        searchField.addActionListener(e -> searchPositions());
        UITheme.installLiveSearch(searchField, this::searchPositions);

        tableCard.add(UITheme.listHeader("All Positions", UITheme.searchBar(searchField, searchButton)), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Description"}, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!table.getSelectionModel().isSelectionEmpty()) {
                int row = table.getSelectedRow();
                loadPositionToForm(row);
            }
        });
        PositionService.addChangeListener(() -> {
            SwingUtilities.invokeLater(this::loadPositions);
        });

        tableCard.add(UITheme.scrollableTable(table), BorderLayout.CENTER);
        return tableCard;
    }

    private void loadPositions() {
        tableModel.setRowCount(0);
        List<Position> positions = positionService.getAllPositions();
        for (Position pos : positions) {
            Object[] row = {
                pos.getId(),
                pos.getPositionName(),
                pos.getDescription()
            };
            tableModel.addRow(row);
        }
    }

    private void loadPositionToForm(int row) {
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        descriptionField.setText(tableModel.getValueAt(row, 2) != null ? tableModel.getValueAt(row, 2).toString() : "");
    }

    private void savePosition() {
        if (!validateForm()) return;

        Position pos = new Position();
        pos.setPositionName(nameField.getText().trim());
        pos.setDescription(descriptionField.getText().trim());

        if (positionService.savePosition(pos)) {
            UITheme.showSuccess(this, "Position saved successfully!");
            loadPositions();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save position. Name may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updatePosition() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a position to update", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!validateForm()) return;

        Position pos = new Position();
        pos.setId(Integer.parseInt(idField.getText()));
        pos.setPositionName(nameField.getText().trim());
        pos.setDescription(descriptionField.getText().trim());

        if (positionService.updatePosition(pos)) {
            UITheme.showSuccess(this, "Position updated successfully!");
            loadPositions();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update position", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePosition() {
        if (idField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a position to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this position?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (positionService.deletePosition(Integer.parseInt(idField.getText()))) {
                UITheme.showSuccess(this, "Position deleted successfully!");
                loadPositions();
                clearForm();
            } else {
                UITheme.showError(this, "Failed to delete position. It may be used by an employee.");
            }
        }
    }

    private void searchPositions() {
        String lower = searchField.getText().trim().toLowerCase();
        if (lower.isEmpty()) {
            loadPositions();
            return;
        }
        tableModel.setRowCount(0);
        for (Position pos : positionService.getAllPositions()) {
            String rowText = (value(pos.getPositionName()) + " " + value(pos.getDescription())).toLowerCase();
            if (rowText.contains(lower)) {
                tableModel.addRow(new Object[]{pos.getId(), pos.getPositionName(), pos.getDescription()});
            }
        }
    }

    private String value(String text) {
        return text == null ? "" : text;
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");
        searchField.setText("");
        loadPositions();
        nameField.requestFocusInWindow();
    }

    private boolean validateForm() {
        if (!ValidationUtil.isNotEmpty(nameField.getText())) {
            JOptionPane.showMessageDialog(this, "Position Name is required", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
