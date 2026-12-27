package com.roleflow.attendance;

import com.roleflow.employee.CurrentEmployee;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    public record AttendanceView(Long id, String code, String name, LocalDate date, LocalTime checkIn,
                                 LocalTime checkOut, long minutesWorked) {
        static AttendanceView of(Attendance a) {
            return new AttendanceView(a.getId(), a.getEmployee().getCode(), a.getEmployee().getName(), a.getWorkDate(),
                    a.getCheckIn(), a.getCheckOut(), a.minutesWorked());
        }
    }

    /** Times are null when the person has not tapped yet. */
    public record Today(LocalTime checkIn, LocalTime checkOut) {
    }

    private final AttendanceService service;
    private final CurrentEmployee current;

    public AttendanceController(AttendanceService service, CurrentEmployee current) {
        this.service = service;
        this.current = current;
    }

    @PostMapping("/tap")
    public Today tap(Authentication login) {
        Attendance a = service.tap(current.from(login));
        return new Today(a.getCheckIn(), a.getCheckOut());
    }

    @GetMapping("/today")
    public Today today(Authentication login) {
        return service.today(current.from(login)).map(a -> new Today(a.getCheckIn(), a.getCheckOut()))
                .orElse(new Today(null, null));
    }

    /** @param month for example 2026-12 */
    @GetMapping
    public List<AttendanceView> month(@RequestParam("month") YearMonth month, Authentication login) {
        return service.month(month, current.from(login)).stream().map(AttendanceView::of).toList();
    }
}
