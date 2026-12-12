package com.example.employeeservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeRepository repository;

    public EmployeeController(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Получить всех сотрудников
    @GetMapping
    public List<Employee> getAll() {
        System.out.println("Входящий запрос на получение списка сотрудников");
        return repository.findAll();
    }

    // Принять на работу (создать)
    @PostMapping
    public Employee create(@RequestBody Employee employee) {
        return repository.save(employee);
    }

    // Уволить (изменить статус)
    @PutMapping("/{id}/fire")
    public ResponseEntity<Employee> fire(@PathVariable Long id) {
        return repository.findById(id)
                .map(emp -> {
                    emp.setStatus("FIRED");
                    emp.setFireDate(java.time.LocalDate.now());
                    return ResponseEntity.ok(repository.save(emp));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}