package com.example.payment.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "payment")
@IdClass(Payment.PaymentId.class)
public class Payment {

    @Id
    @Column(name = "id_employee")
    private String employeeId;

    @Id
    @Column(name = "month")
    private int month;

    @Id
    @Column(name = "year")
    private int year;

    @Column(name = "payment")
    private double payment;

    public Payment() {}

    public Payment(String employeeId, int month, int year, double payment) {
        this.employeeId = employeeId;
        this.month = month;
        this.year = year;
        this.payment = payment;
    }

    public String getEmployeeId(){ 
        return employeeId; 
    }
    public void setEmployeeId(String employeeId){ 
        this.employeeId = employeeId; 
    }

    public int getMonth(){ 
        return month; 
    }
    public void setMonth(int month){ 
        this.month = month; 
    }

    public int getYear(){ 
        return year; 
    }
    public void setYear(int year){ 
        this.year = year; 
    }

    public double getPayment(){ 
        return payment; 
    }
    public void setPayment(double payment){ 
        this.payment = payment; 
    }

    public static class PaymentId implements Serializable {
        private String employeeId;
        private int month;
        private int year;

        public PaymentId() {}

        public PaymentId(String employeeId, int month, int year) {
            this.employeeId = employeeId;
            this.month = month;
            this.year = year;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PaymentId that)) return false;
            return month == that.month &&
                   year == that.year &&
                   Objects.equals(employeeId, that.employeeId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(employeeId, month, year);
        }
    }
}