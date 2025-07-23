package com.example.hospital.dto;

//PatientResponseDto.java
public class PatientResponseDto {
 private Long patientId;
 private String fullName;
 private int age;
 private String gender;
 private String phone;
 private String address;
 private String registeredDate;
 private String username;

 public Long getPatientId() {
     return patientId;
 }

 public void setPatientId(Long patientId) {
     this.patientId = patientId;
 }

 public String getFullName() {
     return fullName;
 }

 public void setFullName(String fullName) {
     this.fullName = fullName;
 }

 public int getAge() {
     return age;
 }

 public void setAge(int age) {
     this.age = age;
 }

 public String getGender() {
     return gender;
 }

 public void setGender(String gender) {
     this.gender = gender;
 }

 public String getPhone() {
     return phone;
 }

 public void setPhone(String phone) {
     this.phone = phone;
 }

 public String getAddress() {
     return address;
 }

 public void setAddress(String address) {
     this.address = address;
 }

 public String getRegisteredDate() {
     return registeredDate;
 }

 public void setRegisteredDate(String registeredDate) {
     this.registeredDate = registeredDate;
 }

 public String getUsername() {
     return username;
 }

 public void setUsername(String username) {
     this.username = username;
 }
}
