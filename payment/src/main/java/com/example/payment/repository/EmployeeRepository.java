package com.example.payment.repository;

import com.example.payment.model.Employee;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


public interface EmployeeRepository extends JpaRepository<Employee, String> {
    List<Employee> findByActiveTrue();
}
