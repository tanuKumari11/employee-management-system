package com.roleflow.employee;

import com.roleflow.employee.EmployeeService.Details;
import com.roleflow.employee.EmployeeService.NewEmployee;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    // Records are sent as JSON, never the entity, so the password hash cannot leak by accident.
    public record EmployeeView(Long id, String code, String name, String department, Role role,
                               BigDecimal monthlySalary, LocalDate joinedOn) {
        public static EmployeeView of(Employee e) {
            return new EmployeeView(e.getId(), e.getCode(), e.getName(), e.getDepartment(), e.getRole(),
                    e.getMonthlySalary(), e.getJoinedOn());
        }
    }

    public record EmployeePage(List<EmployeeView> employees, int page, int totalPages, long total) {
    }

    public record DetailsRequest(
            @NotBlank @Size(max = 80) String name,
            @NotBlank @Size(max = 50) String department,
            @NotNull Role role,
            @NotNull @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal monthlySalary) {
        Details toDetails() {
            return new Details(name, department, role, monthlySalary);
        }
    }

    // BCrypt reads at most 72 bytes, so longer passwords are not accepted
    public record AddRequest(
            @NotNull @Pattern(regexp = "[A-Za-z]{2,5}[0-9]{1,6}", message = "must look like EMP005") String code,
            @NotNull @Size(min = 8, max = 72) String password,
            @NotNull @Valid DetailsRequest details) {
    }

    public record PasswordRequest(@NotNull @Size(max = 72) String oldPassword,
                                  @NotNull @Size(min = 8, max = 72) String newPassword) {
    }

    private final EmployeeService service;
    private final CurrentEmployee current;

    public EmployeeController(EmployeeService service, CurrentEmployee current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping("/me")
    public EmployeeView me(Authentication login) {
        return EmployeeView.of(current.from(login));
    }

    @PostMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody PasswordRequest request, Authentication login) {
        service.changePassword(current.from(login).getId(), request.oldPassword(), request.newPassword());
    }

    @GetMapping("/employees")
    public EmployeePage search(@RequestParam(name = "search", defaultValue = "") String search,
                               @RequestParam(name = "page", defaultValue = "0") int page) {
        Page<Employee> found = service.search(search, page);
        return new EmployeePage(found.getContent().stream().map(EmployeeView::of).toList(),
                found.getNumber(), found.getTotalPages(), found.getTotalElements());
    }

    @PostMapping("/employees")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeView add(@Valid @RequestBody AddRequest r, Authentication login) {
        NewEmployee request = new NewEmployee(r.code(), r.password(), r.details().toDetails());
        return EmployeeView.of(service.add(request, current.from(login)));
    }

    @PutMapping("/employees/{id}")
    public EmployeeView update(@PathVariable("id") Long id, @Valid @RequestBody DetailsRequest request, Authentication login) {
        return EmployeeView.of(service.update(id, request.toDetails(), current.from(login)));
    }

    @DeleteMapping("/employees/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable("id") Long id, Authentication login) {
        service.remove(id, current.from(login));
    }
}
