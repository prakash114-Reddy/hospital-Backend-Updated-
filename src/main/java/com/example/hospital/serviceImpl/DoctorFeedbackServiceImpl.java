package com.example.hospital.serviceImpl;

import com.example.hospital.dto.DoctorFeedbackRequest;
import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.DoctorFeedback;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.repository.DoctorFeedbackRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.service.DoctorFeedbackService;
import com.example.hospital.utility.ResponseStructure;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorFeedbackServiceImpl implements DoctorFeedbackService {

    @Autowired
    private DoctorFeedbackRepository feedbackRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public ResponseEntity<ResponseStructure<String>> submitFeedback(DoctorFeedbackRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
            .orElseThrow(() -> new NoDataFoundInDatabaseException("Doctor not found with ID: " + request.getDoctorId()));

        Patient patient = patientRepository.findById(request.getPatientId())
            .orElseThrow(() -> new NoDataFoundInDatabaseException("Patient not found with ID: " + request.getPatientId()));

        DoctorFeedback feedback = new DoctorFeedback();
        feedback.setDoctorId(doctor.getDoctorId());      // ✅ Set doctorId
        feedback.setPatientId(patient.getPatientId());   // ✅ Set patientId
        feedback.setRating(request.getRating());
        feedback.setComments(request.getComments());

        feedbackRepository.save(feedback);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Feedback submitted successfully");
        response.setData("Thank you for your feedback!");

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @Override
    public ResponseEntity<ResponseStructure<List<Doctor>>> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();

        ResponseStructure<List<Doctor>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Doctors fetched successfully");
        response.setData(doctors);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
