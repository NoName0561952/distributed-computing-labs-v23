package com.example.reportservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final EmployeeRepository repository;

    public ReportController(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Отчет: просто список всех сотрудников (пока так)
    @GetMapping("/employees")
    public List<Employee> getEmployeesReport() {
        return repository.findAll();
    }
}