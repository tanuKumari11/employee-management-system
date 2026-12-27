package com.roleflow.security;

import com.roleflow.common.ApiException;
import com.roleflow.common.RateLimiter;
import com.roleflow.employee.Employee;
import com.roleflow.employee.EmployeeController.EmployeeView;
import com.roleflow.employee.EmployeeRepository;
import com.roleflow.employee.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(@NotBlank @Size(max = 20) String code, @NotBlank @Size(max = 72) String password) {
    }

    public record DemoRequest(@NotNull Role role) {
    }

    public record LoginResponse(String token, EmployeeView employee) {
    }

    private final EmployeeRepository employees;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final RateLimiter loginLimiter;
    private final DemoData demoData;

    public AuthController(EmployeeRepository employees, PasswordEncoder passwordEncoder, TokenService tokens,
                          RateLimiter loginLimiter, DemoData demoData) {
        this.employees = employees;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.loginLimiter = loginLimiter;
        this.demoData = demoData;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        if (!loginLimiter.allow(http.getRemoteAddr())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Please wait one minute.");
        }
        Employee employee = employees.findByCode(request.code().trim().toUpperCase(Locale.ROOT))
                .filter(Employee::isActive)
                .filter(e -> passwordEncoder.matches(request.password(), e.getPasswordHash()))
                // Same message for a wrong ID and a wrong password, so nobody can guess IDs
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong employee ID or password."));
        return response(employee);
    }

    /** One click for visitors. Works only when the app runs with sample data. */
    @PostMapping("/demo")
    public LoginResponse demo(@Valid @RequestBody DemoRequest request) {
        if (!demoData.isEnabled()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Demo login is switched off.");
        }
        Employee employee = employees.findByCode(DemoData.codeFor(request.role())).filter(Employee::isActive)
                .orElseThrow(() -> ApiException.notFound("The demo user"));
        return response(employee);
    }

    private LoginResponse response(Employee e) {
        return new LoginResponse(tokens.createToken(e.getCode(), e.getRole()), EmployeeView.of(e));
    }
}
