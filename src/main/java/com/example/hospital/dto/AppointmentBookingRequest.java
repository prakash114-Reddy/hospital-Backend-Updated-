// src/main/java/com/yourprojectname/hospitalmanagement/dto/AppointmentBookingRequest.java
package com.example.hospital.dto; // Adjust package name as per your project structure

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentBookingRequest {

    private Long doctorId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String reason;
    private String paymentMethod;
    // You might want to include the consultation fee here or fetch it from the doctor's details
    private BigDecimal amount; // This will be the consultation fee

    // Getters and Setters
    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    @Override
    public String toString() {
        return "AppointmentBookingRequest{" +
               "doctorId=" + doctorId +
               ", appointmentDate=" + appointmentDate +
               ", appointmentTime=" + appointmentTime +
               ", reason='" + reason + '\'' +
               ", paymentMethod='" + paymentMethod + '\'' +
               ", amount=" + amount +
               '}';
    }
}