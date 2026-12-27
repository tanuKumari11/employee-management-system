package com.roleflow.payroll;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Net salary = monthly salary / 30 x days present. Plain Java, so it can be tested without Spring. */
public final class SalaryCalculator {

    /** Every month counts as 30 days, as many Indian offices do. */
    public static final int DAYS_IN_MONTH = 30;

    private SalaryCalculator() {
    }

    /** Multiplies before dividing. Rounding the daily rate first would lose a few paise every day. */
    public static BigDecimal netSalary(BigDecimal monthlySalary, long daysPresent) {
        long paidDays = Math.max(0, Math.min(daysPresent, DAYS_IN_MONTH)); // 31 days of work still earn one month
        return monthlySalary.multiply(BigDecimal.valueOf(paidDays))
                .divide(BigDecimal.valueOf(DAYS_IN_MONTH), 2, RoundingMode.HALF_UP);
    }
}
