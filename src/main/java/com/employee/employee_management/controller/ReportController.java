package com.employee.employee_management.controller;

import com.employee.employee_management.dto.response.DepartmentEmployeeCountResponse;
import com.employee.employee_management.dto.response.EmployeeCountResponse;
import com.employee.employee_management.dto.response.PagedResponse;
import com.employee.employee_management.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/employees/count")
    public EmployeeCountResponse getTotalEmployeeCount() {
        return reportService.getTotalEmployeeCount();
    }

    @GetMapping("/employees/department-wise")
    public PagedResponse<DepartmentEmployeeCountResponse> getDepartmentWiseEmployeeCount(@PageableDefault(size = 10, direction = Sort.Direction.ASC,sort = "name" )
                                                                                             Pageable pageable) {
        return PagedResponse.from(reportService.getDepartmentWiseEmployeeCount(pageable));
    }
}