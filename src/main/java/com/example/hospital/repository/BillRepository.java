	package com.example.hospital.repository;
	
	import java.util.List;
	
	import org.springframework.data.jpa.repository.JpaRepository;
	import org.springframework.stereotype.Repository;
	
	import com.example.hospital.entity.Bill;
	@Repository
	public interface BillRepository extends JpaRepository<Bill, Long>{
		// patientId is int in your Patient entity
	    List<Bill> findByAppointment_Patient_PatientId(int patientId);
	
	}