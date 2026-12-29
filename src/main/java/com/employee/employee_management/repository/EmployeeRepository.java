package com.employee.employee_management.repository;

import com.employee.employee_management.dto.response.DepartmentEmployeeCountResponse;
import com.employee.employee_management.dto.response.PagedResponse;
import com.employee.employee_management.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmail(String email);
    Optional<Employee> findByEmail(String email);

    @Query("""
    SELECT e
    FROM Employee e
    JOIN e.department d
    WHERE
        (:name = '' OR
            LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
            OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :name, '%'))
        )
        AND
        (:email = '' OR
            LOWER(e.email) LIKE LOWER(CONCAT('%', :email, '%'))
        )
        AND
        (:department = '' OR
            LOWER(d.name) LIKE LOWER(CONCAT('%', :department, '%'))
        )
    """)
    Page<Employee> searchEmployees(
            @Param("name") String name,
            @Param("email") String email,
            @Param("department") String department,
            Pageable pageable
    );

    @Query("""
    SELECT new com.employee.employee_management.dto.response.DepartmentEmployeeCountResponse(
        d.id,
        d.name,
        COUNT(e)
    )
    FROM Department d
    LEFT JOIN d.employees e
    GROUP BY d.id, d.name
    ORDER BY d.name ASC
    """)
    Page<DepartmentEmployeeCountResponse> getDepartmentWiseEmployeeCount(Pageable pageable);
}
