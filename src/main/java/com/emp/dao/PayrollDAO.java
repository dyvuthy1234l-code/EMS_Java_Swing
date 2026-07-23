package com.emp.dao;

import com.emp.model.Payroll;
import com.emp.config.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    public List<Payroll> findAll() {
        String sql = "SELECT p.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "d.department_name, pos.position_name FROM payroll p " +
                     "JOIN employees e ON p.employee_id = e.id " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions pos ON e.position_id = pos.id " +
                     "ORDER BY p.payment_date DESC, p.id DESC";
        List<Payroll> payrolls = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                payrolls.add(mapResultSetToPayroll(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return payrolls;
    }

    public Payroll findById(int id) {
        String sql = "SELECT p.*, CONCAT(e.first_name, ' ', e.last_name) AS employee_name, " +
                     "d.department_name, pos.position_name FROM payroll p " +
                     "JOIN employees e ON p.employee_id = e.id " +
                     "LEFT JOIN departments d ON e.department_id = d.id " +
                     "LEFT JOIN positions pos ON e.position_id = pos.id " +
                     "WHERE p.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPayroll(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) FROM payroll";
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

    public boolean existsByEmployeeAndMonthYear(int employeeId, int month, int year, int excludeId) {
        String sql = "SELECT 1 FROM payroll WHERE employee_id = ? AND MONTH(payment_date) = ? AND YEAR(payment_date) = ? AND id != ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            stmt.setInt(2, month);
            stmt.setInt(3, year);
            stmt.setInt(4, excludeId);
            rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }
        return false;
    }

    public boolean save(Payroll payroll) {
        String sql = "INSERT INTO payroll (employee_id, basic_salary, bonus, deduction, tax, net_salary, payment_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, payroll.getEmployeeId());
            stmt.setBigDecimal(2, payroll.getBasicSalary());
            stmt.setBigDecimal(3, payroll.getBonus());
            stmt.setBigDecimal(4, payroll.getDeduction());
            stmt.setBigDecimal(5, payroll.getTax());
            stmt.setBigDecimal(6, payroll.getNetSalary());
            stmt.setDate(7, Date.valueOf(payroll.getPaymentDate()));

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean update(Payroll payroll) {
        String sql = "UPDATE payroll SET employee_id = ?, basic_salary = ?, bonus = ?, deduction = ?, " +
                     "tax = ?, net_salary = ?, payment_date = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, payroll.getEmployeeId());
            stmt.setBigDecimal(2, payroll.getBasicSalary());
            stmt.setBigDecimal(3, payroll.getBonus());
            stmt.setBigDecimal(4, payroll.getDeduction());
            stmt.setBigDecimal(5, payroll.getTax());
            stmt.setBigDecimal(6, payroll.getNetSalary());
            stmt.setDate(7, Date.valueOf(payroll.getPaymentDate()));
            stmt.setInt(8, payroll.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM payroll WHERE id = ?";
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

    private Payroll mapResultSetToPayroll(ResultSet rs) throws SQLException {
        Payroll pay = new Payroll();
        pay.setId(rs.getInt("id"));
        pay.setEmployeeId(rs.getInt("employee_id"));
        pay.setBasicSalary(rs.getBigDecimal("basic_salary"));
        pay.setBonus(rs.getBigDecimal("bonus"));
        pay.setDeduction(rs.getBigDecimal("deduction"));
        pay.setTax(rs.getBigDecimal("tax"));
        pay.setNetSalary(rs.getBigDecimal("net_salary"));
        pay.setPaymentDate(rs.getDate("payment_date").toLocalDate());
        pay.setEmployeeName(rs.getString("employee_name"));
        pay.setDepartmentName(rs.getString("department_name"));
        pay.setPositionName(rs.getString("position_name"));

        return pay;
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
