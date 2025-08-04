package com.example.hospital.serviceImpl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.hospital.entity.Doctor;
import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.exception.DoctorNotFoundException;
import com.example.hospital.exception.UserNotFoundException;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.service.DoctorService;
import com.example.hospital.utility.ResponseStructure;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ResponseEntity<ResponseStructure<Doctor>> saveDoctor(Doctor doctor) {
        User user = doctor.getUser();

        if (user.getUserId() == 0) {
            user.setRole(Role.DOCTOR); // Set default role
            user = userRepository.save(user); // Save the user first
        }

        doctor.setUser(user);
        Doctor savedDoctor = doctorRepository.save(doctor);

        ResponseStructure<Doctor> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Doctor saved successfully");
        structure.setData(savedDoctor);

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Doctor>>> getAllDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();
        if (doctors.isEmpty()) {
            throw new DoctorNotFoundException("No doctors found in the database");
        } else {
            ResponseStructure<List<Doctor>> responseStructure = new ResponseStructure<>();
            responseStructure.setStatuscode(HttpStatus.OK.value());
            responseStructure.setMessage("All Doctor objects found");
            responseStructure.setData(doctors);
            return new ResponseEntity<>(responseStructure, HttpStatus.OK);
        }
    }

    @Override
    public ResponseEntity<ResponseStructure<Doctor>> getDoctorById(int doctorId) {
        Optional<Doctor> optional = doctorRepository.findById(doctorId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("Doctor Not Found");
        } else {
            Doctor doctor = optional.get();
            ResponseStructure<Doctor> responseStructure = new ResponseStructure<>();
            responseStructure.setStatuscode(HttpStatus.OK.value());
            responseStructure.setMessage("Doctor object found by Id");
            responseStructure.setData(doctor);
            return new ResponseEntity<>(responseStructure, HttpStatus.OK);
        }
    }

    @Override
    public ResponseEntity<ResponseStructure<Doctor>> deleteDoctorById(int doctorId) {
        Optional<Doctor> optional = doctorRepository.findById(doctorId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("Doctor Not Found");
        } else {
            Doctor existingDoctor = optional.get();
            doctorRepository.delete(existingDoctor);

            ResponseStructure<Doctor> responseStructure = new ResponseStructure<>();
            responseStructure.setStatuscode(HttpStatus.OK.value());
            responseStructure.setMessage("Doctor object deleted by Id");
            responseStructure.setData(existingDoctor);
            return new ResponseEntity<>(responseStructure, HttpStatus.OK);
        }
    }

    @Override
    public ResponseEntity<ResponseStructure<Doctor>> updateDoctor(int doctorId, Doctor updatedDoctor) {
        Optional<Doctor> optional = doctorRepository.findById(doctorId);
        if (optional.isEmpty()) {
            throw new DoctorNotFoundException("Doctor Not Found with ID: " + doctorId);
        } else {
            Doctor existingDoctor = optional.get();
            updatedDoctor.setDoctorId(existingDoctor.getDoctorId());

            Doctor savedDoctor = doctorRepository.save(updatedDoctor);

            ResponseStructure<Doctor> responseStructure = new ResponseStructure<>();
            responseStructure.setStatuscode(HttpStatus.OK.value());
            responseStructure.setMessage("Doctor object updated by Id");
            responseStructure.setData(savedDoctor);

            return new ResponseEntity<>(responseStructure, HttpStatus.OK);
        }
    }
    @Override
    public ResponseEntity<ResponseStructure<Doctor>> getDoctorByUsername(String username) {
        Optional<Doctor> optional = doctorRepository.findByUserUsername(username);

        if (optional.isEmpty()) {
            throw new DoctorNotFoundException("Doctor not found with username: " + username);
        }

        Doctor doctor = optional.get();

        ResponseStructure<Doctor> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Doctor fetched successfully by username");
        response.setData(doctor);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
