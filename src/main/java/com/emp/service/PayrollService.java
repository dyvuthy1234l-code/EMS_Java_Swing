package com.emp.service;

import com.emp.dao.PayrollDAO;
import com.emp.model.Payroll;

import java.math.BigDecimal;
import java.util.List;

public class PayrollService {
    private PayrollDAO payrollDAO = new PayrollDAO();

    public List<Payroll> getAllPayroll() {
        return payrollDAO.findAll();
    }

    public Payroll getPayrollById(int id) {
        return payrollDAO.findById(id);
    }

    public boolean savePayroll(Payroll payroll) {
        return payrollDAO.save(payroll);
    }

    public boolean updatePayroll(Payroll payroll) {
        return payrollDAO.update(payroll);
    }

    public boolean deletePayroll(int id) {
        return payrollDAO.delete(id);
    }

    public BigDecimal calculateNetSalary(BigDecimal basicSalary, BigDecimal bonus, BigDecimal deduction, BigDecimal tax) {
        if (basicSalary == null) basicSalary = BigDecimal.ZERO;
        if (bonus == null) bonus = BigDecimal.ZERO;
        if (deduction == null) deduction = BigDecimal.ZERO;
        if (tax == null) tax = BigDecimal.ZERO;

        return basicSalary.add(bonus).subtract(deduction).subtract(tax);
    }
}
