package com.emp.service;

import com.emp.dao.AttendanceDAO;
import com.emp.model.Attendance;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceService {
    private AttendanceDAO attendanceDAO = new AttendanceDAO();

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
        if (attendanceDAO.findByEmployeeAndDate(attendance.getEmployeeId(), attendance.getAttendanceDate()) != null) {
            return false;
        }
        return attendanceDAO.save(attendance);
    }

    public boolean updateAttendance(Attendance attendance) {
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
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null && !attendanceDAO.createTodayRecordForEmployee(employeeId, today)) return false;
        if (attendance == null) attendance = attendanceDAO.findByEmployeeAndDate(employeeId, today);
        if (attendance == null) return false;
        if (attendance.getCheckIn() != null) {
            return false;
        }
        attendance.setCheckIn(LocalTime.now().withNano(0));
        attendance.setStatus("PRESENT");
        return attendanceDAO.update(attendance);
    }

    public boolean checkOut(int employeeId) {
        Attendance attendance = attendanceDAO.findByEmployeeAndDate(employeeId, LocalDate.now());
        if (attendance == null || attendance.getCheckIn() == null || attendance.getCheckOut() != null) {
            return false;
        }
        attendance.setCheckOut(LocalTime.now().withNano(0));
        return attendanceDAO.update(attendance);
    }
}
