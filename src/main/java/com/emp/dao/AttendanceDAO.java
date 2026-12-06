package com.emp.dao;

import com.emp.config.DatabaseConnection;
import com.emp.model.Attendance;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** JDBC DAO for the attendance table. */
public class AttendanceDAO {
    private static final String SELECT_WITH_EMPLOYEE =
        "SELECT a.*, e.employee_code AS employee_code, " +
        "CONCAT(e.first_name, ' ', e.last_name) AS employee_name " +
        "FROM attendance a JOIN employees e ON e.id = a.employee_id ";

    public List<Attendance> findAll() {
        return findMany(SELECT_WITH_EMPLOYEE + "ORDER BY a.attendance_date DESC, a.id DESC", null, null);
    }

    public List<Attendance> findByDate(LocalDate date) {
        return findMany(SELECT_WITH_EMPLOYEE + "WHERE a.attendance_date = ? ORDER BY a.id DESC", date, null);
    }

    public Attendance findById(int id) {
        return findOne(SELECT_WITH_EMPLOYEE + "WHERE a.id = ?", id, null);
    }

    public Attendance findByEmployeeAndDate(int employeeId, LocalDate date) {
        return findOne(SELECT_WITH_EMPLOYEE + "WHERE a.employee_id = ? AND a.attendance_date = ?", employeeId, date);
    }

    public List<Attendance> findByEmployee(int employeeId) {
        return findMany(SELECT_WITH_EMPLOYEE + "WHERE a.employee_id = ? ORDER BY a.attendance_date DESC, a.id DESC", null, employeeId);
    }

    /** Creates missing rows only; the database unique key prevents duplicates. */
    public boolean createTodayRecordsForAllEmployees(LocalDate date) {
        String sql = "INSERT IGNORE INTO attendance " +
            "(employee_id, attendance_date, check_in, check_out, status, working_hours) " +
            "SELECT id, ?, NULL, NULL, 'ABSENT', 0 FROM employees";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(date));
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createTodayRecordForEmployee(int employeeId, LocalDate date) {
        String sql = "INSERT IGNORE INTO attendance " +
            "(employee_id, attendance_date, check_in, check_out, status, working_hours) " +
            "VALUES (?, ?, NULL, NULL, 'ABSENT', 0)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, employeeId);
            statement.setDate(2, Date.valueOf(date));
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean save(Attendance attendance) {
        String sql = "INSERT INTO attendance (employee_id, attendance_date, check_in, check_out, status, working_hours) " +
            "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAttendance(statement, attendance, false);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(Attendance attendance) {
        String sql = "UPDATE attendance SET employee_id = ?, attendance_date = ?, check_in = ?, check_out = ?, " +
            "status = ?, working_hours = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAttendance(statement, attendance, true);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM attendance WHERE id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countToday() {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT COUNT(*) FROM attendance WHERE attendance_date = CURRENT_DATE");
             ResultSet result = statement.executeQuery()) {
            return result.next() ? result.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private List<Attendance> findMany(String sql, LocalDate date, Integer employeeId) {
        List<Attendance> records = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int paramIndex = 1;
            if (date != null) statement.setDate(paramIndex++, Date.valueOf(date));
            if (employeeId != null) statement.setInt(paramIndex, employeeId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) records.add(map(result));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    private Attendance findOne(String sql, int attendanceIdOrEmployeeId, LocalDate date) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, attendanceIdOrEmployeeId);
            if (date != null) statement.setDate(2, Date.valueOf(date));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void bindAttendance(PreparedStatement statement, Attendance attendance, boolean update) throws SQLException {
        statement.setInt(1, attendance.getEmployeeId());
        statement.setDate(2, Date.valueOf(attendance.getAttendanceDate()));
        if (attendance.getCheckIn() == null) statement.setNull(3, Types.TIME);
        else statement.setTime(3, Time.valueOf(attendance.getCheckIn()));
        if (attendance.getCheckOut() == null) statement.setNull(4, Types.TIME);
        else statement.setTime(4, Time.valueOf(attendance.getCheckOut()));
        statement.setString(5, attendance.getStatus());
        statement.setBigDecimal(6, calculateWorkingHours(attendance));
        if (update) statement.setInt(7, attendance.getId());
    }

    private BigDecimal calculateWorkingHours(Attendance attendance) {
        if (attendance.getCheckIn() == null || attendance.getCheckOut() == null) return BigDecimal.ZERO.setScale(2);
        Duration duration = Duration.between(attendance.getCheckIn(), attendance.getCheckOut());
        if (duration.isNegative()) return BigDecimal.ZERO.setScale(2);
        return BigDecimal.valueOf(duration.toSeconds())
            .divide(BigDecimal.valueOf(3600), 2, java.math.RoundingMode.HALF_UP);
    }

    private Attendance map(ResultSet result) throws SQLException {
        Attendance attendance = new Attendance();
        attendance.setId(result.getInt("id"));
        attendance.setEmployeeId(result.getInt("employee_id"));
        attendance.setAttendanceDate(result.getDate("attendance_date").toLocalDate());
        Time checkIn = result.getTime("check_in");
        Time checkOut = result.getTime("check_out");
        attendance.setCheckIn(checkIn == null ? null : checkIn.toLocalTime());
        attendance.setCheckOut(checkOut == null ? null : checkOut.toLocalTime());
        attendance.setStatus(result.getString("status"));
        BigDecimal workingHours = result.getBigDecimal("working_hours");
        attendance.setWorkingHours(workingHours == null ? BigDecimal.ZERO.setScale(2) : workingHours.setScale(2));
        attendance.setEmployeeCode(result.getString("employee_code"));
        attendance.setEmployeeName(result.getString("employee_name"));
        return attendance;
    }
}
