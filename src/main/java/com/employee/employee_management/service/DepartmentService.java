package com.employee.employee_management.service;

import com.employee.employee_management.dto.request.DepartmentRequest;
import com.employee.employee_management.dto.response.DepartmentResponse;
import com.employee.employee_management.entity.Department;
import com.employee.employee_management.exception.DuplicateResourceException;
import com.employee.employee_management.exception.ResourceNotFoundException;
import com.employee.employee_management.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {
    private  final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {

        String name = request.name().trim();

        if (departmentRepository.existsByName(name)) {
            throw new DuplicateResourceException(
                    "Department already exists with name: " + name
            );
        }

        Department department = new Department();
        department.setName(name);
        department.setDescription(request.description());

        Department savedDepartment = departmentRepository.save(department);

        return toResponse(savedDepartment);
    }



   /* @Transactional(readOnly = true)
    public List<Department> getAllDepartments(){
        return departmentRepository.findAll();
    }*/

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {

        Department department = findDepartment(id);
        return toResponse(department);
    }

    @Transactional
    public void deleteDepartment(Long id) {

        Department department = findDepartment(id);

        departmentRepository.delete(department);
    }

    @Transactional
    public DepartmentResponse updateDepartment(
            Long id,
            DepartmentRequest request) {

        Department department = findDepartment(id);

        String newName = request.name().trim();

        if (!department.getName().equalsIgnoreCase(newName)
                && departmentRepository.existsByName(newName)) {

            throw new DuplicateResourceException(
                    "Department already exists with name: " + newName
            );
        }

        department.setName(newName);
        department.setDescription(request.description());

        Department updatedDepartment = departmentRepository.save(department);

        return toResponse(updatedDepartment);
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription()
        );
    }

}
