package com.employee.employee_management.controller;


import com.employee.employee_management.dto.request.EmployeeRequest;
import com.employee.employee_management.dto.response.EmployeeResponse;
import com.employee.employee_management.dto.response.PagedResponse;
import com.employee.employee_management.entity.Employee;
import com.employee.employee_management.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public PagedResponse<EmployeeResponse> getAllEmployees(@PageableDefault(
            size = 10, sort = "firstName",direction = Sort.Direction.ASC) Pageable pageable){
        return PagedResponse.from(
                employeeService.getAllEmployees(pageable)
        );
    }

   /* @PostMapping
    public Employee createEmployee(@RequestBody Employee employee){
        return employeeService.createEmployee(employee);
    }*/

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeRequest employeeRequest){
        EmployeeResponse response =
                employeeService.createEmployee(employeeRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public EmployeeResponse updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        return employeeService.updateEmployee(id, request);
    }
    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable("id") Long id){
        return employeeService.getEmployeeById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable("id") Long id){
         employeeService.deleteEmployee(id);
    }

    @GetMapping("/search")
    public PagedResponse<EmployeeResponse> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String department,
            @PageableDefault(size = 10, sort = "firstName",
                    direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return PagedResponse.from(
                employeeService.searchEmployees(
                        pageable, name, email, department
                )
        );
    }

}
