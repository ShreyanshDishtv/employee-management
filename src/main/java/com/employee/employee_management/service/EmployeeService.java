package com.employee.employee_management.service;

import com.employee.employee_management.dto.request.EmployeeRequest;
import com.employee.employee_management.dto.response.DepartmentResponse;
import com.employee.employee_management.dto.response.EmployeeResponse;
import com.employee.employee_management.entity.Department;
import com.employee.employee_management.entity.Employee;
import com.employee.employee_management.exception.DuplicateResourceException;
import com.employee.employee_management.exception.ResourceNotFoundException;
import com.employee.employee_management.repository.DepartmentRepository;
import com.employee.employee_management.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }


    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable){
        return employeeRepository.findAll(pageable)
                .map(this::toResponse);

       /* return employeeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();*/
    }

   /* public Employee createEmployee(Employee employee){
        Long departmentId = employee.getDepartment().getId();

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() ->
                        new RuntimeException("Department not found"));

        employee.setDepartment(department);

        return employeeRepository.save(employee);
    }*/

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest employeeRequest){

        if(employeeRepository.existsByEmail(employeeRequest.email())){
            throw new DuplicateResourceException(
                    "Employee email already exists: " + employeeRequest.email()
            );
        }

        Department department = departmentRepository.findById(employeeRequest.departmentId()).orElseThrow(()->
                new ResourceNotFoundException("Department not found with id: " +employeeRequest.departmentId()));

        Employee employee = new Employee();

        employee.setFirstName(employeeRequest.firstName());
        employee.setLastName(employeeRequest.lastName());
        employee.setEmail(employeeRequest.email());
        employee.setSalary(employeeRequest.salary());
        employee.setJoiningDate(employeeRequest.joiningDate());
        employee.setDepartment(department);

        //  Save entity
        Employee savedEmployee = employeeRepository.save(employee);


        //  Convert saved entity into response DTO
        DepartmentResponse departmentResponse =
                new DepartmentResponse(
                        department.getId(),
                        department.getName(),
                        department.getDescription()
                );
        return new EmployeeResponse(
                savedEmployee.getId(),
                savedEmployee.getFirstName(),
                savedEmployee.getLastName(),
                savedEmployee.getEmail(),
                savedEmployee.getSalary(),
                savedEmployee.getJoiningDate(),
                departmentResponse
        );
    }

    @Transactional
    public EmployeeResponse getEmployeeById(Long id ){
        Employee employee = findEmployeeById(id);
        return toResponse(employee);
    }

    @Transactional
    public void deleteEmployee(Long id){
        Employee employee = findEmployeeById(id);
        employeeRepository.delete(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest employeeRequest){
        Employee employee = findEmployeeById(id);

        //check if email belongs to another employee

        employeeRepository.findByEmail(employeeRequest.email())
                .filter(existingEmployee -> !employee.getId().equals(id))
                .ifPresent(existingEmployee -> {
                    throw new DuplicateResourceException(
                            "Email already exists: " + employeeRequest.email()
                    );
                });

        Department department = departmentRepository.findById(employeeRequest.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + employeeRequest.departmentId()
                ));
        employee.setFirstName(employeeRequest.firstName());
        employee.setLastName(employeeRequest.lastName());
        employee.setEmail(employeeRequest.email().trim().toLowerCase());
        employee.setSalary(employeeRequest.salary());
        employee.setJoiningDate(employeeRequest.joiningDate());
        employee.setDepartment(department);

        Employee updatedEmployee = employeeRepository.save(employee);

        return toResponse(updatedEmployee);

    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(
            Pageable pageable,
            String name,
            String email,
            String department
    ) {
        name = normalizeFilter(name);
        email = normalizeFilter(email);
        department = normalizeFilter(department);

        return employeeRepository
                .searchEmployees(name, email, department,pageable)
                .map(this::toResponse);
    }

    private String normalizeFilter(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }

        return value.trim();
    }

    private Employee findEmployeeById(Long id){
        return employeeRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Employee Not found by Id: "+id));
    }
    private EmployeeResponse toResponse(Employee employee) {

        Department department = employee.getDepartment();

        DepartmentResponse departmentResponse = new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription()
        );

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getSalary(),
                employee.getJoiningDate(),
                departmentResponse
        );
    }
}
