package com.flm.patient.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;

public interface PatientService {
	RegisterPatientResponseDTO registerPatient(RegisterPatientRequestDTO registerPatientRequestDTO);
	RegisterPatientResponseDTO updatePatient(String patientId, RegisterPatientRequestDTO registerPatientRequestDTO);
	RegisterPatientResponseDTO getPatientByPatientId(String patietId);
	Page<RegisterPatientResponseDTO> getPatientByName(String name, Pageable pageable);
	Page<RegisterPatientResponseDTO> getDoctorPatients(String staffId, LocalDate startDate, LocalDate endDate, Pageable pageable);
	Page<RegisterPatientResponseDTO> getAllPatients(Pageable pageable);
	String getPatientNameById(String patientId);
}
