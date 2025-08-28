	package com.example.hospital.repository;
	
	import com.example.hospital.entity.DoctorAvailability;
	import org.springframework.data.jpa.repository.JpaRepository;
	import org.springframework.data.jpa.repository.Query;
	import org.springframework.data.repository.query.Param;
	import java.time.LocalDate;
	import java.util.List;
	
	public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {
	    // ⭐ CORRECTION: Use a JPQL query to explicitly define the find operation.
	    // This is more reliable than relying on method naming conventions.
	    @Query("SELECT da FROM DoctorAvailability da WHERE da.doctor.doctorId = :doctorId AND da.availabilityDate = :availabilityDate")
	    List<DoctorAvailability> findByDoctor_DoctorIdAndAvailabilityDate(@Param("doctorId") int doctorId, @Param("availabilityDate") LocalDate availabilityDate);
	}
