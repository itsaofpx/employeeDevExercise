package com.atait.employeedirectory.controller;

import com.atait.employeedirectory.exception.EmployeeNotFoundException;
import com.atait.employeedirectory.model.Employee;
import com.atait.employeedirectory.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private static final Employee AIKO = new Employee(
            1, "Aiko", "Kim", "aiko.kim@company.com", "Product", "Product Analyst",
            100796, LocalDate.of(2019, 11, 5), "Part-Time", true);

    private static final Employee INGRID = new Employee(
            4, "Ingrid", "Farouk", "ingrid.farouk@company.com", "Engineering", "QA Engineer",
            108798, LocalDate.of(2026, 2, 27), "Contract", true);

    @Test
    void getAllEmployees_returnsAllEmployees() throws Exception {
        when(employeeService.getEmployees(null)).thenReturn(List.of(AIKO, INGRID));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Aiko"))
                .andExpect(jsonPath("$[0].hireDate").value("2019-11-05"))
                .andExpect(jsonPath("$[0].isActive").value(true))
                .andExpect(jsonPath("$[1].id").value(4))
                .andExpect(jsonPath("$[1].firstName").value("Ingrid"))
                .andExpect(jsonPath("$[1].hireDate").value("2026-02-27"))
                .andExpect(jsonPath("$[1].isActive").value(true));
    }

    @Test
    void getEmployees_filtersByDepartment() throws Exception {
        when(employeeService.getEmployees("Engineering")).thenReturn(List.of(INGRID));

        mockMvc.perform(get("/api/employees").param("department", "Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].department").value("Engineering"));
    }

    @Test
    void getEmployeeById_returnsEmployee() throws Exception {
        when(employeeService.getEmployeeById(1)).thenReturn(AIKO);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Aiko"))
                .andExpect(jsonPath("$.lastName").value("Kim"))
                .andExpect(jsonPath("$.email").value("aiko.kim@company.com"));
    }

    @Test
    void getEmployeeById_returns404WhenNotFound() throws Exception {
        when(employeeService.getEmployeeById(999))
                .thenThrow(new EmployeeNotFoundException("Employee not found"));

        mockMvc.perform(get("/api/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found"));
    }

    @Test
    void getEmployeeById_returns400ForInvalidIdFormat() throws Exception {
        mockMvc.perform(get("/api/employees/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for parameter 'id'"));
    }
}
