package com.example.payment.service;

import com.example.payment.dtos.CEPDTO;
import com.example.payment.dtos.PaymentDTO;
import com.example.payment.exceptions.InvalidEmployeeException;
import com.example.payment.model.Attendance;
import com.example.payment.model.Employee;
import com.example.payment.model.Gender;
import com.example.payment.model.Payment;
import com.example.payment.repository.AttendanceRepository;
import com.example.payment.repository.EmployeeRepository;
import com.example.payment.repository.PaymentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmployeeService {

    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private PaymentRepository paymentRepository;

    private static final Pattern CEP_PATTERN = Pattern.compile("\\b\\d{5}-\\d{3}\\b");

    public Employee registerEmployee(Employee employee) {
        validateEmployee(employee);
        return employeeRepository.save(employee);
    }

    public Attendance registerAttendance(Employee employee){
        Timestamp entrance = new Timestamp(System.currentTimeMillis());

        Attendance attendance = new Attendance(employee.getSocialNumber(),entrance);
        Attendance saved = attendanceRepository.save(attendance);
        return saved;
    }

    public Payment computeSalary(Employee employee, Date referenceDate) {

        if (!employee.isActive()) {
            throw new InvalidEmployeeException("Employee not active.");
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(referenceDate);
        calendar.add(Calendar.MONTH, -1);

        int month = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);

        double baseSalary = employee.getBaseSalary();
        double finalSalary = 0.0;

        if ("A".equals(employee.getType()) && checkBirthday(employee.getBirthDate(), referenceDate)) {
            finalSalary += 200.0;
        }
        
        if ("A".equals(employee.getType()) || "B".equals(employee.getType())) {
            int age = checkAge(employee.getBirthDate(), referenceDate);
            boolean isSenior = (employee.getGender() == Gender.M && age >= 65) || (employee.getGender() == Gender.F && age >= 60);
            if (isSenior){
                finalSalary+= baseSalary*1.03 - baseSalary;
            }  
        }

        if ("C".equals(employee.getType())||"D".equals(employee.getType())){
            int attendancesWeekend = checkWeekendAttendances(employee.getSocialNumber(), referenceDate);
            finalSalary+=attendancesWeekend*40;
        }

        finalSalary+=baseSalary;
        
        Payment payment = new Payment(
            employee.getSocialNumber(),
            month,
            year,
            finalSalary
        );
        if (!paymentRepository.existsByEmployeeIdAndMonthAndYear(payment.getEmployeeId(), month, year)){
            paymentRepository.save(payment);
        }else{
            throw new InvalidEmployeeException("Payment already registered.");
        }

        return payment;
    }

    public List<Payment> computeSalaryActive(Date referenceDate){
        List<Employee> employees = employeeRepository.findByActiveTrue();
        List<Payment> payments = new ArrayList<Payment>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(referenceDate);
        calendar.add(Calendar.MONTH, -1);

        int month = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);
        for (Employee employee:employees){
            if (!paymentRepository.existsByEmployeeIdAndMonthAndYear(employee.getSocialNumber(), month, year)){
                payments.add(computeSalary(employee, referenceDate));
            }
        }

        return payments;
    }

    public List<PaymentDTO> listAllPaymentsEmployee(String employeeId){
        List<Payment> payments = paymentRepository.findPaymentByEmployee(employeeId);
        if (!payments.isEmpty()){
            List<PaymentDTO> paymentsDTO = new ArrayList<PaymentDTO>();
            for (Payment payment:payments){
                PaymentDTO dto = new PaymentDTO();
                dto.setMonth(payment.getMonth());
                dto.setYear(payment.getYear());
                dto.setPayment(payment.getPayment());
                paymentsDTO.add(dto);
            }
            return paymentsDTO;
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nenhum payment found.");
        }
        
    }

    public List<CEPDTO> listActiveEmployeesCEPs(){
        List<Employee> employees = employeeRepository.findByActiveTrue();
        List<CEPDTO> dtos = new ArrayList<CEPDTO>();

        for (Employee employee:employees){
            if (employee.getAddress()!=null){
                Matcher matcher = CEP_PATTERN.matcher(employee.getAddress());
                if (matcher.find()) {
                    String cep = matcher.group();
                    CEPDTO dto = new CEPDTO();
                    dto.setCep(cep);
                    dto.setLastName(employee.getLastName());
                    dto.setFirstName(employee.getFirstName());
                    dtos.add(dto);
                }
            }
        }

        return dtos;
    }

    public File salaryEmployeeByDateCSV(int month, int year){
        List<Payment> payments = paymentRepository.findPaymentByDate(month-1, year);
        if (!payments.isEmpty()){
            String fileName = "payroll_"+month+"_"+year+".csv";
            File csv = new File(fileName);
            try(PrintWriter writer = new PrintWriter(csv)){
                String header = "CPF,Nome,Sobrenome,Mês,Ano,Salario a receber";
                writer.println(header);
                for (Payment payment:payments){
                    String employeeID = payment.getEmployeeId();
                    Optional<Employee> resultEmployee = employeeRepository.findById(employeeID);
                    if(resultEmployee.isPresent()){
                        Employee employee = resultEmployee.get();
                        String line = employee.getSocialNumber()+","+
                                        employee.getFirstName()+","+
                                        employee.getLastName()+","+
                                        month+","+
                                        year+","+
                                        payment.getPayment();
                        writer.println(line);
                    }else{
                        System.err.println("Employee not found with CPF: " + employeeID);
                    }
                }
            }catch (Exception e) {
                e.printStackTrace();
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error generating CSV.");
            }
            return csv;
        }else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No payment found.");
        }
        
        
    }

    private boolean checkBirthday(Date birthDate, Date referenceDate) {
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);

        Calendar reference = Calendar.getInstance();
        reference.setTime(referenceDate);

        return birth.get(Calendar.MONTH) == reference.get(Calendar.MONTH);
    }

    private int checkAge(Date birthDate, Date referenceDate) {
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);
        Calendar reference = Calendar.getInstance();
        reference.setTime(referenceDate);

        int age = reference.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        if (reference.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR))
            age--;
        return age;
    }

    private int checkWeekendAttendances(String employeeId, Date referenceDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(referenceDate);
        int refMonth = calendar.get(Calendar.MONTH) + 1;
        int refYear = calendar.get(Calendar.YEAR);

        // obtém todas as presenças do mês de referência
        List<Attendance> attendances =
            attendanceRepository.findByEmployeeIdAndMonthAndYear(employeeId, refMonth, refYear);

        int count = 0;
        for (Attendance a : attendances) {
            LocalDate date = a.getEntrance().toLocalDateTime().toLocalDate();
            DayOfWeek day = date.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                count++;
            }
        }

        return count;
    }

    private void validateEmployee(Employee employee) {
        if (employee.getFirstName() == null || employee.getFirstName().isBlank()) {
            throw new InvalidEmployeeException("First name required.");
        }

        if (employee.getLastName() == null || employee.getLastName().isBlank()) {
            throw new InvalidEmployeeException("Last name required.");
        }

        if (employee.getSocialNumber() == null) {
            throw new InvalidEmployeeException("CPF required.");
        }

        if (employeeRepository.existsById(employee.getSocialNumber())) {
            throw new InvalidEmployeeException("CPF already registered.");
        }

        if (employee.getBirthDate() == null) {
            throw new InvalidEmployeeException("Birth date required.");
        }

        if (employee.getGender() == null) {
            throw new InvalidEmployeeException("Gender required.");
        }

        if (employee.getAddress() == null) {
            throw new InvalidEmployeeException("Address required.");
        }

        if (employee.getBaseSalary() < 0) {
            throw new InvalidEmployeeException("Base salary cannot be negative.");
        }

        if (employee.getType() != null && employee.getType().isBlank()) {
            throw new InvalidEmployeeException("Employee type invalid or blank.");
        }
    }
}