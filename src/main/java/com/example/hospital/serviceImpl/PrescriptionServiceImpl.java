package com.example.hospital.serviceImpl;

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

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> savePrescription(Long appointmentId, Prescription prescription) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Appointment not found with ID: " + appointmentId));

        prescription.setAppointment(appointment);
        Prescription saved = prescriptionRepository.save(prescription);

        ResponseStructure<Prescription> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setMessage("Prescription saved successfully");
        response.setData(saved);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Prescription>>> getAllPrescriptions() {
        List<Prescription> list = prescriptionRepository.findAll();

        if (list.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No Prescription Data Found");
        }

        ResponseStructure<List<Prescription>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Prescriptions found");
        response.setData(list);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Prescription not found with ID: " + id));

        ResponseStructure<Prescription> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Prescription found");
        response.setData(prescription);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Prescription>> deletePrescription(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new NoDataFoundInDatabaseException("Prescription not found with ID: " + id));

        prescriptionRepository.delete(prescription);

        ResponseStructure<Prescription> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Prescription deleted successfully");
        response.setData(prescription);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

	@Override
	public ResponseEntity<ResponseStructure<List<Prescription>>> getPrescriptionsByPatientId(Long patientId) {
		// TODO Auto-generated method stub
		return null;
	}
}
