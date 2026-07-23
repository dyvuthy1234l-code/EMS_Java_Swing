package com.emp.dao;

import com.emp.model.Employee;
import com.emp.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {                                              
    public List<Employee> findAll() {
        String sql = "SELECT e.*, d.department_name, p.position_name FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "ORDER BY e.id DESC";
        List<Employee> employees = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return employees;
    }

    public List<Employee> findRecent(int limit) {
        String sql = "SELECT e.*, d.department_name, p.position_name FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "ORDER BY e.id DESC LIMIT ?";
        List<Employee> employees = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, limit);
            rs = stmt.executeQuery();

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return employees;
    }

    public Employee findById(int id) {
        String sql = "SELECT e.*, d.department_name, p.position_name FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "WHERE e.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmployee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public Employee findByCode(String employeeCode) {
        String sql = "SELECT e.*, d.department_name, p.position_name FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "WHERE e.employee_code = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, employeeCode);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmployee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public List<Employee> search(String keyword) {
        String sql = "SELECT e.*, d.department_name, p.position_name FROM employees e " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions p ON e.position_id = p.id " +
                     "WHERE e.employee_code LIKE ? OR e.first_name LIKE ? OR e.last_name LIKE ? " +
                     "OR e.email LIKE ? OR e.phone LIKE ? " +
                     "ORDER BY e.id DESC";
        List<Employee> employees = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            stmt.setString(5, searchPattern);
            rs = stmt.executeQuery();

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return employees;
    }

    public boolean save(Employee employee) {
        return saveAndReturnId(employee) > 0;
    }

    public int saveAndReturnId(Employee employee) {
        String sql = "INSERT INTO employees (employee_code, first_name, last_name, gender, dob, phone, email, " +
                     "address, department_id, position_id, salary, hire_date, status, photo, employee_password) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet keys = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, employee.getEmployeeCode());
            stmt.setString(2, employee.getFirstName());
            stmt.setString(3, employee.getLastName());
            stmt.setString(4, employee.getGender());
            stmt.setDate(5, Date.valueOf(employee.getDob()));
            stmt.setString(6, employee.getPhone());
            stmt.setString(7, employee.getEmail());
            stmt.setString(8, employee.getAddress());

            if (employee.getDepartmentId() > 0) {
                stmt.setInt(9, employee.getDepartmentId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }

            if (employee.getPositionId() > 0) {
                stmt.setInt(10, employee.getPositionId());
            } else {
                stmt.setNull(10, Types.INTEGER);
            }

            stmt.setBigDecimal(11, employee.getSalary());
            stmt.setDate(12, Date.valueOf(employee.getHireDate()));
            stmt.setString(13, employee.getStatus());

            if (employee.getPhoto() != null) {
                stmt.setBytes(14, employee.getPhoto());
            } else {
                stmt.setNull(14, Types.BLOB);
            }

            stmt.setString(15, employee.getEmployeePassword());

            if (stmt.executeUpdate() == 0) {
                return 0;
            }
            keys = stmt.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            closeResources(conn, stmt, keys);
        }
    }

    public boolean update(Employee employee) {
        String sql = "UPDATE employees SET employee_code = ?, first_name = ?, last_name = ?, gender = ?, " +
                     "dob = ?, phone = ?, email = ?, address = ?, department_id = ?, position_id = ?, " +
                     "salary = ?, hire_date = ?, status = ?, photo = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, employee.getEmployeeCode());
            stmt.setString(2, employee.getFirstName());
            stmt.setString(3, employee.getLastName());
            stmt.setString(4, employee.getGender());
            stmt.setDate(5, Date.valueOf(employee.getDob()));
            stmt.setString(6, employee.getPhone());
            stmt.setString(7, employee.getEmail());
            stmt.setString(8, employee.getAddress());

            if (employee.getDepartmentId() > 0) {
                stmt.setInt(9, employee.getDepartmentId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }

            if (employee.getPositionId() > 0) {
                stmt.setInt(10, employee.getPositionId());
            } else {
                stmt.setNull(10, Types.INTEGER);
            }

            stmt.setBigDecimal(11, employee.getSalary());
            stmt.setDate(12, Date.valueOf(employee.getHireDate()));
            stmt.setString(13, employee.getStatus());

            if (employee.getPhoto() != null) {
                stmt.setBytes(14, employee.getPhoto());
            } else {
                stmt.setNull(14, Types.BLOB);
            }

            stmt.setInt(15, employee.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean existsByCode(String code) {
        String sql = "SELECT COUNT(*) FROM employees WHERE employee_code = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, code);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByCodeAndNotId(String code, int id) {
        String sql = "SELECT COUNT(*) FROM employees WHERE employee_code = ? AND id != ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, code);
            stmt.setInt(2, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByDepartmentId(int departmentId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE department_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, departmentId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByPositionId(int positionId) {
        String sql = "SELECT COUNT(*) FROM employees WHERE position_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, positionId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM employees WHERE email = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByEmailAndNotId(String email, int id) {
        String sql = "SELECT COUNT(*) FROM employees WHERE email = ? AND id != ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setInt(2, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByPhone(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        String sql = "SELECT COUNT(*) FROM employees WHERE phone = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, phone);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public boolean existsByPhoneAndNotId(String phone, int id) {
        if (phone == null || phone.isEmpty()) return false;
        String sql = "SELECT COUNT(*) FROM employees WHERE phone = ? AND id != ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, phone);
            stmt.setInt(2, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return false;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM employees";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return 0;
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setEmployeeCode(rs.getString("employee_code"));
        emp.setFirstName(rs.getString("first_name"));
        emp.setLastName(rs.getString("last_name"));
        emp.setGender(rs.getString("gender"));
        emp.setDob(rs.getDate("dob").toLocalDate());
        emp.setPhone(rs.getString("phone"));
        emp.setEmail(rs.getString("email"));
        emp.setAddress(rs.getString("address"));

        int deptId = rs.getInt("department_id");
        if (!rs.wasNull()) {
            emp.setDepartmentId(deptId);
        }

        int posId = rs.getInt("position_id");
        if (!rs.wasNull()) {
            emp.setPositionId(posId);
        }

        emp.setSalary(rs.getBigDecimal("salary"));
        emp.setHireDate(rs.getDate("hire_date").toLocalDate());
        emp.setStatus(rs.getString("status"));
        emp.setPhoto(rs.getBytes("photo"));
        if (hasColumn(rs, "employee_password")) {
            emp.setEmployeePassword(rs.getString("employee_password"));
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            emp.setCreatedAt(createdAt.toLocalDateTime());
        }

        emp.setDepartmentName(rs.getString("department_name"));
        emp.setPositionName(rs.getString("position_name"));

        return emp;
    }

    public boolean updateEmployeePassword(int employeeId, String password) {
        String sql = "UPDATE employees SET employee_password = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, password);
            stmt.setInt(2, employeeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    private boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            if (columnName.equalsIgnoreCase(metaData.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }

    private void closeResources(Connection conn, PreparedStatement stmt, ResultSet rs) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
        DatabaseConnection.closeConnection(conn);
    }
}
