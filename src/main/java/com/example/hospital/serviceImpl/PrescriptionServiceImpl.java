package com.example.hospital.serviceImpl;

import com.example.hospital.dto.PrescriptionDto;
import com.example.hospital.entity.Appointment;
import com.example.hospital.entity.Prescription;
import com.example.hospital.exception.NoDataFoundInDatabaseException;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.service.PrescriptionService;
import com.example.hospital.utility.ResponseStructure;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    // ------------------ MAPPERS ------------------

    private PrescriptionDto toDto(Prescription p) {
        return new PrescriptionDto(
                p.getId(),
                p.getMedicineName(),
                p.getDosage(),
                p.getDuration(),
                p.getPrescribedDate(),
                p.getAppointment() != null ? p.getAppointment().getAppointmentId() : null
        );
    }

    private Prescription toEntity(PrescriptionDto dto, Appointment appointment) {
        Prescription p = new Prescription();
        p.setMedicineName(dto.getMedicineName());
        p.setDosage(dto.getDosage());
        p.setDuration(dto.getDuration());
        // prescribedDate is auto-set in constructor; if you still want dto’s value, set it explicitly
        p.setAppointment(appointment);
        return p;
    }

    // ------------------ SERVICE METHODS ------------------

    @Override
    public ResponseEntity<ResponseStructure<PrescriptionDto>> savePrescription(Long appointmentId, PrescriptionDto dto) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        Prescription toSave = toEntity(dto, appointment);
        Prescription saved = prescriptionRepository.save(toSave);

        ResponseStructure<PrescriptionDto> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value())
                .setMessage("Prescription saved successfully")
                .setData(toDto(saved));

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getAllPrescriptions() {
        List<Prescription> list = prescriptionRepository.findAll();

        if (list.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No Prescription Data Found");
        }

        List<PrescriptionDto> dtoList = list.stream().map(this::toDto).collect(Collectors.toList());

        ResponseStructure<List<PrescriptionDto>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value())
                .setMessage("Prescriptions found")
                .setData(dtoList);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<PrescriptionDto>> getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Prescription not found with ID: " + id));

        ResponseStructure<PrescriptionDto> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value())
                .setMessage("Prescription found")
                .setData(toDto(prescription));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<PrescriptionDto>> deletePrescription(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Prescription not found with ID: " + id));

        prescriptionRepository.delete(prescription);

        ResponseStructure<PrescriptionDto> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value())
                .setMessage("Prescription deleted successfully")
                .setData(toDto(prescription));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<PrescriptionDto>>> getPrescriptionsByPatientId(Long patientId) {
        // Your Patient.patientId is int — adapt the repo method accordingly
        List<Prescription> list = prescriptionRepository.findByAppointment_Patient_PatientId(patientId.intValue());

        if (list == null || list.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No prescriptions found for patientId: " + patientId);
        }

        List<PrescriptionDto> dtoList = list.stream().map(this::toDto).collect(Collectors.toList());

        ResponseStructure<List<PrescriptionDto>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value())
                .setMessage("Prescriptions found")
                .setData(dtoList);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
