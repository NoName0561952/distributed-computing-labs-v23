package com.example.reportservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final RestTemplate restTemplate;

    public ReportController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Отчет: берем данные из employee-service по HTTP
    @GetMapping("/employees")
    public List<EmployeeDto> getEmployeesReport() {
        // Обращаемся напрямую к employee-service (порт 8081)
        String url = "http://localhost:8081/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        return Arrays.asList(response != null ? response : new EmployeeDto[0]);
    }
}