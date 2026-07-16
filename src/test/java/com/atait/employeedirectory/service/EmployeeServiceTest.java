package com.atait.employeedirectory.service;

import com.atait.employeedirectory.exception.EmployeeNotFoundException;
import com.atait.employeedirectory.model.Employee;
import com.atait.employeedirectory.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for EmployeeService backed by the real repository loading the
 * actual employees.json file, so JSON deserialization is covered as well.
 */
class EmployeeServiceTest {

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        EmployeeRepository repository = new EmployeeRepository(objectMapper, new DefaultResourceLoader());
        repository.loadEmployees();
        employeeService = new EmployeeService(repository);
    }

    @Test
    void getEmployees_returnsAllEmployees() {
        List<Employee> employees = employeeService.getEmployees(null);

        assertThat(employees).hasSize(50);
    }

    @Test
    void getEmployees_filtersByDepartmentCase() {
        List<Employee> employees = employeeService.getEmployees("engineering");
        assertThat(employees).hasSize(3);
        assertThat(employees).allMatch(e -> e.department().equals("Engineering"));
    }

    @Test
    void getEmployees_returnsEmptyListForUnknownDepartment() {
        List<Employee> employees = employeeService.getEmployees("Astronautics");

        assertThat(employees).isEmpty();
    }

    @Test
    void getEmployeeById_returnsMatchingEmployee() {
        Employee employee = employeeService.getEmployeeById(1);

        assertThat(employee.firstName()).isEqualTo("Aiko");
        assertThat(employee.lastName()).isEqualTo("Kim");
        assertThat(employee.department()).isEqualTo("Product");
    }

    @Test
    void getEmployeeById_throwsWhenEmployeeDoesNotExist() {
        assertThatThrownBy(() -> employeeService.getEmployeeById(999))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("Employee not found");
    }
}
