package com.emp.service;

import com.emp.dao.PayrollDAO;
import com.emp.model.Payroll;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import com.emp.util.SecurityUtil;

public class PayrollService {
    private static final CopyOnWriteArrayList<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();
    private PayrollDAO payrollDAO = new PayrollDAO();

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

    public List<Payroll> getAllPayroll() {
        return payrollDAO.findAll();
    }

    public int countAllPayrolls() {
        return payrollDAO.countAll();
    }

    public Payroll getPayrollById(int id) {
        return payrollDAO.findById(id);
    }

    public boolean savePayroll(Payroll payroll) {
        SecurityUtil.requireAdmin();
        if (payroll == null || payroll.getPaymentDate() == null) return false;
        if (payrollDAO.existsByEmployeeAndMonthYear(payroll.getEmployeeId(), 
                payroll.getPaymentDate().getMonthValue(), payroll.getPaymentDate().getYear(), 0)) {
            return false;
        }
        boolean success = payrollDAO.save(payroll);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean updatePayroll(Payroll payroll) {
        SecurityUtil.requireAdmin();
        if (payroll == null || payroll.getPaymentDate() == null) return false;
        if (payrollDAO.existsByEmployeeAndMonthYear(payroll.getEmployeeId(), 
                payroll.getPaymentDate().getMonthValue(), payroll.getPaymentDate().getYear(), payroll.getId())) {
            return false;
        }
        boolean success = payrollDAO.update(payroll);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public boolean deletePayroll(int id) {
        SecurityUtil.requireAdmin();
        boolean success = payrollDAO.delete(id);
        if (success) {
            notifyChanged();
        }
        return success;
    }

    public int generatePayrollForMonth(int month, int year, List<com.emp.model.Employee> employees) {
        SecurityUtil.requireAdmin();
        int generatedCount = 0;
        java.time.LocalDate paymentDate = java.time.LocalDate.of(year, month, 1);
        paymentDate = paymentDate.withDayOfMonth(paymentDate.lengthOfMonth()); // Last day of month
        
        for (com.emp.model.Employee emp : employees) {
            if (!payrollDAO.existsByEmployeeAndMonthYear(emp.getId(), month, year, 0)) {
                Payroll payroll = new Payroll();
                payroll.setEmployeeId(emp.getId());
                payroll.setBasicSalary(emp.getSalary() != null ? emp.getSalary() : BigDecimal.ZERO);
                payroll.setBonus(BigDecimal.ZERO);
                payroll.setDeduction(BigDecimal.ZERO);
                payroll.setTax(BigDecimal.ZERO);
                payroll.setNetSalary(payroll.getBasicSalary());
                payroll.setPaymentDate(paymentDate);
                
                if (payrollDAO.save(payroll)) {
                    generatedCount++;
                }
            }
        }
        if (generatedCount > 0) {
            notifyChanged();
        }
        return generatedCount;
    }

    public BigDecimal calculateNetSalary(BigDecimal basicSalary, BigDecimal bonus, BigDecimal deduction, BigDecimal tax) {
        if (basicSalary == null) basicSalary = BigDecimal.ZERO;
        if (bonus == null) bonus = BigDecimal.ZERO;
        if (deduction == null) deduction = BigDecimal.ZERO;
        if (tax == null) tax = BigDecimal.ZERO;

        return basicSalary.add(bonus).subtract(deduction).subtract(tax);
    }
}
