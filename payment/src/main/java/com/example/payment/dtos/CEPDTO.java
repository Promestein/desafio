package com.example.payment.dtos;

public class CEPDTO {
    private String firstName;
    private String lastName;
    private String cep;

    public CEPDTO(String firstName, String lastName, String cep){
        this.firstName = firstName;
        this.lastName = lastName;
        this.cep = cep;
    }

    public CEPDTO() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " -> " + cep;
    }
}
