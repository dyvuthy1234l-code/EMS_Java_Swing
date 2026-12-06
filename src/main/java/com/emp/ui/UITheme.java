package com.emp.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public final class UITheme {
    public static final Color BACKGROUND = new Color(235, 243, 254);
    public static final Color SURFACE = BACKGROUND;
    public static final Color PANEL = Color.WHITE;
    public static final Color PRIMARY = new Color(31, 58, 95);
    public static final Color SECONDARY = new Color(74, 144, 226);
    public static final Color TEXT = new Color(51, 51, 51);
    public static final Color BORDER = new Color(220, 224, 230);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    private UITheme() {
    }

    public static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    public static JPanel panel() {
        JPanel panel = new RoundedPanel(12, PANEL, BORDER);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    public static JPanel card() {
        return panel();
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(title(title), BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel text = label(subtitle);
            panel.add(text, BorderLayout.SOUTH);
        }
        return panel;
    }

    public static JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel sectionLabel(String text) {
        return section(text);
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel formLabel(String text) {
        return label(text);
    }

    public static void styleField(JTextComponent field) {
        field.setFont(NORMAL_FONT);
        field.setForeground(TEXT);
        field.setPreferredSize(new Dimension(180, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER, 8),
            new EmptyBorder(6, 10, 6, 10)
        ));
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(NORMAL_FONT);
        combo.setForeground(TEXT);
        combo.setPreferredSize(new Dimension(180, 34));
        combo.setBackground(Color.WHITE);
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(NORMAL_FONT);
        area.setForeground(TEXT);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
    }

    public static JButton button(String text, Color background) {
        JButton button = new RoundedButton(text, background);
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        int width = Math.max(108, button.getPreferredSize().width + 24);
        button.setPreferredSize(new Dimension(width, 36));
        return button;
    }

    public static JButton addButton() {
        return button("Add", PRIMARY);
    }

    public static JButton primaryButton(String text) {
        return button(text, PRIMARY);
    }

    public static JButton successButton(String text) {
        return button(text, new Color(48, 130, 88));
    }

    public static JButton dangerButton(String text) {
        return button(text, new Color(180, 64, 64));
    }

    public static JButton neutralButton(String text) {
        return button(text, new Color(105, 112, 122));
    }

    public static JButton updateButton() {
        return button("Update", SECONDARY);
    }

    public static JButton deleteButton() {
        return button("Delete", new Color(180, 64, 64));
    }

    public static JButton searchButton() {
        return button("Search", PRIMARY);
    }

    public static JButton clearButton() {
        JButton button = button("Clear", new Color(105, 112, 122));
        return button;
    }

    public static JButton refreshButton() {
        return button("Refresh", new Color(105, 112, 122));
    }

    public static JTextField searchField() {
        JTextField field = new JTextField();
        styleField(field);
        field.setPreferredSize(new Dimension(220, 34));
        field.putClientProperty("JTextField.placeholderText", "Search...");
        return field;
    }

    /** Runs the supplied search action whenever the user changes the text. */
    public static void installLiveSearch(JTextField field, Runnable searchAction) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void changed() {
                SwingUtilities.invokeLater(searchAction);
            }

            @Override public void insertUpdate(DocumentEvent e) { changed(); }
            @Override public void removeUpdate(DocumentEvent e) { changed(); }
            @Override public void changedUpdate(DocumentEvent e) { changed(); }
        });
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static JPanel searchBar(JTextField field, JButton button) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        row.add(field);
        row.add(button);
        return row;
    }

    /**
     * Header row for a list/table panel: section title on the left, a search
     * bar (field + button) on the right, on the same line. This gives search
     * its own clear place instead of mixing it in with Add/Update/Delete actions.
     */
    public static JPanel listHeader(String title, JComponent searchBar) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(section(title), BorderLayout.WEST);
        row.add(searchBar, BorderLayout.EAST);
        return row;
    }

    public static JPanel buttonRow(JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    public static JScrollPane scrollableTable(JTable table) {
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new RoundedBorder(BORDER, 8));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    public static void styleTable(JTable table) {
        table.setFont(NORMAL_FONT);
        table.setRowHeight(36); // Improved row height
        table.setForeground(TEXT);
        table.setGridColor(new Color(232, 232, 232));
        table.setSelectionBackground(new Color(222, 235, 250));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40)); // Improved header height
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        header.setDefaultRenderer(center);
        table.setDefaultRenderer(Object.class, center);
        table.setDefaultRenderer(Number.class, center);
        table.setDefaultRenderer(String.class, center);
    }

    /**
     * Loads an image from the classpath, crops it to a centered square,
     * scales it, and clips it into a circle. Returns a centered JLabel
     * ready to drop into a sidebar/header, or {@code null} if the image
     * resource can't be found (caller should fall back to plain text/badge).
     */
    public static JLabel circularLogo(String classpathResource, int size) {
        ImageIcon icon = circularIcon(classpathResource, size);
        if (icon == null) {
            return null;
        }
        JLabel label = new JLabel(icon);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    public static ImageIcon circularIcon(String classpathResource, int size) {
        java.net.URL url = UITheme.class.getResource(classpathResource);
        if (url == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(url);
        int w = original.getIconWidth();
        int h = original.getIconHeight();
        if (w <= 0 || h <= 0) {
            return null;
        }

        // Crop to a centered square so the circle doesn't squish the image.
        int cropSize = Math.min(w, h);
        int cropX = (w - cropSize) / 2;
        int cropY = (h - cropSize) / 2;

        BufferedImage source = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sourceG = source.createGraphics();
        sourceG.drawImage(original.getImage(), 0, 0, null);
        sourceG.dispose();

        BufferedImage cropped = source.getSubimage(cropX, cropY, cropSize, cropSize);
        Image scaled = cropped.getScaledInstance(size, size, Image.SCALE_SMOOTH);

        BufferedImage circular = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = circular.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setClip(new Ellipse2D.Float(0, 0, size, size));
        g.drawImage(scaled, 0, 0, null);
        g.dispose();

        return new ImageIcon(circular);
    }

    public static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = x % 2 == 1 ? 1 : 0;
        return gbc;
    }

    private static class RoundedButton extends JButton {
        private final Color background;

        RoundedButton(String text, Color background) {
            super(text);
            this.background = background;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel model = getModel();
            Color color = model.isPressed() ? background.darker() : model.isRollover() ? background.brighter() : background;
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color border;

        RoundedPanel(int radius, Color background, Color border) {
            this.radius = radius;
            this.border = border;
            setBackground(background);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }
}
