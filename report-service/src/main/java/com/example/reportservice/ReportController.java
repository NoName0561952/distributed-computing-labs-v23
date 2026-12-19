package com.example.reportservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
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

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final RestTemplate restTemplate;
    private final CsvService csvService;

    public ReportController(RestTemplate restTemplate, CsvService csvService) {
        this.restTemplate = restTemplate;
        this.csvService = csvService;
    }

    @GetMapping("/employees")
    public ResponseEntity<String> getEmployeesReport() throws IOException {
        return storeCsv(csvService.generateCsv(loadEmployees()), "employees_report.csv");
    }

    @GetMapping("/employees/details")
    public ResponseEntity<String> getDetailedEmployeesReport() throws IOException {
        return storeCsv(csvService.generateDetailedCsv(loadEmployees()), "employees_details.csv");
    }

    private List<EmployeeDto> loadEmployees() {
        String url = "http://employee-service/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        return response == null ? List.of() : Arrays.asList(response);
    }

    private ResponseEntity<String> storeCsv(byte[] csvData, String filename) {
        String uploadUrl = "http://file-storage-service/api/files/upload";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csvData) {
            @Override
            public String getFilename() {
                return filename;
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> fileResponse = restTemplate.postForEntity(uploadUrl, requestEntity, String.class);
        log.info("CSV-отчёт сохранён: {}", filename);

        return ResponseEntity.ok("CSV сформирован и отправлен в хранилище. Ответ: " + fileResponse.getBody());
    }
}
