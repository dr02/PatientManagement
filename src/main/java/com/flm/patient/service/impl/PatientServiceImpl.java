package com.flm.patient.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.flm.patient.builder.PatientBuilder;
import com.flm.patient.builder.PatientDTOBuilder;
import com.flm.patient.clients.AppointmentsClient;
import com.flm.patient.dao.PatientRepository;
import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;
import com.flm.patient.exception.PatientNotFoundException;
import com.flm.patient.model.Patient;
import com.flm.patient.service.PatientService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService{
	private final PatientRepository patientRepository;
	private final AppointmentsClient appointmentsClient;
	
	@Override
	public RegisterPatientResponseDTO registerPatient(RegisterPatientRequestDTO registerPatientRequestDTO) {
		
		if(registerPatientRequestDTO == null) {
			throw new IllegalArgumentException("Register patient details are empty");
		}
		
		Patient patient = PatientBuilder.buildPatient(registerPatientRequestDTO);
		Patient savedPatient = patientRepository.save(patient);
		
		return PatientDTOBuilder.buildPatientResponseDTO(savedPatient);
	}

	@Override
	public RegisterPatientResponseDTO updatePatient(String patientId,
			RegisterPatientRequestDTO registerPatientRequestDTO) {
		Patient existingPatient = findPatientByPatientId(patientId);
		
		if (!existingPatient.getEmail().equalsIgnoreCase(registerPatientRequestDTO.getPatientEmail())
	            && patientRepository.existsByEmail(registerPatientRequestDTO.getPatientEmail())) {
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
		
		return PatientDTOBuilder.buildPatientResponseDTO(updatedPatient);
	}
	
	private Patient findPatientByPatientId(String patientId) {
		Optional<Patient> optional = patientRepository.findById(patientId);
		return optional.orElseThrow(() -> new PatientNotFoundException("Patient with Id: "+patientId+" not found."));
	}

	@Override
	public RegisterPatientResponseDTO getPatientByPatientId(String patientId) {
		Patient patient = findPatientByPatientId(patientId);
		return PatientDTOBuilder.buildPatientResponseDTO(patient);
	}

	@Override
	public List<RegisterPatientResponseDTO> getPatientByName(String name) {
		List<Patient> patientList = patientRepository.searchPatientsUsingName(name);
		return patientList
				.stream()
				.map(PatientDTOBuilder::buildPatientResponseDTO)
				.toList();
	}

	@Override
	public Page<RegisterPatientResponseDTO> getDoctorPatients(String staffId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
		Page<String> patientsId = appointmentsClient.getDoctorPatients(staffId, startDate, endDate, pageable).getBody();
		return patientsId.map(id -> findPatientByPatientId(id)).map(PatientDTOBuilder::buildPatientResponseDTO);
	}

	@Override
	public List<RegisterPatientResponseDTO> getAllPatients() {
		List<Patient> allPatientsList = patientRepository.findAll();
		return allPatientsList.stream()
				.map(PatientDTOBuilder::buildPatientResponseDTO)
				.toList();
	}

	@Override
	public Page<RegisterPatientResponseDTO> getAllPatients(Pageable pageable) {
		Page<Patient> allPatients = patientRepository.findAll(pageable);
		return allPatients.map(PatientDTOBuilder::buildPatientResponseDTO);
	}

}
