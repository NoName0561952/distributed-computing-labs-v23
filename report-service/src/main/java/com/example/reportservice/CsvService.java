package com.example.reportservice;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

@Service
public class CsvService {

    public byte[] generateCsv(List<EmployeeDto> employees) throws IOException {
        SortedMap<String, Long> countsByPosition = new TreeMap<>();
        for (EmployeeDto employee : employees) {
            if ("ACTIVE".equals(employee.getStatus())) {
                countsByPosition.merge(employee.getPosition(), 1L, Long::sum);
            }
        }

        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader("Position", "Employee Count").build();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8), format)) {
            for (var entry : countsByPosition.entrySet()) {
                printer.printRecord(entry.getKey(), entry.getValue());
            }
        }
        return out.toByteArray();
    }

    public byte[] generateDetailedCsv(List<EmployeeDto> employees) throws IOException {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader("ID", "Full Name", "Position", "Salary", "Status", "Hire Date", "Fire Date")
                .build();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(out, StandardCharsets.UTF_8), format)) {
            for (EmployeeDto employee : employees) {
                printer.printRecord(employee.getId(), employee.getFullName(), employee.getPosition(),
                        employee.getSalary(), employee.getStatus(), employee.getHireDate(), employee.getFireDate());
            }
        }
        return out.toByteArray();
    }
}
