package com.roleflow.employee;

import com.roleflow.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Finds who is logged in. Reads the database every time, so someone who was removed is locked out at once. */
@Component
public class CurrentEmployee {

    private final EmployeeRepository employees;

    public CurrentEmployee(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee from(Authentication login) {
        return employees.findByCode(login.getName()).filter(Employee::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Your account is not active."));
    }
}
