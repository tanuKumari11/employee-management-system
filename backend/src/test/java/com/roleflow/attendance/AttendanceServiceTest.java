package com.roleflow.attendance;

import com.roleflow.common.ApiException;
import com.roleflow.employee.Employee;
import com.roleflow.employee.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AttendanceServiceTest {

    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);

    private final AttendanceRepository repository = mock(AttendanceRepository.class);
    private final Employee employee = new Employee("EMP001", "Asha", "Sales", Role.EMPLOYEE, BigDecimal.TEN, TODAY, "x");

    @BeforeEach
    void returnWhatWasSaved() {
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void firstTapChecksIn() {
        Attendance a = tapAt("09:05", null);
        assertEquals(LocalTime.of(9, 5), a.getCheckIn());
        assertNull(a.getCheckOut());
    }

    @Test
    void secondTapChecksOut() {
        Attendance a = tapAt("18:05", new Attendance(employee, TODAY, LocalTime.of(9, 5)));
        assertEquals(540, a.minutesWorked());
    }

    @Test
    void tappingTwiceByAccidentDoesNotCheckOut() {
        assertThrows(ApiException.class, () -> tapAt("09:05", new Attendance(employee, TODAY, LocalTime.of(9, 5))));
    }

    @Test
    void thirdTapIsRefused() {
        Attendance done = new Attendance(employee, TODAY, LocalTime.of(9, 5));
        done.checkOut(LocalTime.of(18, 0));
        assertThrows(ApiException.class, () -> tapAt("18:30", done));
    }

    @Test
    void twoTapsAtTheSameMomentGiveAClearMessage() {
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate day"));
        ApiException error = assertThrows(ApiException.class, () -> tapAt("09:05", null));
        assertEquals(409, error.getStatus().value());
    }

    private Attendance tapAt(String time, Attendance today) {
        when(repository.findByEmployeeIdAndWorkDate(any(), any())).thenReturn(Optional.ofNullable(today));
        Clock clock = Clock.fixed(TODAY.atTime(LocalTime.parse(time)).atZone(INDIA).toInstant(), INDIA);
        return new AttendanceService(repository, clock).tap(employee);
    }
}
