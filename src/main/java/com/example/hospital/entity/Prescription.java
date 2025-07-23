package com.example.hospital.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String medicineName;
    private String dosage;
    private String duration;

    private LocalDate prescribedDate;

    @ManyToOne
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    // Constructors
    public Prescription() {
        this.prescribedDate = LocalDate.now(); // auto-set date
    }

    public Prescription(String medicineName, String dosage, String duration, Appointment appointment) {
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.duration = duration;
        this.prescribedDate = LocalDate.now(); // auto-set date
        this.appointment = appointment;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public LocalDate getPrescribedDate() {
        return prescribedDate;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }
}
