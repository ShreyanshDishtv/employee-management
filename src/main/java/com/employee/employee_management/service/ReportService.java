package com.employee.employee_management.service;

import com.employee.employee_management.dto.response.DepartmentEmployeeCountResponse;
import com.employee.employee_management.dto.response.EmployeeCountResponse;
import com.employee.employee_management.dto.response.PagedResponse;
import com.employee.employee_management.repository.DepartmentRepository;
import com.employee.employee_management.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class ReportService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public ReportService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public EmployeeCountResponse getTotalEmployeeCount() {
        return new EmployeeCountResponse(employeeRepository.count());
    }

    @Transactional(readOnly = true)
    public Page<DepartmentEmployeeCountResponse> getDepartmentWiseEmployeeCount(Pageable pageable) {
        return employeeRepository.getDepartmentWiseEmployeeCount(pageable);
    }
}