package com.flm.patient.service.impl;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flm.patient.builder.PatientBuilder;
import com.flm.patient.builder.PatientDTOBuilder;
import com.flm.patient.dao.PatientRepository;
import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;
import com.flm.patient.exception.PatientNotFoundException;
import com.flm.patient.model.Patient;
import com.flm.patient.service.ExternalServiceClients;
import com.flm.patient.service.PatientService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService{
	private final PatientRepository patientRepository;
	private final ExternalServiceClients externalClients;
	
	@Override
	public RegisterPatientResponseDTO registerPatient(RegisterPatientRequestDTO registerPatientRequestDTO) {
		
		if(registerPatientRequestDTO == null) {
			log.warn("Received empty payload for registering patient");
			throw new IllegalArgumentException("Register patient details are empty");
		}
		
		Patient patient = PatientBuilder.buildPatient(registerPatientRequestDTO);
		Patient savedPatient = patientRepository.save(patient);
		log.info("Patient {} is registered successfully", savedPatient.getId());
		
		return PatientDTOBuilder.buildPatientResponseDTO(savedPatient);
	}

	@Override
	@Transactional
	public RegisterPatientResponseDTO updatePatient(String patientId, RegisterPatientRequestDTO registerPatientRequestDTO) {
		Patient existingPatient = findPatientByPatientId(patientId);
		
		if (!existingPatient.getEmail().equalsIgnoreCase(registerPatientRequestDTO.getPatientEmail())
	            && patientRepository.existsByEmail(registerPatientRequestDTO.getPatientEmail())) {
			log.warn("Email is already in use");
	        throw new IllegalArgumentException("Email already in use by another patient");
	    }
		
		existingPatient.setName(registerPatientRequestDTO.getPatientName());
		existingPatient.setEmail(registerPatientRequestDTO.getPatientEmail());
		existingPatient.setDateOfBirth(registerPatientRequestDTO.getDateOfBirth());
		existingPatient.setGender(registerPatientRequestDTO.getGender());
		existingPatient.setPhoneNumber(registerPatientRequestDTO.getPatientPhoneNumber());
		
		if(registerPatientRequestDTO.getPatientAddress() != null && existingPatient.getPatientAddress() != null) {
			existingPatient.getPatientAddress().setCity(registerPatientRequestDTO.getPatientAddress().getCity());
			existingPatient.getPatientAddress().setCountry(registerPatientRequestDTO.getPatientAddress().getCountry());
			existingPatient.getPatientAddress().setDoorNumber(registerPatientRequestDTO.getPatientAddress().getDoorNumber());
			existingPatient.getPatientAddress().setLandmark(registerPatientRequestDTO.getPatientAddress().getLandmark());
			existingPatient.getPatientAddress().setPincode(registerPatientRequestDTO.getPatientAddress().getPincode());
			existingPatient.getPatientAddress().setState(registerPatientRequestDTO.getPatientAddress().getState());
		}
		
		Patient updatedPatient = patientRepository.save(existingPatient);
		log.info("Patient {} details updated successfully", updatedPatient.getId());
		
		return PatientDTOBuilder.buildPatientResponseDTO(updatedPatient);
	}
	
	@Override
	@Transactional(readOnly = true)
	public RegisterPatientResponseDTO getPatientByPatientId(String patientId) {
		Patient patient = findPatientByPatientId(patientId);
		return PatientDTOBuilder.buildPatientResponseDTO(patient);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RegisterPatientResponseDTO> getPatientByName(String name, Pageable pageable) {
		Page<Patient> patientList = patientRepository.searchPatientsUsingName(name, pageable);
		return patientList.map(PatientDTOBuilder::buildPatientResponseDTO);
	}
	
	@Override
	@Transactional(readOnly = true)
	public String getPatientNameById(String patientId) {
		Optional<String> optional = patientRepository.findNameByPatientId(patientId);
		return optional.orElse(null);
	}

	@Override
	public Page<RegisterPatientResponseDTO> getDoctorPatients(String staffId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
		Page<String> patientsId = externalClients.getDoctorPatients(staffId, startDate, endDate, pageable);
		return patientsId.map(id -> findPatientByPatientId(id)).map(PatientDTOBuilder::buildPatientResponseDTO);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RegisterPatientResponseDTO> getAllPatients(Pageable pageable) {
		Page<Patient> allPatients = patientRepository.findAllPatientsWithAddress(pageable);
		return allPatients.map(PatientDTOBuilder::buildPatientResponseDTO);
	}

	private Patient findPatientByPatientId(String patientId) {
		Optional<Patient> optional = patientRepository.findByPatientIdWithAddress(patientId);
		return optional.orElseThrow(() -> new PatientNotFoundException("Patient with Id: "+patientId+" not found."));
	}

}
