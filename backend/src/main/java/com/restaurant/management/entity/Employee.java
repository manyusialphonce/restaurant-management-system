package com.restaurant.management.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A staff account. Extends {@link User} (inheritance) and overrides
 * {@link #describe()} (polymorphism) with employee-specific details.
 */
@Entity
@Table(name = "employees")
@PrimaryKeyJoinColumn(name = "user_id")
public class Employee extends User {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmployeePosition position;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salary;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    public Employee() {
        super();
    }

    public Employee(String fullName, String email, String phone, String username, String password,
                     EmployeePosition position, BigDecimal salary, LocalDate hireDate) {
        super(fullName, email, phone, username, password, Role.STAFF);
        this.position = position;
        this.salary = salary;
        this.hireDate = hireDate;
    }

    public EmployeePosition getPosition() {
        return position;
    }

    public void setPosition(EmployeePosition position) {
        this.position = position;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        if (salary == null || salary.signum() < 0) {
            throw new IllegalArgumentException("Salary cannot be negative");
        }
        this.salary = salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    @Override
    public String describe() {
        return "Employee: " + getFullName() + " (" + position + ")";
    }
}
