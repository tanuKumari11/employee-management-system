package com.roleflow.attendance;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    interface DaysPresent {
        Long getEmployeeId();

        long getDays();
    }

    interface DayCount {
        LocalDate getDay();

        long getPeople();
    }

    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    /** The entity graph loads the employees in the same query, so there is no extra query for each row. */
    @EntityGraph(attributePaths = "employee")
    List<Attendance> findByWorkDateBetweenOrderByWorkDateDescCheckInAsc(LocalDate from, LocalDate to);

    @EntityGraph(attributePaths = "employee")
    List<Attendance> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(Long employeeId, LocalDate from, LocalDate to);

    long countByEmployeeIdAndWorkDateBetween(Long employeeId, LocalDate from, LocalDate to);

    /** Days present for everyone with one query. Payroll would otherwise ask once per person. */
    @Query("select a.employee.id as employeeId, count(a) as days from Attendance a "
            + "where a.workDate between :from and :to group by a.employee.id")
    List<DaysPresent> countDays(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("select a.workDate as day, count(a) as people from Attendance a "
            + "where a.workDate between :from and :to group by a.workDate")
    List<DayCount> countPeople(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
