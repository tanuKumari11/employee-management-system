package com.roleflow.employee;

import org.junit.jupiter.api.Test;

import static com.roleflow.employee.Role.*;
import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void adminManagesEveryoneAndHrManagesEmployeesOnly() {
        assertTrue(ADMIN.canManage(ADMIN));
        assertTrue(ADMIN.canManage(HR));
        assertTrue(HR.canManage(EMPLOYEE));
        assertFalse(HR.canManage(HR));
        assertFalse(HR.canManage(ADMIN));
        assertFalse(EMPLOYEE.canManage(EMPLOYEE));
    }
}
