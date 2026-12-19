package com.example.reportservice;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final RestTemplate restTemplate;
    private final CsvService csvService;
    private final ReportPublisher reportPublisher;
    private final KafkaReportPublisher kafkaPublisher;

    public ReportController(RestTemplate restTemplate, CsvService csvService, ReportPublisher reportPublisher,
                            KafkaReportPublisher kafkaPublisher) {
        this.restTemplate = restTemplate;
        this.csvService = csvService;
        this.reportPublisher = reportPublisher;
        this.kafkaPublisher = kafkaPublisher;
    }

    @GetMapping("/employees")
    public ResponseEntity<QueuedReport> getEmployeesReport(@RequestParam(defaultValue = "rabbitmq") String broker) throws IOException {
        validateBroker(broker);
        return enqueue(csvService.generateCsv(loadEmployees()), "employees_report.csv", broker);
    }

    @GetMapping("/employees/details")
    public ResponseEntity<QueuedReport> getDetailedEmployeesReport(@RequestParam(defaultValue = "rabbitmq") String broker) throws IOException {
        validateBroker(broker);
        return enqueue(csvService.generateDetailedCsv(loadEmployees()), "employees_details.csv", broker);
    }

    private List<EmployeeDto> loadEmployees() {
        String url = "http://employee-service/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        return response == null ? List.of() : Arrays.asList(response);
    }

    private ResponseEntity<QueuedReport> enqueue(byte[] csv, String reportName, String broker) {
        String fileName = "kafka".equals(broker)
                ? kafkaPublisher.publish(csv, reportName)
                : reportPublisher.publish(csv, reportName);
        return ResponseEntity.accepted().body(new QueuedReport(fileName, "QUEUED", broker));
    }

    private void validateBroker(String broker) {
        if (!"rabbitmq".equals(broker) && !"kafka".equals(broker)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "broker: rabbitmq или kafka");
        }
    }

    public record QueuedReport(String fileName, String status, String broker) {}
}
