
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {

        Department department = new Department();
        department.setId(1L);
        department.setName("Technology");
        department.setDescription("Technology Department");

        employee = new Employee();
        employee.setId(10L);
        employee.setFirstName("Rahul");
        employee.setLastName("Sharma");
        employee.setEmail("rahul@example.com");
        employee.setSalary(new BigDecimal("85000"));
        employee.setJoiningDate(LocalDate.of(2025, 1, 15));
        employee.setDepartment(department);
    }

    @Test
    void shouldReturnEmployeeWhenEmployeeExists() {

        // Arrange
        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        // Act
        EmployeeResponse response =
                employeeService.getEmployeeById(10L);

        // Assert
        assertNotNull(response);

        assertEquals(10L, response.id());
        assertEquals("Rahul", response.firstName());
        assertEquals("Sharma", response.lastName());
        assertEquals("rahul@example.com", response.email());
        assertEquals(new BigDecimal("85000"), response.salary());
        assertEquals(LocalDate.of(2025, 1, 15), response.joiningDate());

        assertEquals(
                new DepartmentResponse(
                        1L,
                        "Technology",
                        "Technology Department"
                ),
                response.department()
        );

        verify(employeeRepository, times(1)).findById(10L);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotExist() {

        // Arrange
        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> employeeService.getEmployeeById(99L)
                );

        assertEquals(
                "Employee Not found by Id: 99",
                exception.getMessage()
        );

        verify(employeeRepository, times(1)).findById(99L);
    }
    @Test
    void shouldCreateEmployeeSuccessfully() {

        // Arrange
        EmployeeRequest request = new EmployeeRequest(
                "Amit",
                "Verma",
                "amit@example.com",
                new BigDecimal("75000"),
                LocalDate.of(2025, 5, 10),
                1L
        );

        Department department = employee.getDepartment();

        when(employeeRepository.existsByEmail("amit@example.com"))
                .thenReturn(false);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee savedEmployee = invocation.getArgument(0);
                    savedEmployee.setId(20L);
                    return savedEmployee;
                });

        // Act
        EmployeeResponse response =
                employeeService.createEmployee(request);

        // Assert
        assertNotNull(response);

        assertEquals(20L, response.id());
        assertEquals("Amit", response.firstName());
        assertEquals("Verma", response.lastName());
        assertEquals("amit@example.com", response.email());
        assertEquals(new BigDecimal("75000"), response.salary());
        assertEquals(LocalDate.of(2025, 5, 10), response.joiningDate());

        assertEquals(1L, response.department().id());
        assertEquals("Technology", response.department().name());

        verify(employeeRepository).existsByEmail("amit@example.com");
        verify(departmentRepository).findById(1L);
        verify(employeeRepository).save(any(Employee.class));
    }
    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        // Arrange
        EmployeeRequest request = new EmployeeRequest(
                "Amit",
                "Verma",
                "amit@example.com",
                new BigDecimal("75000"),
                LocalDate.of(2025, 5, 10),
                1L
        );

        when(employeeRepository.existsByEmail("amit@example.com"))
                .thenReturn(true);

        // Act + Assert
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.createEmployee(request)
        );

        assertEquals(
                "Employee email already exists: amit@example.com",
                exception.getMessage()
        );

        // Department lookup and save should never happen.
        verify(departmentRepository, never()).findById(any());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void shouldThrowExceptionWhenDepartmentDoesNotExist() {

        // Arrange
        EmployeeRequest request = new EmployeeRequest(
                "Amit",
                "Verma",
                "amit@example.com",
                new BigDecimal("75000"),
                LocalDate.of(2025, 5, 10),
                99L
        );

        when(employeeRepository.existsByEmail("amit@example.com"))
                .thenReturn(false);

        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act + Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.createEmployee(request)
        );

        assertEquals(
                "Department not found with id: 99",
                exception.getMessage()
        );

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void shouldSaveEmployeeWithCorrectDetails() {

        // Arrange
        EmployeeRequest request = new EmployeeRequest(
                "Amit",
                "Verma",
                "amit@example.com",
                new BigDecimal("75000"),
                LocalDate.of(2025, 5, 10),
                1L
        );

        when(employeeRepository.existsByEmail("amit@example.com"))
                .thenReturn(false);

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(employee.getDepartment()));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee saved = invocation.getArgument(0);
                    saved.setId(20L);
                    return saved;
                });

        // Act
        employeeService.createEmployee(request);

        // Assert
        verify(employeeRepository).save(argThat(saved ->
                saved.getFirstName().equals("Amit")
                        && saved.getLastName().equals("Verma")
                        && saved.getEmail().equals("amit@example.com")
                        && saved.getSalary().compareTo(new BigDecimal("75000")) == 0
                        && saved.getJoiningDate().equals(LocalDate.of(2025, 5, 10))
                        && saved.getDepartment().getId().equals(1L)
        ));
    }
}
