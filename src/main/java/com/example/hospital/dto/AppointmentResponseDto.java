	// File: dto/AppointmentResponseDTO.java
	package com.example.hospital.dto;
	
	import java.time.LocalDate;
	import java.time.LocalTime;
	
	public class AppointmentResponseDto {
	    private Long appointmentId;
	    private String doctorName;
	    private String patientName;
	    private LocalDate appointmentDate;
	    private LocalTime appointmentTime;
	    private String reason;
	    private boolean cancelled;
	    private String status; 
	    private String paymentMethod;
	
	    // Getters and Setters
	    
	
	    public Long getAppointmentId() {
	        return appointmentId;
	    }
	
	    public void setAppointmentId(Long appointmentId) {
	        this.appointmentId = appointmentId;
	    }
	
	    public String getDoctorName() {
	        return doctorName;
	    }
	
	    public void setDoctorName(String doctorName) {
	        this.doctorName = doctorName;
	    }
	
	    public String getPatientName() {
	        return patientName;
	    }
	
	    public void setPatientName(String patientName) {
	        this.patientName = patientName;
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
	
	    public boolean isCancelled() {
	        return cancelled;
	    }
	
	    public void setCancelled(boolean cancelled) {
	        this.cancelled = cancelled;
	    }
	    public String getStatus() {
	        return status;
	    }
	
	    public void setStatus(String status) {
	        this.status = status;
	    }

		public String getPaymentMethod() {
			return paymentMethod;
		}

		public void setPaymentMethod(String paymentMethod) {
			this.paymentMethod = paymentMethod;
		}
	}
