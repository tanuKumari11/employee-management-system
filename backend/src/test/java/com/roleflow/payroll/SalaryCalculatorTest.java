package com.roleflow.payroll;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.roleflow.payroll.SalaryCalculator.netSalary;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SalaryCalculatorTest {

    @Test
    void paysForTheDaysPresent() {
        assertEquals(new BigDecimal("20000.00"), netSalary(new BigDecimal("30000"), 20));
        assertEquals(new BigDecimal("0.00"), netSalary(new BigDecimal("30000"), 0));
    }

    @Test
    void neverPaysMoreThanOneMonth() {
        assertEquals(new BigDecimal("31000.00"), netSalary(new BigDecimal("31000"), 31));
    }

    /** 10000 / 30 = 333.33, and 333.33 x 30 = 9999.90. Dividing last gives the full 10000. */
    @Test
    void doesNotLosePaiseByRoundingTooEarly() {
        assertEquals(new BigDecimal("10000.00"), netSalary(new BigDecimal("10000"), 30));
    }
}
