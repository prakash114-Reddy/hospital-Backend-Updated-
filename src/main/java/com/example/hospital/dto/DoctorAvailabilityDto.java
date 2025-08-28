package com.example.hospital.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class DoctorAvailabilityDto {
    private int doctorId; // ⭐ CHANGED from 'long' to 'int'
    private LocalDate availabilityDate;
    private LocalTime startTime;
    private LocalTime endTime;

    // Getters and Setters
    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) { // ⭐ CHANGED from 'long' to 'int'
        this.doctorId = doctorId;
    }

    public LocalDate getAvailabilityDate() {
        return availabilityDate;
    }

    public void setAvailabilityDate(LocalDate availabilityDate) {
        this.availabilityDate = availabilityDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
