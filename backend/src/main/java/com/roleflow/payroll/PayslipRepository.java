package com.roleflow.payroll;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {

    @EntityGraph(attributePaths = "employee")
    List<Payslip> findByYearAndMonthOrderById(int year, int month);

    @EntityGraph(attributePaths = "employee")
    List<Payslip> findByEmployeeIdOrderByYearDescMonthDesc(Long employeeId);

    @EntityGraph(attributePaths = "employee")
    Optional<Payslip> findWithEmployeeById(Long id);
}
