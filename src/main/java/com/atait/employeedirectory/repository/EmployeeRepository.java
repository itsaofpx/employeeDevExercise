package com.atait.employeedirectory.repository;

import com.atait.employeedirectory.model.Employee;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

/**
 * In-memory employee store. Loads employees.json from the classpath once at
 * application startup and serves all reads from the resulting immutable list.
 */
@Repository
public class EmployeeRepository {

    private static final Logger log = LoggerFactory.getLogger(EmployeeRepository.class);
    private static final String DATA_FILE = "classpath:employees.json";

    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    private List<Employee> employees = List.of();

    public EmployeeRepository(ObjectMapper objectMapper, ResourceLoader resourceLoader) {
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadEmployees() {
        Resource resource = resourceLoader.getResource(DATA_FILE);
        try (InputStream inputStream = resource.getInputStream()) {
            employees = List.copyOf(objectMapper.readValue(inputStream, new TypeReference<List<Employee>>() {}));
            log.info("Loaded {} employees from {}", employees.size(), DATA_FILE);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load employee data from " + DATA_FILE, e);
        }
    }

    public List<Employee> findAll() {
        return employees;
    }

    public Optional<Employee> findById(long id) {
        return employees.stream()
                .filter(employee -> employee.id() == id)
                .findFirst();
    }

    public List<Employee> findByDepartment(String department) {
        return employees.stream()
                .filter(employee -> employee.department().equalsIgnoreCase(department))
                .toList();
    }
}
