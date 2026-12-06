package com.emp.service;

import com.emp.config.DatabaseConnection;
import com.emp.model.Admin;
import com.emp.model.Employee;
import com.emp.model.Payroll;
import com.emp.util.AccessDeniedException;
import com.emp.util.PasswordUtil;
import com.emp.util.SecurityUtil;
import com.emp.util.SessionContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmsIntegrationTest {

    private AdminService adminService;
    private EmployeeService employeeService;
    private AttendanceService attendanceService;
    private PayrollService payrollService;

    @BeforeEach
    void setupDemoDb() throws Exception {
        SecurityUtil.setShowDialogs(false);
        SessionContext.clear();
        DatabaseConnection.resetDemoDatabase();
        adminService = new AdminService();
        employeeService = new EmployeeService();
        attendanceService = new AttendanceService();
        payrollService = new PayrollService();
    }

    @Test
    void adminAuthenticationSyncsSessionAndSupportsPasswordChange() {
        Admin admin = adminService.authenticate("admin", "admin123");
        assertNotNull(admin);
        assertTrue(SecurityUtil.hasAdminAccess(), "Admin authenticate must populate SessionContext");
        assertTrue(PasswordUtil.isHashed(admin.getPassword()));

        assertTrue(adminService.changePassword(admin.getId(), "admin123", "newStrongPass99"));
        assertNull(adminService.authenticate("admin", "admin123"));
        assertNotNull(adminService.authenticate("admin", "newStrongPass99"));
    }

    @Test
    void rbacBlocksMutationsWithoutAdminSession() {
        SessionContext.clear();
        assertThrows(AccessDeniedException.class, () -> employeeService.deleteEmployee(1));
        assertThrows(AccessDeniedException.class, () -> payrollService.deletePayroll(1));
    }

    @Test
    void employeeCrudHashesPasswordAndSeedsAttendance() {
        assertNotNull(adminService.authenticate("admin", "admin123"));
        int initialCount = employeeService.countAllEmployees();
        assertTrue(initialCount >= 6);

        Employee emp = new Employee();
        emp.setEmployeeCode("EMP999");
        emp.setFirstName("Rith");
        emp.setLastName("Vann");
        emp.setGender("MALE");
        emp.setDob(LocalDate.of(2002, 4, 10));
        emp.setPhone("099887766");
        emp.setEmail("rith.vann@ems.local");
        emp.setAddress("Phnom Penh");
        emp.setDepartmentId(1);
        emp.setPositionId(2);
        emp.setSalary(new BigDecimal("1400.00"));
        emp.setHireDate(LocalDate.now());
        emp.setStatus("ACTIVE");

        assertTrue(employeeService.saveEmployee(emp));
        assertEquals(initialCount + 1, employeeService.countAllEmployees());

        Employee saved = employeeService.getEmployeeByCode("EMP999");
        assertNotNull(saved);
        assertTrue(PasswordUtil.isHashed(saved.getEmployeePassword()));

        Employee authed = employeeService.authenticateEmployee("EMP999", "123456");
        assertNotNull(authed);
        assertTrue(attendanceService.countTodayAttendance() >= 6);
    }

    @Test
    void payrollCalculatesProgressiveTaxAndPreventsMonthlyDuplicates() {
        assertNotNull(adminService.authenticate("admin", "admin123"));

        assertEquals(new BigDecimal("0.00"), payrollService.calculateProgressiveTax(new BigDecimal("450.00")));
        assertEquals(new BigDecimal("25.00"), payrollService.calculateProgressiveTax(new BigDecimal("1000.00")));
        assertEquals(new BigDecimal("100.00"), payrollService.calculateProgressiveTax(new BigDecimal("2000.00")));
        assertEquals(
                new BigDecimal("1950.00"),
                payrollService.calculateNetSalary(
                        new BigDecimal("1850.00"),
                        new BigDecimal("200.00"),
                        new BigDecimal("0.00"),
                        new BigDecimal("100.00")
                )
        );

        List<Employee> employees = employeeService.getAllEmployees();
        int generated = payrollService.generatePayrollForMonth(1, 2025, employees);
        assertEquals(employees.size(), generated);

        int duplicateRun = payrollService.generatePayrollForMonth(1, 2025, employees);
        assertEquals(0, duplicateRun, "Duplicate monthly payroll must be blocked");

        List<Payroll> allPayrolls = payrollService.getAllPayroll();
        assertTrue(allPayrolls.size() >= employees.size());
    }
}
