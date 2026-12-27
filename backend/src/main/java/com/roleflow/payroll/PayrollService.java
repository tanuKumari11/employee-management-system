package com.roleflow.payroll;

import com.roleflow.attendance.AttendanceRepository;
import com.roleflow.attendance.AttendanceRepository.DaysPresent;
import com.roleflow.common.ApiException;
import com.roleflow.employee.Employee;
import com.roleflow.employee.EmployeeRepository;
import com.roleflow.employee.Role;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PayrollService {

    private final PayslipRepository payslips;
    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final Clock clock;

    public PayrollService(PayslipRepository payslips, EmployeeRepository employees, AttendanceRepository attendance,
                          Clock clock) {
        this.payslips = payslips;
        this.employees = employees;
        this.attendance = attendance;
        this.clock = clock;
    }

    /**
     * Makes a payslip for every employee. Running it again corrects the same slips and never pays twice.
     * One transaction: either everybody gets a slip or nobody does.
     */
    @Transactional
    public List<Payslip> run(YearMonth month) {
        if (month.isAfter(YearMonth.now(clock))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This month has not started yet.");
        }
        Map<Long, Long> daysByEmployee = attendance.countDays(month.atDay(1), month.atEndOfMonth()).stream()
                .collect(Collectors.toMap(DaysPresent::getEmployeeId, DaysPresent::getDays));
        Map<Long, Payslip> existing = forMonth(month).stream()
                .collect(Collectors.toMap(p -> p.getEmployee().getId(), Function.identity()));

        List<Payslip> result = employees.findByActiveTrueAndRoleOrderByName(Role.EMPLOYEE).stream().map(e -> {
            Payslip slip = existing.getOrDefault(e.getId(), new Payslip(e, month));
            slip.calculate(daysByEmployee.getOrDefault(e.getId(), 0L));
            return slip;
        }).toList();
        return payslips.saveAll(result);
    }

    public List<Payslip> forMonth(YearMonth month) {
        return payslips.findByYearAndMonthOrderById(month.getYear(), month.getMonthValue());
    }

    public List<Payslip> of(Employee employee) {
        return payslips.findByEmployeeIdOrderByYearDescMonthDesc(employee.getId());
    }

    /** "Not found" also for someone else's slip, so nobody learns which IDs exist. */
    public Payslip find(Long id, Employee viewer) {
        return payslips.findWithEmployeeById(id)
                .filter(p -> viewer.getRole().isManager() || p.getEmployee().getId().equals(viewer.getId()))
                .orElseThrow(() -> ApiException.notFound("Payslip"));
    }
}
