package com.emp.service;

import com.emp.dao.AttendanceDAO;
import com.emp.model.Attendance;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class AttendanceService {
    private static final CopyOnWriteArrayList<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    public static void addChangeListener(Runnable listener) {
        if (listener != null) {
            CHANGE_LISTENERS.addIfAbsent(listener);
        }
    }

    public static void removeChangeListener(Runnable listener) {
        CHANGE_LISTENERS.remove(listener);
    }

    private void notifyChanged() {
        for (Runnable listener : CHANGE_LISTENERS) {
            listener.run();
        }
    }

    public List<Attendance> getAllAttendance() {
        return attendanceDAO.findAll();
    }

    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceDAO.findByDate(date);
    }

    public Attendance getAttendanceById(int id) {
        return attendanceDAO.findById(id);
    }

    public Attendance getEmployeeAttendanceByDate(int employeeId, LocalDate date) {
        return attendanceDAO.findByEmployeeAndDate(employeeId, date);
    }

    public List<Attendance> getAttendanceByEmployee(int employeeId) {
        return attendanceDAO.findByEmployee(employeeId);
    }

    public boolean saveAttendance(Attendance attendance) {
        SecurityUtil.requireAdmin();
        if (!isValidAttendance(attendance)) {
            return false;
        }
        if (attendanceDAO.findByEmployeeAndDate(attendance.getEmployeeId(), attendance.getAttendanceDate()) != null) {
            return false;
        }
        autoCalculateStatus(attendance);
        boolean success = attendanceDAO.save(attendance);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean updateAttendance(Attendance attendance) {
        SecurityUtil.requireAdmin();
        if (attendance == null || attendance.getId() <= 0 || !isValidAttendance(attendance)) {
            return false;
        }
        Attendance existing = attendanceDAO.findByEmployeeAndDate(
            attendance.getEmployeeId(), attendance.getAttendanceDate());
        if (existing != null && existing.getId() != attendance.getId()) {
            return false;
        }
        autoCalculateStatus(attendance);
        boolean success = attendanceDAO.update(attendance);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean deleteAttendance(int id) {
        SecurityUtil.requireAdmin();
        boolean success = attendanceDAO.delete(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public int countTodayAttendance() {
        return attendanceDAO.countToday();
    }

    public boolean ensureTodayAttendanceForAllEmployees() {
        SecurityUtil.requireAdmin();
        return attendanceDAO.createTodayRecordsForAllEmployees(LocalDate.now());
    }

    public boolean ensureTodayAttendanceForEmployee(int employeeId) {
        return attendanceDAO.createTodayRecordForEmployee(employeeId, LocalDate.now());
    }

    public boolean checkIn(int employeeId) {
        SecurityUtil.requireAdmin();
        if (employeeId <= 0) {
            return false;
        }
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null && !attendanceDAO.createTodayRecordForEmployee(employeeId, today)) return false;
        if (attendance == null) attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null) return false;
        
        // Prevent duplicate check-in
        if (attendance.getCheckIn() != null) {
            return false;
        }

        attendance.setCheckIn(LocalTime.now().withNano(0));
        attendance.setCheckOut(null);
        autoCalculateStatus(attendance);
        boolean success = attendanceDAO.update(attendance);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean checkOut(int employeeId) {
        SecurityUtil.requireAdmin();
        if (employeeId <= 0) {
            return false;
        }
        Attendance attendance = attendanceDAO.findByEmployeeAndDate(employeeId, LocalDate.now());
        if (attendance == null || attendance.getCheckIn() == null) {
            return false;
        }
        LocalTime checkOut = LocalTime.now().withNano(0);
        if (checkOut.isBefore(attendance.getCheckIn())) {
            return false;
        }
        attendance.setCheckOut(checkOut);
        return updateAttendance(attendance);
    }

    private boolean isValidAttendance(Attendance attendance) {
        if (attendance == null || attendance.getEmployeeId() <= 0 || attendance.getAttendanceDate() == null) {
            return false;
        }
        if (attendance.getCheckOut() != null && attendance.getCheckIn() == null) {
            return false;
        }
        return attendance.getCheckIn() == null
            || attendance.getCheckOut() == null
            || !attendance.getCheckOut().isBefore(attendance.getCheckIn());
    }

    private void autoCalculateStatus(Attendance attendance) {
        if (attendance.getCheckIn() == null) {
            attendance.setStatus("ABSENT");
            attendance.setWorkingHours(java.math.BigDecimal.ZERO);
            return;
        }

        LocalTime checkIn = attendance.getCheckIn();
        LocalTime checkOut = attendance.getCheckOut();
        
        LocalTime lateThreshold = LocalTime.of(8, 30);
        if (checkIn.isAfter(lateThreshold)) {
            attendance.setStatus("LATE");
        } else {
            attendance.setStatus("PRESENT");
        }

        if (checkOut != null) {
            Duration duration = Duration.between(checkIn, checkOut);
            double hours = duration.toMinutes() / 60.0;
            if (hours > 4.0) {
                hours -= 1.0; // Deduct 1 hour for lunch
            }
            if (hours < 0) hours = 0;
            // Round to 2 decimal places
            hours = Math.round(hours * 100.0) / 100.0;
            attendance.setWorkingHours(java.math.BigDecimal.valueOf(hours));
        } else {
            attendance.setWorkingHours(java.math.BigDecimal.ZERO);
        }
    }
}
