package com.example.hospital.dto;

//DoctorResponseDto.java
public class DoctorResponseDto {
 private Long doctorId;
 private String doctorName;
 private int experience;
 private String specialization;
 private String username;

 public Long getDoctorId() {
     return doctorId;
 }

 public void setDoctorId(Long doctorId) {
     this.doctorId = doctorId;
 }

 public String getDoctorName() {
     return doctorName;
 }

 public void setDoctorName(String doctorName) {
     this.doctorName = doctorName;
 }

 public int getExperience() {
     return experience;
 }

 public void setExperience(int experience) {
     this.experience = experience;
 }

 public String getSpecialization() {
     return specialization;
 }

 public void setSpecialization(String specialization) {
     this.specialization = specialization;
 }

 public String getUsername() {
     return username;
 }

 public void setUsername(String username) {
     this.username = username;
 }
}
