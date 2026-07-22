package com.emp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payroll {
    private int id;
    private int employeeId;
    private BigDecimal basicSalary;
    private BigDecimal bonus;
    private BigDecimal deduction;
    private BigDecimal tax;
    private BigDecimal netSalary;
    private LocalDate paymentDate;

    // Additional field for display
    private String employeeName;
    private String departmentName;
    private String positionName;

    public Payroll() {}

    public Payroll(int id, int employeeId, BigDecimal basicSalary, BigDecimal bonus,
                  BigDecimal deduction, BigDecimal tax, BigDecimal netSalary, LocalDate paymentDate) {
        this.id = id;
        this.employeeId = employeeId;
        this.basicSalary = basicSalary;
        this.bonus = bonus;
        this.deduction = deduction;
        this.tax = tax;
        this.netSalary = netSalary;
        this.paymentDate = paymentDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public BigDecimal getBasicSalary() { return basicSalary; }
    public void setBasicSalary(BigDecimal basicSalary) { this.basicSalary = basicSalary; }

    public BigDecimal getBonus() { return bonus; }
    public void setBonus(BigDecimal bonus) { this.bonus = bonus; }

    public BigDecimal getDeduction() { return deduction; }
    public void setDeduction(BigDecimal deduction) { this.deduction = deduction; }

    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }

    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal netSalary) { this.netSalary = netSalary; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }
}
