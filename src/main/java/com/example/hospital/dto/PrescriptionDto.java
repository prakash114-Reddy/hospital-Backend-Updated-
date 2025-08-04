package com.example.hospital.dto;

import java.time.LocalDate;

public class PrescriptionDto {
    private Long id;
    private String medicineName;
    private String dosage;
    private String duration;
    private LocalDate prescribedDate;
    private Long appointmentId;

    public PrescriptionDto() {}

    public PrescriptionDto(Long id, String medicineName, String dosage, String duration,
                           LocalDate prescribedDate, Long appointmentId) {
        this.id = id;
        this.medicineName = medicineName;
        this.dosage = dosage;
        this.duration = duration;
        this.prescribedDate = prescribedDate;
        this.appointmentId = appointmentId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMedicineName() { return medicineName; }
    public void setMedicineName(String medicineName) { this.medicineName = medicineName; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public LocalDate getPrescribedDate() { return prescribedDate; }
    public void setPrescribedDate(LocalDate prescribedDate) { this.prescribedDate = prescribedDate; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
}
