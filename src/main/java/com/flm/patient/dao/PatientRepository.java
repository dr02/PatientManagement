package com.flm.patient.dao;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.flm.patient.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, String>{

	@Query(value = "SELECT patient_id FROM patient_details WHERE patient_id LIKE CONCAT(?1,'%') ORDER BY patient_id DESC LIMIT 1", nativeQuery = true)
	String lastPatientIdUsed(String currentDate);
	
	@Query("SELECT p FROM Patient p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
	Page<Patient> searchPatientsUsingName(@Param("name") String name, Pageable pageable);
	
	List<Patient> findByIdIn(List<String> listOfPatientId);
	
	boolean existsByEmail(String email);
	
	boolean existsByphoneNumber(String phoneNumber);
}
