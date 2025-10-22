package com.example.payment.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;

@Entity
@Table(name = "attendance")
@IdClass(Attendance.AttendanceId.class)
public class Attendance {

    @Id
    @Column(name = "id_employee")
    private String employeeId;

    @Id
    private Timestamp entrance;


    public Attendance() {}

    public Attendance(String employeeId, Timestamp entrance){
        this.employeeId = employeeId;
        this.entrance = entrance;
    }

    public String getEmployeeId(){ 
        return employeeId; 
    }
    public void setEmployeeId(String employeeId){ 
        this.employeeId = employeeId; 
    }

    public Timestamp getEntrance(){ 
        return entrance; 
    }
    public void setEntrance(Timestamp entrance){ 
        this.entrance = entrance; 
    }

    public static class AttendanceId implements Serializable {
        private String employeeId;
        private Timestamp entrance;

        public AttendanceId() {}

        public AttendanceId(String employeeId, Timestamp entrance) {
            this.employeeId = employeeId;
            this.entrance = entrance;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AttendanceId that)) return false;
            return Objects.equals(employeeId, that.employeeId) &&
                   Objects.equals(entrance, that.entrance);
        }

        @Override
        public int hashCode() {
            return Objects.hash(employeeId, entrance);
        }
    }
}