package com.employee.employee_management.dto.response;

public record DepartmentEmployeeCountResponse(
        Long departmentId,
        String departmentName,
        Long employeeCount
) {}