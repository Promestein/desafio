package com.example.payment.repository;

import com.example.payment.model.Payment;
import com.example.payment.model.Payment.PaymentId;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, PaymentId> {
    @Query("""
        SELECT p FROM Payment p
        WHERE p.employeeId = :cpf
    """)
    List<Payment> findPaymentByEmployee(
        @Param("cpf") String cpf
    );

    @Query("""
            SELECT p FROM Payment p
            WHERE p.month = :month and
            p.year = :year
            """)
    List<Payment> findPaymentByDate(
        @Param("month") int month,
        @Param("year") int year
    );

    boolean existsByEmployeeIdAndMonthAndYear(String employeeId, int month, int year);
}