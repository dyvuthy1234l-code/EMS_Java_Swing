package com.emp.dao;

import com.emp.model.Attendance;
import com.emp.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public List<Attendance> findAll() {
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) as employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "ORDER BY a.attendance_date DESC, a.id DESC";
        List<Attendance> attendances = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                attendances.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return attendances;
    }

    public List<Attendance> findByDate(LocalDate date) {
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) as employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.attendance_date = ? " +
                     "ORDER BY a.id DESC";
        List<Attendance> attendances = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(date));
            rs = stmt.executeQuery();

            while (rs.next()) {
                attendances.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return attendances;
    }

    public Attendance findById(int id) {
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) as employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAttendance(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public Attendance findByEmployeeAndDate(int employeeId, LocalDate date) {
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) as employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.employee_id = ? AND a.attendance_date = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            stmt.setDate(2, Date.valueOf(date));
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAttendance(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return null;
    }

    public List<Attendance> findByEmployee(int employeeId) {
        String sql = "SELECT a.*, CONCAT(e.first_name, ' ', e.last_name) as employee_name FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id " +
                     "WHERE a.employee_id = ? " +
                     "ORDER BY a.attendance_date DESC, a.id DESC";
        List<Attendance> attendances = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                attendances.add(mapResultSetToAttendance(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, stmt, rs);
        }

        return attendances;
    }

    public boolean save(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_id, attendance_date, check_in, check_out, status) " +
                     "VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, attendance.getEmployeeId());
            stmt.setDate(2, Date.valueOf(attendance.getAttendanceDate()));

            if (attendance.getCheckIn() != null) {
                stmt.setTime(3, Time.valueOf(attendance.getCheckIn()));
            } else {
                stmt.setNull(3, Types.TIME);
            }

            if (attendance.getCheckOut() != null) {
                stmt.setTime(4, Time.valueOf(attendance.getCheckOut()));
            } else {
                stmt.setNull(4, Types.TIME);
            }

            stmt.setString(5, attendance.getStatus());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean update(Attendance attendance) {
        String sql = "UPDATE attendance SET employee_id = ?, attendance_date = ?, check_in = ?, check_out = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, attendance.getEmployeeId());
            stmt.setDate(2, Date.valueOf(attendance.getAttendanceDate()));

            if (attendance.getCheckIn() != null) {
                stmt.setTime(3, Time.valueOf(attendance.getCheckIn()));
            } else {
                stmt.setNull(3, Types.TIME);
            }

            if (attendance.getCheckOut() != null) {
                stmt.setTime(4, Time.valueOf(attendance.getCheckOut()));
            } else {
                stmt.setNull(4, Types.TIME);
            }

            stmt.setString(5, attendance.getStatus());
            stmt.setInt(6, attendance.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeResources(conn, stmt, null);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM attendance WHERE id = ?";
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

    public int countToday() {
        String sql = "SELECT COUNT(*) FROM attendance WHERE attendance_date = CURDATE()";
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

    private Attendance mapResultSetToAttendance(ResultSet rs) throws SQLException {
        Attendance att = new Attendance();
        att.setId(rs.getInt("id"));
        att.setEmployeeId(rs.getInt("employee_id"));
        att.setAttendanceDate(rs.getDate("attendance_date").toLocalDate());

        Time checkIn = rs.getTime("check_in");
        if (checkIn != null) {
            att.setCheckIn(checkIn.toLocalTime());
        }

        Time checkOut = rs.getTime("check_out");
        if (checkOut != null) {
            att.setCheckOut(checkOut.toLocalTime());
        }

        att.setStatus(rs.getString("status"));
        att.setEmployeeName(rs.getString("employee_name"));

        return att;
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
