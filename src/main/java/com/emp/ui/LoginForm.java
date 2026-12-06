package com.emp.ui;

import com.emp.model.Admin;
import com.emp.model.Employee;
import com.emp.service.AdminService;
import com.emp.service.EmployeeService;
import com.emp.util.SessionContext;
import com.emp.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class LoginForm extends JFrame {
    private final AdminService adminService = new AdminService();
    private final EmployeeService employeeService = new EmployeeService();
    private JTextField emailField;
    private JPasswordField passwordField;
    private char defaultPasswordEchoChar;

    public LoginForm() {
        setTitle("Employee Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);

        root.add(buildBrandPanel(), BorderLayout.WEST);
        root.add(buildFormPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    /** Left side: colored brand panel introducing the app. */
    private JPanel buildBrandPanel() {
        JPanel brand = new BackgroundPanel("/img/bg.jpg", 0.7f);
        brand.setLayout(new GridBagLayout());
        brand.setBackground(UITheme.PRIMARY);
        brand.setPreferredSize(new Dimension(320, 0));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(buildLogo());
        content.add(Box.createVerticalStrut(22));

        JLabel title = new JLabel("<html><div style='text-align:center;width:220px;'>"
            + "Employee Management System</div></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // JLabel subtitle = new JLabel("<html><div style='text-align:center;width:220px;'>"
        //     + "Manage employees, attendance, payroll and leave - all in one place.</div></html>");
        // subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        // subtitle.setForeground(new Color(214, 224, 240));
        // subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        // subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(10));
        // content.add(subtitle);

        brand.add(content);
        return brand;
    }

    /**
     * Loads the school logo from the classpath (src/main/resources/img/...)
     * and scales it to fit nicely in the brand panel. If the image can't be
     * found, falls back to a simple "EMS" text badge instead of crashing.
     */
    private JComponent buildLogo() {
        ImageIcon logo = loadCircularLogo("/img/school_logo.jpg", 96);
        if (logo != null) {
            JLabel logoLabel = new JLabel(logo);
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            return logoLabel;
        }

        UITheme.RoundedPanel badge = new UITheme.RoundedPanel(18, Color.WHITE, Color.WHITE);
        badge.setPreferredSize(new Dimension(68, 68));
        badge.setMaximumSize(new Dimension(68, 68));
        badge.setLayout(new BorderLayout());
        JLabel badgeText = new JLabel("EMS", SwingConstants.CENTER);
        badgeText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        badgeText.setForeground(UITheme.PRIMARY);
        badge.add(badgeText, BorderLayout.CENTER);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        return badge;
    }

    /**
     * Loads the logo, crops it to a centered square, scales it to
     * {@code size}x{@code size}, and clips it into a circle so it renders
     * as a round avatar-style logo instead of a plain rectangle.
     */
    private ImageIcon loadCircularLogo(String classpathResource, int size) {
        java.net.URL url = getClass().getResource(classpathResource);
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

    /** Right side: white background with the centered login card. */
    private JPanel buildFormPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.BACKGROUND);
        right.add(buildLoginCard());
        return right;
    }

    private JPanel buildLoginCard() {
        JPanel card = UITheme.panel();
        // NOTE: previously fixed at 360px tall, which was not enough room for
        // header + username/password fields + "Show password" checkbox +
        // action buttons. That caused the checkbox to be clipped/overlapped
        // by the Admin/Employee buttons so it was invisible on screen even
        // though it existed in the layout. 430px comfortably fits everything.
        card.setPreferredSize(new Dimension(390, 468));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel welcome = UITheme.title("EMS Desktop Suite");
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("HR Operations · Attendance · Payroll");
        subtitle.setFont(UITheme.NORMAL_FONT);
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(welcome);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        emailField = new JTextField();
        UITheme.styleField(emailField);
        emailField.setPreferredSize(new Dimension(220, 40));

        passwordField = new JPasswordField();
        UITheme.styleField(passwordField);
        passwordField.setPreferredSize(new Dimension(220, 40));
        defaultPasswordEchoChar = passwordField.getEchoChar();

        Color showPasswordIdleColor = new Color(120, 126, 134);
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setFont(UITheme.NORMAL_FONT);
        showPassword.setForeground(showPasswordIdleColor);
        showPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        showPassword.setFocusPainted(false);
        showPassword.setBorderPainted(false);
        showPassword.setIconTextGap(8);
        showPassword.setBorder(new EmptyBorder(2, 0, 0, 0));
        showPassword.setIcon(toggleIcon(false));
        showPassword.setSelectedIcon(toggleIcon(true));
        showPassword.addActionListener(e -> {
            boolean visible = showPassword.isSelected();
            passwordField.setEchoChar(visible ? (char) 0 : defaultPasswordEchoChar);
            showPassword.setForeground(visible ? UITheme.SECONDARY : showPasswordIdleColor);
        });

        JPanel fields = new JPanel(new GridLayout(3, 1, 0, 10));
        fields.setOpaque(false);
        fields.add(fieldRow("Username", emailField));
        fields.add(fieldRow("Password", passwordField));
        fields.add(showPassword);

        // Wrapped so the fields only take their own height (NORTH) and don't
        // get stretched across the whole card; leaves breathing room above
        // the buttons instead of an awkward full-height text field.
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.setBorder(new EmptyBorder(22, 0, 0, 0));
        middle.add(fields, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);

        JButton adminButton = UITheme.button("Admin Login", UITheme.PRIMARY);
        adminButton.setPreferredSize(new Dimension(0, 42));
        adminButton.addActionListener(this::adminLoginAction);

        JButton employeeButton = UITheme.button("Employee Portal", UITheme.SECONDARY);
        employeeButton.setPreferredSize(new Dimension(0, 42));
        employeeButton.addActionListener(this::employeeLoginAction);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setOpaque(false);
        actions.add(adminButton);
        actions.add(employeeButton);

        JButton demoBtn = UITheme.button("1-Click Demo Admin (No MySQL)", new Color(16, 185, 129));
        demoBtn.setPreferredSize(new Dimension(0, 38));
        demoBtn.addActionListener(ev -> {
            com.emp.config.DatabaseConnection.enableDemoMode();
            emailField.setText("admin");
            passwordField.setText("admin123");
            adminLoginAction(ev);
        });

        JLabel hint = new JLabel("Demo Admin: admin / admin123  ·  Employee: EMP001 / 123456", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(new Color(100, 116, 139));

        JPanel southBox = new JPanel(new BorderLayout(0, 8));
        southBox.setOpaque(false);
        southBox.add(actions, BorderLayout.NORTH);
        southBox.add(demoBtn, BorderLayout.CENTER);
        southBox.add(hint, BorderLayout.SOUTH);
        card.add(southBox, BorderLayout.SOUTH);

        // Pressing Enter used to always submit as an Admin login, so an
        // Employee typing their code + password and hitting Enter would get
        // "Invalid admin username or password" even with correct Employee
        // credentials. Now Enter tries Employee first, then Admin, and only
        // shows an error if neither matches.
        ActionListener enterSubmit = this::smartLoginAction;
        passwordField.addActionListener(enterSubmit);
        emailField.addActionListener(enterSubmit);
        getRootPane().setDefaultButton(adminButton);

        return card;
    }

    /**
     * Draws a small rounded checkbox icon (18x18) for the "Show password"
     * toggle: an empty rounded square when unchecked, and a filled accent
     * square with a white checkmark when checked. Looks nicer than the
     * default platform checkbox square.
     */
    private Icon toggleIcon(boolean checked) {
        int size = 18;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (checked) {
            g.setColor(UITheme.SECONDARY);
            g.fillRoundRect(0, 0, size - 1, size - 1, 6, 6);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(4, 9, 7, 12);
            g.drawLine(7, 12, 14, 5);
        } else {
            g.setColor(Color.WHITE);
            g.fillRoundRect(1, 1, size - 3, size - 3, 6, 6);
            g.setColor(UITheme.BORDER);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(1, 1, size - 3, size - 3, 6, 6);
        }

        g.dispose();
        return new ImageIcon(img);
    }

    private JPanel fieldRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.add(UITheme.label(labelText), BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private void smartLoginAction(ActionEvent e) {
        String username = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtil.validateLogin(username, password)) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Employee employee = employeeService.authenticateEmployee(username, password);
        if (employee != null) {
            SessionContext.setEmployee(employee);
            openEmployeePortal(employee);
            return;
        }

        Admin admin = adminService.authenticate(username, password);
        if (admin != null) {
            SessionContext.setAdmin(admin);
            openAdminShell(admin);
            return;
        }

        JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Error", JOptionPane.ERROR_MESSAGE);
        passwordField.setText("");
    }

    private void adminLoginAction(ActionEvent e) {
        String username = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtil.validateLogin(username, password)) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Admin admin = adminService.authenticate(username, password);
        if (admin == null) {
            JOptionPane.showMessageDialog(this, "Invalid admin username or password", "Login Error", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        SessionContext.setAdmin(admin);
        openAdminShell(admin);
    }

    private void openAdminShell(Admin admin) {
        AppShellFrame shell = new AppShellFrame(admin);
        shell.setExtendedState(JFrame.MAXIMIZED_BOTH);
        shell.setVisible(true);
        dispose();
    }

    private void employeeLoginAction(ActionEvent e) {
        String username = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtil.validateLogin(username, password)) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Employee employee = employeeService.authenticateEmployee(username, password);
        if (employee == null) {
            JOptionPane.showMessageDialog(this, "Invalid employee username or password", "Login Error", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        SessionContext.setEmployee(employee);
        openEmployeePortal(employee);
    }

    private void openEmployeePortal(Employee employee) {
        EmployeePortalFrame portal = new EmployeePortalFrame(employee);
        portal.setExtendedState(JFrame.MAXIMIZED_BOTH);
        portal.setVisible(true);
        dispose();
    }

    private class BackgroundPanel extends JPanel {
        private final BufferedImage image;
        private final float opacity;

        BackgroundPanel(String classpathResource, float opacity) {
            this.opacity = opacity;
            this.image = loadImage(classpathResource);
        }

        private BufferedImage loadImage(String classpathResource) {
            java.net.URL url = getClass().getResource(classpathResource);
            if (url == null) {
                return null;
            }
            try {
                return ImageIO.read(url);
            } catch (IOException e) {
                return null;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            g2.setColor(UITheme.PRIMARY);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (image != null) {
                double scale = Math.max((double) getWidth() / image.getWidth(), (double) getHeight() / image.getHeight());
                int width = (int) Math.ceil(image.getWidth() * scale);
                int height = (int) Math.ceil(image.getHeight() * scale);
                int x = (getWidth() - width) / 2;
                int y = (getHeight() - height) / 2;

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
                g2.drawImage(image, x, y, width, height, null);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                g2.setColor(UITheme.PRIMARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.dispose();
        }
    }
}
