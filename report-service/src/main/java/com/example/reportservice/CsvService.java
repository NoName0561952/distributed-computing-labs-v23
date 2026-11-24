package com.example.reportservice;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CsvService {

    public byte[] generateCsv(List<EmployeeDto> employees) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(
                new OutputStreamWriter(out, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.withHeader("ID", "Full Name", "Position", "Salary", "Status", "Hire Date", "Fire Date"))) {
            for (EmployeeDto emp : employees) {
                printer.printRecord(
                        emp.getId(),
                        emp.getFullName(),
                        emp.getPosition(),
                        emp.getSalary(),
                        emp.getStatus(),
                        emp.getHireDate(),
                        emp.getFireDate()
                );
            }
        }
        return out.toByteArray();
    }
}