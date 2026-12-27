package com.roleflow.security;

import com.roleflow.attendance.Attendance;
import com.roleflow.attendance.AttendanceRepository;
import com.roleflow.employee.Employee;
import com.roleflow.employee.EmployeeRepository;
import com.roleflow.employee.Role;
import com.roleflow.payroll.PayrollService;
import com.roleflow.payroll.PayslipRepository;
import com.roleflow.task.Priority;
import com.roleflow.task.Task;
import com.roleflow.task.TaskRepository;
import com.roleflow.task.TaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Prepares the database at the start. In demo mode it deletes everything and writes made-up people, so that
 * every visitor finds a clean office. Otherwise it only creates the first admin when there is nobody yet.
 */
@Component
public class DemoData implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoData.class);

    private final EmployeeRepository employees;
    private final AttendanceRepository attendance;
    private final TaskRepository tasks;
    private final PayslipRepository payslips;
    private final PayrollService payroll;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final boolean enabled;
    private final String adminPassword;

    public DemoData(EmployeeRepository employees, AttendanceRepository attendance, TaskRepository tasks,
                    PayslipRepository payslips, PayrollService payroll, PasswordEncoder passwordEncoder, Clock clock,
                    @Value("${app.demo-enabled}") boolean demoEnabled,
                    @Value("${spring.datasource.url}") String databaseUrl,
                    @Value("${app.admin-password}") String adminPassword) {
        this.employees = employees;
        this.attendance = attendance;
        this.tasks = tasks;
        this.payslips = payslips;
        this.payroll = payroll;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.enabled = demoEnabled || databaseUrl.startsWith("jdbc:h2:mem:"); // that one starts empty every time
        this.adminPassword = adminPassword;
    }

    public boolean isEnabled() {
        return enabled;
    }

    static String codeFor(Role role) {
        return switch (role) {
            case ADMIN -> "AD001";
            case HR -> "HR001";
            case EMPLOYEE -> "EMP001";
        };
    }

    @Override
    public void run(ApplicationArguments args) {
        if (enabled) {
            log.warn("Demo mode: deleting all data and adding samples");
            fillWithSamples();
        } else if (employees.count() == 0 && !adminPassword.isBlank()) {
            employees.save(new Employee("AD001", "Admin", "Management", Role.ADMIN, BigDecimal.ZERO,
                    LocalDate.now(clock), passwordEncoder.encode(adminPassword)));
        }
    }

    private void fillWithSamples() {
        payslips.deleteAllInBatch(); // children first, because of the foreign keys
        tasks.deleteAllInBatch();
        attendance.deleteAllInBatch();
        employees.deleteAllInBatch();

        LocalDate today = LocalDate.now(clock);
        // Nobody knows this password. Visitors use the demo buttons instead.
        String password = passwordEncoder.encode(UUID.randomUUID().toString());
        Employee admin = person("AD001", "Rahul Sharma", "Management", Role.ADMIN, 90_000, today, password);
        Employee hr = person("HR001", "Kavita Rao", "Human Resources", Role.HR, 55_000, today, password);
        List<Employee> staff = List.of(
                person("EMP001", "Rohit Gupta", "Development", Role.EMPLOYEE, 42_000, today, password),
                person("EMP002", "Priya Singh", "Marketing", Role.EMPLOYEE, 36_000, today, password),
                person("EMP003", "Amit Patel", "Sales", Role.EMPLOYEE, 34_500, today, password),
                person("EMP004", "Sneha Reddy", "Design", Role.EMPLOYEE, 40_000, today, password),
                person("EMP005", "Imran Khan", "Development", Role.EMPLOYEE, 48_000, today, password),
                person("EMP006", "Neha Joshi", "Sales", Role.EMPLOYEE, 31_000, today, password),
                person("EMP007", "Arjun Nair", "Development", Role.EMPLOYEE, 52_000, today, password),
                person("EMP008", "Fatima Sheikh", "Design", Role.EMPLOYEE, 38_000, today, password));

        List<Employee> everyone = new ArrayList<>(staff);
        everyone.add(admin);
        everyone.add(hr);
        attendance.saveAll(sampleDays(everyone, today));
        tasks.saveAll(sampleTasks(staff, hr, admin, today));
        payroll.run(YearMonth.from(today).minusMonths(1));
    }

    private Employee person(String code, String name, String department, Role role, int salary, LocalDate today,
                            String passwordHash) {
        return employees.save(new Employee(code, name, department, role, BigDecimal.valueOf(salary),
                today.minusYears(1), passwordHash));
    }

    /** Weekdays from the start of last month until yesterday. Today stays empty, so a visitor can tap in. */
    private static List<Attendance> sampleDays(List<Employee> everyone, LocalDate today) {
        Random random = new Random(7); // the same number gives the same sample every time
        List<Attendance> result = new ArrayList<>();
        for (LocalDate day = today.minusMonths(1).withDayOfMonth(1); day.isBefore(today); day = day.plusDays(1)) {
            if (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }
            for (Employee e : everyone) {
                if (random.nextInt(9) == 0) {
                    continue; // absent
                }
                Attendance a = new Attendance(e, day, LocalTime.of(9, 0).plusMinutes(random.nextInt(50)));
                a.checkOut(LocalTime.of(17, 45).plusMinutes(random.nextInt(75)));
                result.add(a);
            }
        }
        return result;
    }

    private static List<Task> sampleTasks(List<Employee> staff, Employee hr, Employee admin, LocalDate today) {
        return List.of(
                task("Fix the login page on mobile", staff.get(0), admin, today.plusDays(1), Priority.HIGH, TaskStatus.IN_PROGRESS),
                task("Write tests for the invoice module", staff.get(0), admin, today.plusDays(4), Priority.NORMAL, TaskStatus.OPEN),
                task("Update the home page text", staff.get(0), hr, today.minusDays(3), Priority.LOW, TaskStatus.COMPLETED),
                task("Plan the January newsletter", staff.get(1), hr, today.plusDays(6), Priority.NORMAL, TaskStatus.OPEN),
                task("Call the ten new leads", staff.get(2), hr, today.minusDays(1), Priority.HIGH, TaskStatus.IN_PROGRESS),
                task("New icons for the mobile app", staff.get(3), admin, today.plusDays(3), Priority.NORMAL, TaskStatus.IN_PROGRESS),
                task("Move the database backup to night", staff.get(4), admin, today.plusDays(2), Priority.HIGH, TaskStatus.OPEN),
                task("Send the price list to partners", staff.get(5), hr, today.minusDays(5), Priority.NORMAL, TaskStatus.COMPLETED));
    }

    private static Task task(String title, Employee to, Employee by, LocalDate due, Priority priority, TaskStatus status) {
        Task task = new Task(title, to, by, due, priority);
        task.setStatus(status);
        return task;
    }
}
