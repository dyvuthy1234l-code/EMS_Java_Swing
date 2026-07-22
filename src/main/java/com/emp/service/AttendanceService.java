package com.emp.service;

import com.emp.dao.AttendanceDAO;
import com.emp.model.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceService {
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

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
        if (!isValidAttendance(attendance)) {
            return false;
        }
        if (attendanceDAO.findByEmployeeAndDate(attendance.getEmployeeId(), attendance.getAttendanceDate()) != null) {
            return false;
        }
        return attendanceDAO.save(attendance);
    }

    public boolean updateAttendance(Attendance attendance) {
        if (attendance == null || attendance.getId() <= 0 || !isValidAttendance(attendance)) {
            return false;
        }
        Attendance existing = attendanceDAO.findByEmployeeAndDate(
            attendance.getEmployeeId(), attendance.getAttendanceDate());
        if (existing != null && existing.getId() != attendance.getId()) {
            return false;
        }
        return attendanceDAO.update(attendance);
    }

    public boolean deleteAttendance(int id) {
        return attendanceDAO.delete(id);
    }

    public int countTodayAttendance() {
        return attendanceDAO.countToday();
    }

    public boolean ensureTodayAttendanceForAllEmployees() {
        return attendanceDAO.createTodayRecordsForAllEmployees(LocalDate.now());
    }

    public boolean ensureTodayAttendanceForEmployee(int employeeId) {
        return attendanceDAO.createTodayRecordForEmployee(employeeId, LocalDate.now());
    }

    public boolean checkIn(int employeeId) {
        if (employeeId <= 0) {
            return false;
        }
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null && !attendanceDAO.createTodayRecordForEmployee(employeeId, today)) return false;
        if (attendance == null) attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null) return false;
        attendance.setCheckIn(LocalTime.now().withNano(0));
        attendance.setCheckOut(null);
        attendance.setStatus("PRESENT");
        return attendanceDAO.update(attendance);
    }

    public boolean checkOut(int employeeId) {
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
}
