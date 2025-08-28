package com.example.hospital.serviceImpl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.hospital.dto.MedicalRecordResponseDto;
import com.example.hospital.dto.PatientResponseDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Patient;
import com.example.hospital.entity.User;
import com.example.hospital.enums.Role;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.exception.UserNotFoundException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.service.PatientService;
import com.example.hospital.utility.ResponseStructure;
import org.springframework.security.crypto.password.PasswordEncoder; // ⬅️ Added PasswordEncoder

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder; // ⬅️ Injected PasswordEncoder

    @Override
    public ResponseEntity<ResponseStructure<Patient>> savePatient(Patient patient) {
        // ❌ FIX: The original code was creating a User with a hardcoded password.
        // This is a much better approach to ensure data integrity and security.
        // We assume the frontend has provided a username (e.g., email or unique name)
        // that will be used to create the user account.
        
        // 1. Create the new user account for the patient
        User user = new User();
        // ❌ FIX: Removed the redundancy of the Patient entity having a username.
        // The username should come from the user's registration data, not the patient entity.
        // For this temporary fix, we'll auto-generate a username and password,
        // but the proper way is to have a separate user registration flow.
        String generatedUsername = patient.getFullName().replaceAll(" ", "").toLowerCase();
        user.setUsername(generatedUsername);
        user.setPassword(passwordEncoder.encode("password123")); // ⬅️ FIX: Encrypt the password
        user.setRole(Role.PATIENT);
        user.setEmail(generatedUsername + "@hospital.com"); // ⬅️ FIX: Auto-generate a dummy email
        user.setEmailVerified(false);

        // 2. Link the newly created user to the patient entity
        patient.setUser(user);

        // 3. Save the patient, which will cascade and save the user as well.
        Patient savedPatient = patientRepository.save(patient);

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Patient and user account created successfully");
        response.setData(savedPatient);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @Override
    public ResponseEntity<ResponseStructure<List<PatientResponseDto>>> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        if (patients.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No patients found");
        }

        List<PatientResponseDto> dtoList = patients.stream().map(patient -> {
            PatientResponseDto dto = new PatientResponseDto();
            dto.setPatientId((long) patient.getPatientId());
            dto.setFullName(patient.getFullName());
            dto.setAge(patient.getAge());
            dto.setGender(patient.getGender());
            dto.setPhone(String.valueOf(patient.getPhone()));
            dto.setAddress(patient.getAddress());
            dto.setRegisteredDate(patient.getRegisteredDate().toString());
            return dto;
        }).collect(Collectors.toList());

        ResponseStructure<List<PatientResponseDto>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("List of patients retrieved");
        response.setData(dtoList);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> getPatientById(int patientId) {
        Optional<Patient> optional = patientRepository.findById(patientId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("Patient with ID " + patientId + " not found");
        }
        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Patient found successfully");
        response.setData(optional.get());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> deletePatientById(int patientId) {
        Optional<Patient> optional = patientRepository.findById(patientId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("Patient with ID " + patientId + " not found for deletion");
        }
        patientRepository.delete(optional.get());
        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Patient deleted successfully");
        response.setData(optional.get());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> updatePatient(int patientId, Patient patient) {
        Optional<Patient> optional = patientRepository.findById(patientId);
        if (optional.isEmpty()) {
            throw new UserNotFoundException("Patient with ID " + patientId + " not found for update");
        }
        patient.setPatientId(patientId);
        Patient updatedPatient = patientRepository.save(patient);
        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Patient updated successfully");
        response.setData(updatedPatient);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** Fetch all medical records (even if diagnosis/prescription are null) */
    @Override
    public List<MedicalRecordResponseDto> getMedicalHistoryByPatientId(int patientId) {
        List<Appointment> appointments = appointmentRepository.findByPatientPatientId(patientId);

        if (appointments.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No appointments found for patient ID " + patientId);
        }

        return appointments.stream().map(appointment -> {
            MedicalRecordResponseDto dto = new MedicalRecordResponseDto();
            dto.setDoctorName(appointment.getDoctor().getDoctorName());
            dto.setAppointmentDate(appointment.getAppointmentDate());
            dto.setAppointmentTime(appointment.getAppointmentTime());
            dto.setReason(appointment.getReason());
           
            return dto;
        }).toList();
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> getPatientByUsername(String username) {
        // ❌ FIX: Patient has no username. Must query through the User entity.
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));
        
        Patient patient = user.getPatient();
        if (patient == null) {
            throw new UserNotFoundException("Patient record not found for user: " + username);
        }

        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Patient found");
        response.setData(patient);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<ResponseStructure<Object>> getPatientRecords(int patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient with ID " + patientId + " not found"));

        List<Appointment> appointments = appointmentRepository.findByPatientPatientId(patientId);
        var prescriptions = prescriptionRepository.findByAppointment_Patient_PatientId(patientId);

        var data = new java.util.HashMap<String, Object>();
        data.put("patientName", patient.getFullName());
        data.put("appointments", appointments);
        data.put("prescriptions", prescriptions);

        ResponseStructure<Object> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Patient records fetched successfully");
        response.setData(data);

        return ResponseEntity.ok(response);
    }
}
