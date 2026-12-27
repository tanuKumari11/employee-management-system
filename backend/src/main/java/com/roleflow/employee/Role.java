package com.roleflow.employee;

public enum Role {
    /** Can do everything. */
    ADMIN,
    /** Manages employees, but not admins or other HR staff. */
    HR,
    /** Sees only their own attendance, tasks and payslips. */
    EMPLOYEE;

    public boolean isManager() {
        return this != EMPLOYEE;
    }

    /** An admin manages everyone. HR manages employees only. */
    public boolean canManage(Role other) {
        return this == ADMIN || (this == HR && other == EMPLOYEE);
    }
}
