package com.atait.employeedirectory.controller;

import com.atait.employeedirectory.model.Employee;
import com.atait.employeedirectory.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * GET /api/employees
     * GET /api/employees?department=Engineering
     */
    @GetMapping
    public List<Employee> getEmployees(@RequestParam(required = false) String department) {
        return employeeService.getEmployees(department);
    }

    /**
     * GET /api/employees/{id}
     */
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable long id) {
        return employeeService.getEmployeeById(id);
    }
}
