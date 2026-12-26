package com.example.employeeservice;

import com.example.sort.ParallelMergeSort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeRepository repository;

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Получить всех сотрудников
    @GetMapping
    public List<Employee> getAll() {
        log.info("Запрошен список сотрудников");
        return repository.findAll();
    }

    @GetMapping("/sorted")
    public SortedEmployees getSorted(@RequestParam(defaultValue = "4") int threads) {
        if (threads < 1 || threads > 32) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "threads должно быть от 1 до 32");
        }
        List<Employee> employees = repository.findAll();
        long start = System.nanoTime();
        List<Employee> sorted = ParallelMergeSort.sort(employees, Comparator.comparing(Employee::getId), threads);
        long elapsed = System.nanoTime() - start;
        log.info("Сотрудники отсортированы по ID: записей={}, запрошено потоков={}", sorted.size(), threads);
        return new SortedEmployees(sorted, threads, Math.min(threads, sorted.size()), elapsed);
    }

    public record SortedEmployees(List<Employee> employees, int requestedThreads, int partitions, long sortTimeNanos) {}

    // Принять на работу (создать)
    @PostMapping
    public Employee create(@RequestBody Employee employee) {
        employee.setId(null);
        return repository.save(employee);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody EmployeeUpdate update) {
        if (update.fullName() == null || update.fullName().isBlank() || update.fullName().length() > 255
                || update.position() == null || update.position().isBlank() || update.position().length() > 100
                || update.salary() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите ФИО, должность и зарплату");
        }

        return repository.findEmployeeById(id)
                .map(employee -> {
                    employee.setFullName(update.fullName().strip());
                    employee.setPosition(update.position().strip());
                    employee.setSalary(update.salary());
                    employee.setHireDate(update.hireDate());
                    return ResponseEntity.ok(employee);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/fire")
    @Transactional
    public ResponseEntity<Employee> fire(@PathVariable Long id, @RequestBody Dismissal dismissal) {
        if (dismissal.reason() == null || dismissal.reason().isBlank() || dismissal.reason().strip().length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите причину увольнения до 500 символов");
        }

        return repository.findEmployeeById(id)
                .map(employee -> {
                    if (!"FIRED".equals(employee.getStatus()) || employee.getFireDate() == null) {
                        employee.setFireDate(LocalDate.now());
                    }
                    employee.setStatus("FIRED");
                    employee.setFireReason(dismissal.reason().strip());
                    return ResponseEntity.ok(employee);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    public record EmployeeUpdate(String fullName, String position, BigDecimal salary, LocalDate hireDate) {}

    public record Dismissal(String reason) {}
}
