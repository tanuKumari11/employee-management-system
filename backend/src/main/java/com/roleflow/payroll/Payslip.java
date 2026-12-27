package com.roleflow.payroll;

import com.roleflow.employee.Employee;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Salary of one person for one month. It keeps a copy of the salary, so a later raise does not change old slips. */
@Entity
@Table(name = "payslips", uniqueConstraints =
        @UniqueConstraint(name = "uk_payslip_month", columnNames = {"employee_id", "pay_year", "pay_month"}))
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "pay_year", nullable = false)
    private int year;

    @Column(name = "pay_month", nullable = false)
    private int month;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlySalary;

    @Column(nullable = false)
    private long daysPresent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal netSalary;

    protected Payslip() {
        // needed by JPA
    }

    public Payslip(Employee employee, YearMonth month) {
        this.employee = employee;
        this.year = month.getYear();
        this.month = month.getMonthValue();
    }

    public void calculate(long daysPresent) {
        this.monthlySalary = employee.getMonthlySalary();
        this.daysPresent = daysPresent;
        this.netSalary = SalaryCalculator.netSalary(monthlySalary, daysPresent);
    }

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public YearMonth getMonth() {
        return YearMonth.of(year, month);
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    public long getDaysPresent() {
        return daysPresent;
    }

    public BigDecimal getNetSalary() {
        return netSalary;
    }
}
