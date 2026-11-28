package com.example.employeeservice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "second_name", nullable = false)
    private String secondName;

    @Column(name = "position", nullable = false)
    private String position;

    @Column(name = "salary", nullable = false)
    private BigDecimal salary;

    @Column(name = "status", nullable = false)
    private String status; // "ACTIVE" или "FIRED"

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "fire_date")
    private LocalDate fireDate;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getfirstName() { return firstName; }
    public void setfirstName(String fullName) { this.firstName = fullName; }
    public String getsecondName() { return secondName; }
    public void setsecondName(String fullName) { this.secondName = fullName; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public LocalDate getFireDate() { return fireDate; }
    public void setFireDate(LocalDate fireDate) { this.fireDate = fireDate; }
}