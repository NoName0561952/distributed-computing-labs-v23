package com.example.reportservice;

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

    private final RestTemplate restTemplate;
    private final CsvService csvService;

    public ReportController(RestTemplate restTemplate, CsvService csvService) {
        this.restTemplate = restTemplate;
        this.csvService = csvService;
    }

    @GetMapping("/employees")
    public ResponseEntity<String> getEmployeesReport() throws IOException {
        // 1. Получаем данные из employee-service
        String url = "http://localhost:8081/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        List<EmployeeDto> employees = Arrays.asList(response != null ? response : new EmployeeDto[0]);

        // 2. Формируем CSV
        byte[] csvData = csvService.generateCsv(employees);

        // 3. Отправляем CSV в file-storage-service
        String uploadUrl = "http://localhost:8083/api/files/upload";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csvData) {
            @Override
            public String getFilename() {
                return "employees_report.csv";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> fileResponse = restTemplate.postForEntity(uploadUrl, requestEntity, String.class);

        // 4. Возвращаем ответ клиенту
        return ResponseEntity.ok("CSV сформирован и отправлен в хранилище. Ответ: " + fileResponse.getBody());
    }
}