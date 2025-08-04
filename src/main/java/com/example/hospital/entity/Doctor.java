package com.example.hospital.entity;

import java.time.LocalTime;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference; // Add this import
import com.fasterxml.jackson.annotation.JsonIgnore; // Add this import

@Entity
@Table(name = "doctor")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int doctorId;

    @Column(nullable = false)
    private String doctorName;

    @Column(nullable = false)
    private String specialization;

    @Column(nullable = false)
    private int experience;

    @Column(nullable = false)
    private double consultationFee; // ⭐ ADD THIS FIELD ⭐

    @Column(nullable = false)
    private LocalTime timings;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    @JsonBackReference // ⭐ ADD THIS TO PREVENT INFINITE RECURSION if User also references Doctor ⭐
    private User user;

    // Getters and Setters

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public  void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    // ⭐ NEW GETTER AND SETTER FOR CONSULTATION FEE ⭐
    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public LocalTime getTimings() {
        return timings;
    }

    public void setTimings(LocalTime timings) {
        this.timings = timings;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}