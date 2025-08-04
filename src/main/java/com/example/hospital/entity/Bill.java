package com.example.hospital.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bill_id")
    private Long billId;

    private Double testCharge;
    private Double medicineCharge;
    private Double totalAmount;

    private LocalDate billingDate;
    @Column(nullable = false)
    private String paymentStatus = "PENDING"; // Default status



    @ManyToOne
    @JoinColumn(name = "appointment_id")
    @JsonIgnoreProperties({"bills", "patient", "doctor"})  // Prevent recursion
    private Appointment appointment;

    // Constructors
    public Bill() {
        this.billingDate = LocalDate.now();
    }

    public Bill(Double testCharge, Double medicineCharge, Appointment appointment) {
        this.testCharge = testCharge;
        this.medicineCharge = medicineCharge;
        this.billingDate = LocalDate.now();
        this.appointment = appointment;
        this.totalAmount = calculateTotal();
    }

    // Total Calculation
    public Double calculateTotal() {
        double total = (testCharge != null ? testCharge : 0.0)
                     + (medicineCharge != null ? medicineCharge : 0.0);
        return BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Setters (auto-update total)
    public void setTestCharge(Double testCharge) {
        this.testCharge = testCharge;
        this.totalAmount = calculateTotal();
    }

    public void setMedicineCharge(Double medicineCharge) {
        this.medicineCharge = medicineCharge;
        this.totalAmount = calculateTotal();
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public void setBillingDate(LocalDate billingDate) {
        this.billingDate = billingDate;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    // Getters
    public Long getBillId() {
        return billId;
    }

    public Double getTestCharge() {
        return testCharge;
    }

    public Double getMedicineCharge() {
        return medicineCharge;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getBillingDate() {
        return billingDate;
    }

    public Appointment getAppointment() {
        return appointment;
    }
    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

}