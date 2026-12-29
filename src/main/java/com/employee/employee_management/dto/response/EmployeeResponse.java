package com.employee.employee_management.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        BigDecimal salary,
        LocalDate joiningDate,
        DepartmentResponse department
) {}
