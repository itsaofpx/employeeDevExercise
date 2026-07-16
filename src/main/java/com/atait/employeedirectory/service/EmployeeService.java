package com.atait.employeedirectory.service;

import com.atait.employeedirectory.exception.EmployeeNotFoundException;
import com.atait.employeedirectory.model.Employee;
import com.atait.employeedirectory.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Returns all employees, optionally filtered by department (case-insensitive).
     *
     * @param department department to filter by; blank or null returns everyone
     */
    public List<Employee> getEmployees(String department) {
        if (department == null || department.isBlank()) {
            return employeeRepository.findAll();
        }
        return employeeRepository.findByDepartment(department.trim());
    }

    public Employee getEmployeeById(long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));
    }
}
