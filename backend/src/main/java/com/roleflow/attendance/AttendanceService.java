package com.roleflow.attendance;

import com.roleflow.common.ApiException;
import com.roleflow.employee.Employee;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private final AttendanceRepository attendance;
    private final Clock clock;

    public AttendanceService(AttendanceRepository attendance, Clock clock) {
        this.attendance = attendance;
        this.clock = clock;
    }

    /** Works like the card reader at the door: the first tap checks in, the second tap checks out. */
    public Attendance tap(Employee employee) {
        LocalTime now = LocalTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        Optional<Attendance> today = today(employee);
        if (today.isEmpty()) {
            try {
                return attendance.saveAndFlush(new Attendance(employee, LocalDate.now(clock), now));
            } catch (DataIntegrityViolationException e) {
                // Two taps at the same moment. The unique constraint kept only one of them.
                throw new ApiException(HttpStatus.CONFLICT, "You are already checked in.");
            }
        }
        Attendance record = today.get();
        if (record.getCheckOut() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "You have finished for today.");
        }
        if (now.isBefore(record.getCheckIn().plusMinutes(1))) {
            throw new ApiException(HttpStatus.CONFLICT, "You just checked in. Wait a minute before checking out.");
        }
        record.checkOut(now);
        return attendance.save(record);
    }

    public Optional<Attendance> today(Employee employee) {
        return attendance.findByEmployeeIdAndWorkDate(employee.getId(), LocalDate.now(clock));
    }

    /** Managers see everyone. An employee sees only their own days. */
    public List<Attendance> month(YearMonth month, Employee viewer) {
        LocalDate from = month.atDay(1);
        LocalDate to = month.atEndOfMonth();
        return viewer.getRole().isManager()
                ? attendance.findByWorkDateBetweenOrderByWorkDateDescCheckInAsc(from, to)
                : attendance.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(viewer.getId(), from, to);
    }
}
