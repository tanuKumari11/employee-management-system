package com.roleflow.dashboard;

import com.roleflow.attendance.AttendanceRepository;
import com.roleflow.attendance.AttendanceRepository.DayCount;
import com.roleflow.employee.CurrentEmployee;
import com.roleflow.employee.Employee;
import com.roleflow.employee.EmployeeRepository;
import com.roleflow.payroll.SalaryCalculator;
import com.roleflow.task.TaskRepository;
import com.roleflow.task.TaskStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
public class DashboardController {

    public record Day(LocalDate date, long people) {
    }

    public record Department(String name, long people) {
    }

    /** company is null for employees, because the numbers of the whole office are not their business. */
    public record Dashboard(LocalDate today, long myDaysThisMonth, long myOpenTasks, BigDecimal mySalarySoFar,
                            Company company) {
    }

    public record Company(long people, long presentToday, long openTasks, List<Day> lastDays,
                          List<Department> departments) {
    }

    private static final int DAYS_SHOWN = 14;

    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final TaskRepository tasks;
    private final CurrentEmployee current;
    private final Clock clock;

    public DashboardController(EmployeeRepository employees, AttendanceRepository attendance, TaskRepository tasks,
                               CurrentEmployee current, Clock clock) {
        this.employees = employees;
        this.attendance = attendance;
        this.tasks = tasks;
        this.current = current;
        this.clock = clock;
    }

    @GetMapping("/api/dashboard")
    public Dashboard dashboard(Authentication login) {
        Employee me = current.from(login);
        LocalDate today = LocalDate.now(clock);
        long days = attendance.countByEmployeeIdAndWorkDateBetween(me.getId(), today.withDayOfMonth(1), today);
        return new Dashboard(today, days, tasks.countByAssigneeIdAndStatusNot(me.getId(), TaskStatus.COMPLETED),
                SalaryCalculator.netSalary(me.getMonthlySalary(), days),
                me.getRole().isManager() ? company(today) : null);
    }

    private Company company(LocalDate today) {
        LocalDate from = today.minusDays(DAYS_SHOWN - 1);
        Map<LocalDate, Long> counts = attendance.countPeople(from, today).stream()
                .collect(Collectors.toMap(DayCount::getDay, DayCount::getPeople));
        // The database leaves out days when nobody came. The chart needs them as zero.
        List<Day> lastDays = Stream.iterate(from, d -> d.plusDays(1)).limit(DAYS_SHOWN)
                .map(d -> new Day(d, counts.getOrDefault(d, 0L))).toList();
        List<Department> departments = employees.countByDepartment().stream()
                .map(d -> new Department(d.getDepartment(), d.getPeople())).toList();
        return new Company(employees.countByActiveTrue(), counts.getOrDefault(today, 0L),
                tasks.countByStatusNot(TaskStatus.COMPLETED), lastDays, departments);
    }
}
