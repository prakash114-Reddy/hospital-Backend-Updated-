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
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.exception.UserNotFoundException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.service.PatientService;
import com.example.hospital.utility.ResponseStructure;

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

    @Override
    public ResponseEntity<ResponseStructure<Patient>> savePatient(Patient patient) {
        if (patient.getUser() != null) {
            patient.setUser(userRepository.save(patient.getUser()));
        }
        Patient savedPatient = patientRepository.save(patient);
        ResponseStructure<Patient> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Patient added successfully");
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

    /**
     * TEMP FIX: return ALL appointments for the patient (even if diagnosis/prescription are null).
     */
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
            dto.setDiagnosis(appointment.getDiagnosis() != null ? appointment.getDiagnosis() : "N/A");
            dto.setPrescription(appointment.getPrescription() != null ? appointment.getPrescription() : "N/A");
            return dto;
        }).toList();
    }

    @Override
    public ResponseEntity<ResponseStructure<Patient>> getPatientByUsername(String username) {
        Patient patient = patientRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Patient not found with username: " + username));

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
