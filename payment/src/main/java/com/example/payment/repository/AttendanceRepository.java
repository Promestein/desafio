package com.example.payment.repository;

import com.example.payment.model.Attendance;
import com.example.payment.model.Attendance.AttendanceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, AttendanceId> {

    @Query("""
        SELECT a FROM Attendance a
        WHERE a.employeeId = :id
          AND EXTRACT(MONTH FROM a.entrance) = :month
          AND EXTRACT(YEAR FROM a.entrance) = :year
    """)
    List<Attendance> findByEmployeeIdAndMonthAndYear(
        @Param("id") String id,
        @Param("month") int month,
        @Param("year") int year
    );
}