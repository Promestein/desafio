package com.example.payment.model;


public enum Gender {

    M("Masculino"),
    F("Feminino"),
    N("Não binário");

    private final String gender;

    Gender(String gender) {
        this.gender = gender;
    }

    public String getGender() {
        return gender;
    }

    @Override
    public String toString() {
        return gender;
    }
    /*
    * To-do:
    * 1) Realizar a implementação necessária dependendo da lógica a seguir
    */
}
