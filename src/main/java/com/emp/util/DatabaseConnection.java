package com.emp.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/employee_management_system?useSSL=false&serverTimezone=UTC";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "password";

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }

        // Load credentials from db.properties (in the project root, or on the
        // classpath) if present, otherwise fall back to the defaults below.
        // This means you can point the app at your own MySQL instance
        // without editing/recompiling any Java code.
        Properties props = new Properties();
        boolean loaded = false;

        try (InputStream in = new FileInputStream("db.properties")) {
            props.load(in);
            loaded = true;
        } catch (IOException ignored) {
            // fall through to classpath lookup below
        }

        if (!loaded) {
            try (InputStream in = DatabaseConnection.class.getClassLoader()
                    .getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                    loaded = true;
                }
            } catch (IOException ignored) {
                // fall through to defaults
            }
        }

        URL = props.getProperty("db.url", DEFAULT_URL);
        USERNAME = props.getProperty("db.username", DEFAULT_USERNAME);
        PASSWORD = props.getProperty("db.password", DEFAULT_PASSWORD);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
