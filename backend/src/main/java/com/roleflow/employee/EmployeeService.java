package com.roleflow.employee;

import com.roleflow.common.ApiException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;

@Service
public class EmployeeService {

    public record NewEmployee(String code, String password, Details details) {
    }

    public record Details(String name, String department, Role role, BigDecimal monthlySalary) {
    }

    private static final int PAGE_SIZE = 10;

    private final EmployeeRepository employees;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public EmployeeService(EmployeeRepository employees, PasswordEncoder passwordEncoder, Clock clock) {
        this.employees = employees;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    public Page<Employee> search(String text, int page) {
        // In SQL, % and _ mean "anything". A person who types them wants the real letters.
        String escaped = text.trim().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return employees.search("%" + escaped + "%", PageRequest.of(Math.max(page, 0), PAGE_SIZE));
    }

    /** Not @Transactional: the broken unique constraint must be caught after the save has been rolled back. */
    public Employee add(NewEmployee request, Employee by) {
        Details d = request.details();
        requireCanManage(by, d.role());
        String code = request.code().toUpperCase(Locale.ROOT);
        try {
            return employees.saveAndFlush(new Employee(code, d.name().trim(), d.department().trim(), d.role(),
                    d.monthlySalary(), LocalDate.now(clock), passwordEncoder.encode(request.password())));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "Employee ID " + code + " is already used.");
        }
    }

    @Transactional
    public Employee update(Long id, Details d, Employee by) {
        Employee employee = find(id);
        requireCanManage(by, employee.getRole());
        requireCanManage(by, d.role()); // HR must not turn an employee into an admin
        if (employee.getId().equals(by.getId()) && d.role() != by.getRole()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot change your own role.");
        }
        employee.update(d.name().trim(), d.department().trim(), d.role(), d.monthlySalary());
        return employee;
    }

    @Transactional
    public void remove(Long id, Employee by) {
        Employee employee = find(id);
        if (employee.getId().equals(by.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot remove yourself.");
        }
        requireCanManage(by, employee.getRole());
        employee.deactivate();
    }

    @Transactional
    public void changePassword(Long id, String oldPassword, String newPassword) {
        Employee employee = find(id);
        if (!passwordEncoder.matches(oldPassword, employee.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The old password is wrong.");
        }
        employee.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    public Employee find(Long id) {
        return employees.findById(id).filter(Employee::isActive).orElseThrow(() -> ApiException.notFound("Employee"));
    }

    private static void requireCanManage(Employee by, Role role) {
        if (!by.getRole().canManage(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "HR can manage employees only.");
        }
    }
}
