package com.example.reportservice;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    private final RabbitTemplate rabbitTemplate;

    public ReportController(RestTemplate restTemplate, CsvService csvService, RabbitTemplate rabbitTemplate) {
        this.restTemplate = restTemplate;
        this.csvService = csvService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @GetMapping("/employees")
    public ResponseEntity<String> getEmployeesReport() throws IOException {
        // 1. Получаем данные из employee-service
        String url = "http://employee-service:8081/api/employees";
        EmployeeDto[] response = restTemplate.getForObject(url, EmployeeDto[].class);
        List<EmployeeDto> employees = Arrays.asList(response != null ? response : new EmployeeDto[0]);

        // 2. Формируем CSV
        byte[] csvData = csvService.generateCsv(employees);

        // 3. Отправляем CSV в очередь RabbitMQ
        rabbitTemplate.convertAndSend(RabbitConfig.QUEUE_NAME, csvData);

        // 4. Возвращаем ответ клиенту
        return ResponseEntity.ok("Отчет сформирован и отправлен в очередь на сохранение.");
    }
}