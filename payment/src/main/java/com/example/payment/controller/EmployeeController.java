package com.example.payment.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.payment.dtos.CEPDTO;
import com.example.payment.dtos.PaymentDTO;
import com.example.payment.model.Attendance;
import com.example.payment.model.Employee;
import com.example.payment.model.Payment;
import com.example.payment.repository.EmployeeRepository;
import com.example.payment.service.EmployeeService;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;





@RequestMapping("/api/employee")
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class EmployeeController {
    
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeService employeeService;

    @PostMapping("/register_employee")
    public ResponseEntity<?> registerEmployee(@RequestBody Employee employee) {
        
        Employee saved = employeeService.registerEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/register_attendance/{cpf}")
    public ResponseEntity<?> registerAttendance(@PathVariable String cpf) {
        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CPF não encontrado."));
        Attendance attendance = employeeService.registerAttendance(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(attendance);
    }
    
    
    

    @GetMapping("/compute_salary/{cpf}/{month}/{year}")
    public ResponseEntity<?> computeSalary(@PathVariable String cpf, @PathVariable int month, @PathVariable int year) {

        if (month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês inválido.");
        }

        Calendar calendar = new GregorianCalendar(year, month - 1, 1);
        Date referenceDate = calendar.getTime();

        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CPF não encontrado."));

        Payment payment = employeeService.computeSalary(employee, referenceDate);
        return ResponseEntity.status(HttpStatus.CREATED).body(payment);

    }

    @GetMapping("/compute_salary_active/{month}/{year}")
    public List<Payment> computeSalaryActive(@PathVariable int month,@PathVariable int year) {
        try{
            if (month < 1 || month > 12) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês inválido.");
            }
            Calendar calendar = new GregorianCalendar(year, month-1,1);
            Date referenceDate = calendar.getTime();
            List<Payment> payments = employeeService.computeSalaryActive(referenceDate);
            return payments;
        }catch(Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Ano ou mês inválidos.");
        }     
    }

    @GetMapping("/get_all_payments_employee/{cpf}")
    public ResponseEntity<?> getAllPaymentsByEmployee(@PathVariable String cpf) {
        employeeRepository.findById(cpf).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CPF não encontrado."));
        List<PaymentDTO> payments = employeeService.listAllPaymentsEmployee(cpf);
        return ResponseEntity.status(HttpStatus.FOUND).body(payments);
    }
    
    @GetMapping("/get_active_employees_ceps")
    public List<CEPDTO> getActiveEmployeesCEPS() {
        return employeeService.listActiveEmployeesCEPs();
    }
    
    @GetMapping("/get_payroll/{month}/{year}")
    public ResponseEntity<?> getPayroll(@PathVariable int month, @PathVariable int year) {
        if (month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês inválido.");
        }
        File csv = employeeService.salaryEmployeeByDateCSV(month, year);
        return ResponseEntity.status(HttpStatus.FOUND).body(csv);
    }

}
