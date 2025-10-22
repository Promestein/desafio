/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.example.payment.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.Setter;

/**
 *
 */
@Entity
@Table(name="employee")
@Getter
@Setter
public class Employee {
    
    @Id
    @Column(name = "id_social_number")
    private String socialNumber;

    @Column(name="first_name")
    private String firstName;
    
    @Column(name="last_name")
    private String lastName;

    @Temporal(TemporalType.DATE)
    @Column(name="birth_date")
    private Date birthDate;

    @Enumerated(EnumType.STRING)
    @Column(name="gender")
    private Gender gender;

    @Column(name = "active")
    private boolean active;

    @Column(name = "base_salary")
    private double baseSalary;

    @Column(name = "address")
    private String address;

    @Column(name = "type")
    private String type;

    public Employee() {}
    
    public Employee(String socialNumber, String firstName, String lastName, Date birthDate, Gender gender, boolean active,
                    double baseSalary, String address, String type){
        this.socialNumber = socialNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.gender = gender;
        this.active = active;
        this.baseSalary = baseSalary;
        this.address = address;
        this.type = type;
    }

    /**
     * To-do
     * 
     * 1) Criar outros construtores adicionais se for necessario
     * 2) Incluir os métodos de acesso aos valores das variaveis privadas
     * 3) 
     *  
     */
}
