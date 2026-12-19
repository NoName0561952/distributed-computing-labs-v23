package com.example.employeeservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/employees/reports")
public class EmployeeReportController {
    private final EmployeeReportService reports;

    public EmployeeReportController(EmployeeReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/{fileName}")
    public CompletableFuture<ResponseEntity<byte[]>> download(@PathVariable String fileName) {
        return reports.download(fileName);
    }
}
