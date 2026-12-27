package com.roleflow.attendance;

import com.roleflow.employee.Employee;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** One working day of one person. The unique constraint makes a second check-in on the same day impossible. */
@Entity
@Table(name = "attendance",
        uniqueConstraints = @UniqueConstraint(name = "uk_attendance_day", columnNames = {"employee_id", "work_date"}),
        indexes = @Index(name = "idx_attendance_date", columnList = "work_date"))
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(nullable = false)
    private LocalTime checkIn;

    private LocalTime checkOut;

    protected Attendance() {
        // needed by JPA
    }

    public Attendance(Employee employee, LocalDate workDate, LocalTime checkIn) {
        this.employee = employee;
        this.workDate = workDate;
        this.checkIn = checkIn;
    }

    public void checkOut(LocalTime time) {
        this.checkOut = time;
    }

    /** Zero until the person checks out. */
    public long minutesWorked() {
        return checkOut == null ? 0 : Math.max(0, Duration.between(checkIn, checkOut).toMinutes());
    }

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public LocalTime getCheckIn() {
        return checkIn;
    }

    public LocalTime getCheckOut() {
        return checkOut;
    }
}
