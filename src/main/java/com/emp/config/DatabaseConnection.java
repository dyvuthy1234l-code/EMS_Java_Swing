package com.emp.config;

import com.emp.util.PasswordUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Properties;

/**
 * Central JDBC connection factory supporting:
 * 1) Externalized MySQL config (system properties, env vars, or local db.properties)
 * 2) Fast connection timeout so the Swing EDT never stalls
 * 3) Seamless Embedded H2 (MODE=MySQL) demo sandbox when MySQL is unavailable or DB_MODE=demo
 */
public final class DatabaseConnection {
    private static final Properties FILE_PROPS = loadPropertiesFile();

    private static final String HOST = setting("DB_HOST", "localhost");
    private static final String PORT = setting("DB_PORT", "3306");
    private static final String DATABASE = setting("DB_NAME", "employee_management_system");
    private static final String USERNAME = setting("DB_USER", "root");
    private static final String PASSWORD = setting("DB_PASSWORD", "");
    private static final String CONFIGURED_MODE = setting("DB_MODE", "auto").toLowerCase();

    private static final String MYSQL_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&connectTimeout=2000&socketTimeout=5000";

    private static final String H2_URL = "jdbc:h2:mem:ems_demo;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";

    private static volatile boolean demoMode = "demo".equals(CONFIGURED_MODE);
    private static volatile boolean h2Initialized = false;

    static {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException ignored) {
            // Optional fallback driver
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Fall back to H2 demo mode if MySQL driver is absent
            demoMode = true;
        }
    }

    private DatabaseConnection() {
    }

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        Path localFile = Path.of("db.properties");
        if (Files.isRegularFile(localFile)) {
            try (InputStream in = Files.newInputStream(localFile)) {
                props.load(in);
            } catch (IOException ignored) {
                // Fall back to env vars and defaults
            }
        }
        return props;
    }

    private static String setting(String name, String defaultValue) {
        String systemValue = System.getProperty(name);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }
        String envValue = System.getenv(name);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        String fileValue = FILE_PROPS.getProperty(name);
        if (fileValue != null && !fileValue.isBlank()) {
            return fileValue.trim();
        }
        return defaultValue;
    }

    public static boolean isDemoMode() {
        return demoMode;
    }

    public static String getModeLabel() {
        return demoMode ? "Embedded H2 Demo" : "MySQL (" + HOST + ":" + PORT + ")";
    }

    public static synchronized void enableDemoMode() {
        demoMode = true;
    }

    public static synchronized void resetDemoDatabase() throws SQLException {
        demoMode = true;
        h2Initialized = false;
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
        }
        ensureH2Initialized();
    }

    public static Connection getConnection() throws SQLException {
        if (demoMode) {
            ensureH2Initialized();
            return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
        }

        try {
            return DriverManager.getConnection(MYSQL_URL, USERNAME, PASSWORD);
        } catch (SQLException mysqlFailure) {
            if ("mysql".equals(CONFIGURED_MODE)) {
                throw mysqlFailure;
            }
            demoMode = true;
            ensureH2Initialized();
            return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
        }
    }

    private static synchronized void ensureH2Initialized() throws SQLException {
        if (h2Initialized) {
            return;
        }
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS admins (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    full_name VARCHAR(100) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    phone VARCHAR(20),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS departments (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    department_name VARCHAR(100) UNIQUE NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS positions (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    position_name VARCHAR(100) UNIQUE NOT NULL,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS employees (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    employee_code VARCHAR(20) UNIQUE NOT NULL,
                    first_name VARCHAR(50) NOT NULL,
                    last_name VARCHAR(50) NOT NULL,
                    gender VARCHAR(10) NOT NULL,
                    dob DATE NOT NULL,
                    phone VARCHAR(20),
                    email VARCHAR(100) UNIQUE NOT NULL,
                    address TEXT,
                    department_id INT,
                    position_id INT,
                    salary DECIMAL(12,2) NOT NULL,
                    hire_date DATE NOT NULL,
                    status VARCHAR(12) DEFAULT 'ACTIVE',
                    photo BLOB,
                    employee_password VARCHAR(255),
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL,
                    FOREIGN KEY (position_id) REFERENCES positions(id) ON DELETE SET NULL
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS attendance (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    employee_id INT NOT NULL,
                    attendance_date DATE NOT NULL,
                    check_in TIME,
                    check_out TIME,
                    status VARCHAR(16) DEFAULT 'PRESENT',
                    working_hours DECIMAL(5,2) NOT NULL DEFAULT 0,
                    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
                    UNIQUE (employee_id, attendance_date)
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS leave_requests (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    employee_id INT NOT NULL,
                    leave_type VARCHAR(50) NOT NULL,
                    start_date DATE NOT NULL,
                    end_date DATE NOT NULL,
                    reason TEXT,
                    status VARCHAR(16) DEFAULT 'PENDING',
                    approved_date TIMESTAMP NULL,
                    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
                )
                """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payroll (
                    id INT PRIMARY KEY AUTO_INCREMENT,
                    employee_id INT NOT NULL,
                    basic_salary DECIMAL(12,2) NOT NULL,
                    bonus DECIMAL(12,2) DEFAULT 0,
                    deduction DECIMAL(12,2) DEFAULT 0,
                    tax DECIMAL(12,2) DEFAULT 0,
                    net_salary DECIMAL(12,2) NOT NULL,
                    payment_date DATE NOT NULL,
                    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
                )
                """);

            seedDemoDataIfEmpty(conn);
            h2Initialized = true;
        }
    }

    private static void seedDemoDataIfEmpty(Connection conn) throws SQLException {
        try (Statement check = conn.createStatement();
             ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM admins")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String adminHash = PasswordUtil.hash("admin123");
        String empHash = PasswordUtil.hash("123456");

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO admins (username, password, full_name, email, phone) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, "admin");
            ps.setString(2, adminHash);
            ps.setString(3, "Dy Vuthy (HR Admin)");
            ps.setString(4, "admin@ems.local");
            ps.setString(5, "010000101");
            ps.executeUpdate();
        }

        try (Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO departments (department_name, description) VALUES "
                    + "('Software Engineering', 'Core web, mobile, and systems engineering'),"
                    + "('Product & Design', 'UI/UX design, design systems, and research'),"
                    + "('Human Resources', 'Talent acquisition, onboarding, and payroll'),"
                    + "('Finance & Ops', 'Accounting, compliance, and office operations')");

            st.executeUpdate("INSERT INTO positions (position_name, description) VALUES "
                    + "('Senior Software Engineer', 'Leads backend and frontend architecture'),"
                    + "('Full-Stack Developer', 'Builds end-to-end product features'),"
                    + "('Product Designer', 'Designs user interfaces and interactive flows'),"
                    + "('HR Specialist', 'Manages attendance, leave, and employee relations'),"
                    + "('QA Automation Engineer', 'Maintains automated quality suites'),"
                    + "('Finance Analyst', 'Oversees payroll audits and budgeting')");
        }

        Object[][] employees = {
                {"EMP001", "Vuthy", "Dy", "MALE", "2004-05-12", "010000101", "vuthy.dy@ems.local", "Toul Kork, Phnom Penh", 1, 1, 1850.00, "2024-03-01", "ACTIVE"},
                {"EMP002", "Sophea", "Chan", "FEMALE", "2001-08-22", "012883640", "sophea.chan@ems.local", "Daun Penh, Phnom Penh", 2, 3, 1450.00, "2024-05-15", "ACTIVE"},
                {"EMP003", "Dara", "Sok", "MALE", "2000-11-04", "017552310", "dara.sok@ems.local", "Chamkarmon, Phnom Penh", 1, 2, 1550.00, "2024-07-10", "ACTIVE"},
                {"EMP004", "Maly", "Meas", "FEMALE", "1999-02-18", "089221904", "maly.meas@ems.local", "Sen Sok, Phnom Penh", 3, 4, 1200.00, "2023-11-01", "ACTIVE"},
                {"EMP005", "Kosal", "Nhem", "MALE", "2002-09-30", "096774120", "kosal.nhem@ems.local", "Boeng Keng Kang, Phnom Penh", 1, 5, 1320.00, "2025-01-15", "ACTIVE"},
                {"EMP006", "Bopha", "Keo", "FEMALE", "1998-06-09", "015663209", "bopha.keo@ems.local", "Chroy Changvar, Phnom Penh", 4, 6, 1380.00, "2024-02-20", "ACTIVE"}
        };

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO employees (employee_code, first_name, last_name, gender, dob, phone, email, address, "
                        + "department_id, position_id, salary, hire_date, status, employee_password) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            for (Object[] row : employees) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setString(4, (String) row[3]);
                ps.setDate(5, java.sql.Date.valueOf((String) row[4]));
                ps.setString(6, (String) row[5]);
                ps.setString(7, (String) row[6]);
                ps.setString(8, (String) row[7]);
                ps.setInt(9, (Integer) row[8]);
                ps.setInt(10, (Integer) row[9]);
                ps.setBigDecimal(11, java.math.BigDecimal.valueOf((Double) row[10]));
                ps.setDate(12, java.sql.Date.valueOf((String) row[11]));
                ps.setString(13, (String) row[12]);
                ps.setString(14, empHash);
                ps.executeUpdate();
            }
        }

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO attendance (employee_id, attendance_date, check_in, check_out, status, working_hours) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            for (int empId = 1; empId <= 6; empId++) {
                ps.setInt(1, empId);
                ps.setDate(2, java.sql.Date.valueOf(today));
                ps.setTime(3, java.sql.Time.valueOf(empId == 3 ? "08:42:00" : "08:02:00"));
                ps.setTime(4, java.sql.Time.valueOf("17:15:00"));
                ps.setString(5, empId == 3 ? "LATE" : "PRESENT");
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(empId == 3 ? 7.50 : 8.20));
                ps.executeUpdate();

                ps.setInt(1, empId);
                ps.setDate(2, java.sql.Date.valueOf(yesterday));
                ps.setTime(3, java.sql.Time.valueOf("08:00:00"));
                ps.setTime(4, java.sql.Time.valueOf("17:05:00"));
                ps.setString(5, "PRESENT");
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(8.10));
                ps.executeUpdate();
            }
        }

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, reason, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setInt(1, 2);
            ps.setString(2, "Annual Leave");
            ps.setDate(3, java.sql.Date.valueOf(today.plusDays(4)));
            ps.setDate(4, java.sql.Date.valueOf(today.plusDays(6)));
            ps.setString(5, "Family trip to Siem Reap");
            ps.setString(6, "PENDING");
            ps.executeUpdate();

            ps.setInt(1, 5);
            ps.setString(2, "Sick Leave");
            ps.setDate(3, java.sql.Date.valueOf(today.minusDays(2)));
            ps.setDate(4, java.sql.Date.valueOf(today.minusDays(1)));
            ps.setString(5, "Medical clinic checkup");
            ps.setString(6, "APPROVED");
            ps.executeUpdate();
        }

        LocalDate payDate = today.withDayOfMonth(Math.min(28, today.lengthOfMonth()));
        double[] salaries = {1850, 1450, 1550, 1200, 1320, 1380};
        double[] bonuses = {200, 120, 150, 80, 100, 110};
        double[] taxes = {185, 110, 125, 75, 95, 100};
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO payroll (employee_id, basic_salary, bonus, deduction, tax, net_salary, payment_date) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            for (int i = 0; i < salaries.length; i++) {
                double net = salaries[i] + bonuses[i] - taxes[i];
                ps.setInt(1, i + 1);
                ps.setBigDecimal(2, java.math.BigDecimal.valueOf(salaries[i]));
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(bonuses[i]));
                ps.setBigDecimal(4, java.math.BigDecimal.ZERO);
                ps.setBigDecimal(5, java.math.BigDecimal.valueOf(taxes[i]));
                ps.setBigDecimal(6, java.math.BigDecimal.valueOf(net));
                ps.setDate(7, java.sql.Date.valueOf(payDate));
                ps.executeUpdate();
            }
        }
    }

    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Keep original exception context
            }
        }
    }
}
