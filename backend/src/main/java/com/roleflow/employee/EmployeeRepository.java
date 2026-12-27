package com.roleflow.employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    interface DepartmentCount {
        String getDepartment();

        long getPeople();
    }

    Optional<Employee> findByCode(String code);

    List<Employee> findByActiveTrueAndRoleOrderByName(Role role);

    long countByActiveTrue();

    /** @param words the search text between two % signs; "%%" finds everyone */
    @Query("select e from Employee e where e.active = true and (lower(e.name) like :words escape '!' "
            + "or lower(e.code) like :words escape '!' or lower(e.department) like :words escape '!') order by e.name")
    Page<Employee> search(@Param("words") String words, Pageable pageable);

    @Query("select e.department as department, count(e) as people from Employee e where e.active = true "
            + "group by e.department order by count(e) desc, e.department")
    List<DepartmentCount> countByDepartment();
}
