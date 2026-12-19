package com.example.reportservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final RestTemplate restTemplate;
    private final CsvService csvService;
    private final ReportPublisher reportPublisher;

    public ReportController(RestTemplate restTemplate, CsvService csvService, ReportPublisher reportPublisher) {
        this.restTemplate = restTemplate;
        this.csvService = csvService;
        this.reportPublisher = reportPublisher;
    }

    @GetMapping("/employees")
    public ResponseEntity<QueuedReport> getEmployeesReport() throws IOException {
        return enqueue(csvService.generateCsv(loadEmployees()), "employees_report.csv");
    }

    @GetMapping("/employees/details")
    public ResponseEntity<QueuedReport> getDetailedEmployeesReport() throws IOException {
        return enqueue(csvService.generateDetailedCsv(loadEmployees()), "employees_details.csv");
    }

    private List<EmployeeDto> loadEmployees() {
        String url = "http://employee-service/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        return response == null ? List.of() : Arrays.asList(response);
    }

    private ResponseEntity<QueuedReport> enqueue(byte[] csv, String reportName) {
        String fileName = reportPublisher.publish(csv, reportName);
        return ResponseEntity.accepted().body(new QueuedReport(fileName, "QUEUED"));
    }

    public record QueuedReport(String fileName, String status) {}
}
