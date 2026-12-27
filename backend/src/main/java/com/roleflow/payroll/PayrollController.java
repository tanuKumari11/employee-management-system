package com.roleflow.payroll;

import com.roleflow.employee.CurrentEmployee;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PayrollController {

    public record PayslipView(Long id, String code, String name, String department, String month,
                              BigDecimal monthlySalary, long daysPresent, BigDecimal netSalary) {
        static PayslipView of(Payslip p) {
            return new PayslipView(p.getId(), p.getEmployee().getCode(), p.getEmployee().getName(),
                    p.getEmployee().getDepartment(), p.getMonth().toString(), p.getMonthlySalary(),
                    p.getDaysPresent(), p.getNetSalary());
        }
    }

    private final PayrollService service;
    private final PayslipPdf pdf;
    private final CurrentEmployee current;

    public PayrollController(PayrollService service, PayslipPdf pdf, CurrentEmployee current) {
        this.service = service;
        this.pdf = pdf;
        this.current = current;
    }

    /** Managers only, see SecurityConfig. */
    @PostMapping("/payroll/{month}")
    public List<PayslipView> run(@PathVariable("month") YearMonth month, Authentication login) {
        current.from(login);
        return service.run(month).stream().map(PayslipView::of).toList();
    }

    @GetMapping("/payroll/{month}")
    public List<PayslipView> month(@PathVariable("month") YearMonth month) {
        return service.forMonth(month).stream().map(PayslipView::of).toList();
    }

    @GetMapping("/payslips")
    public List<PayslipView> mine(Authentication login) {
        return service.of(current.from(login)).stream().map(PayslipView::of).toList();
    }

    @GetMapping("/payslips/{id}/pdf")
    public ResponseEntity<byte[]> download(@PathVariable("id") Long id, Authentication login) {
        Payslip slip = service.find(id, current.from(login));
        String file = "payslip-" + slip.getEmployee().getCode() + "-" + slip.getMonth() + ".pdf";
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file + "\"")
                .body(pdf.create(slip));
    }
}
