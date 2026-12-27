package com.roleflow.employee;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The number on the ID card, for example EMP001. Also the login name. */
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 50)
    private String department;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "staff_role", nullable = false, length = 20)
    private Role role;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlySalary;

    @Column(nullable = false)
    private LocalDate joinedOn;

    @Column(nullable = false, length = 100)
    private String passwordHash;

    /** People who leave are switched off, not deleted, because their old payslips must stay. */
    @Column(nullable = false)
    private boolean active = true;

    /** Optimistic locking: if two people edit at once, the second save fails. */
    @Version
    private long version;

    protected Employee() {
        // needed by JPA
    }

    public Employee(String code, String name, String department, Role role, BigDecimal monthlySalary,
                    LocalDate joinedOn, String passwordHash) {
        this.code = code;
        this.joinedOn = joinedOn;
        this.passwordHash = passwordHash;
        update(name, department, role, monthlySalary);
    }

    public final void update(String name, String department, Role role, BigDecimal monthlySalary) {
        this.name = name;
        this.department = department;
        this.role = role;
        this.monthlySalary = monthlySalary;
    }

    public void deactivate() {
        this.active = false;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public Role getRole() {
        return role;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    public LocalDate getJoinedOn() {
        return joinedOn;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isActive() {
        return active;
    }
}
