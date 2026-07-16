package com.atait.employeedirectory.model;

import java.time.LocalDate;

/**
 * Immutable representation of a single employee record from employees.json.
 */
public record Employee(
        long id,
        String firstName,
        String lastName,
        String email,
        String department,
        String jobTitle,
        long salary,
        LocalDate hireDate,
        String employmentType,
        boolean isActive
) {
}
