package com.example.payment.dtos;

public class PaymentDTO {
    private int month;
    private int year;
    private double payment;

    public PaymentDTO() {}

    public PaymentDTO(int month, int year, double payment) {
        this.month = month;
        this.year = year;
        this.payment = payment;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getPayment() {
        return payment;
    }

    public void setPayment(double payment) {
        this.payment = payment;
    }

    @Override
    public String toString() {
        return month + "/" + year + " -> " + payment;
    }
}
