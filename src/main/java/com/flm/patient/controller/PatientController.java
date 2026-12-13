package com.flm.patient.controller;

import java.net.URI;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;
import com.flm.patient.service.PatientService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/patients")
@Tag(name="Patients Management", description="APIs to register, manage patients")
public class PatientController {
	private final PatientService patientService;

	@Operation(summary = "gets all patients data")
	@GetMapping("/all-patients")
	public ResponseEntity<Page<RegisterPatientResponseDTO>> getAllPatients(@PageableDefault(size = 15, sort = "id", direction = Direction.DESC) Pageable pageable) {
		Page<RegisterPatientResponseDTO> allPatients = patientService.getAllPatients(pageable);
		return ResponseEntity.ok(allPatients);
	}
	
	@Operation(summary = "Registers patient to the system")
	@PostMapping("/register")
	public ResponseEntity<RegisterPatientResponseDTO> registerPatient(@Valid @RequestBody RegisterPatientRequestDTO registerPatientRequestDTO) {
		RegisterPatientResponseDTO registerPatientResponseDTO = patientService.registerPatient(registerPatientRequestDTO);
		
		URI location = ServletUriComponentsBuilder
				.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(registerPatientResponseDTO.getPatientId())
				.toUri();
		
		return ResponseEntity.created(location).body(registerPatientResponseDTO);
	}
	
	@Operation(summary = "Update patient data")
	@PutMapping("/update/{id}")
	public ResponseEntity<RegisterPatientResponseDTO> updatePatient(@PathVariable("id") String patientId, @Valid @RequestBody RegisterPatientRequestDTO registerPatientRequestDTO) {
		RegisterPatientResponseDTO updatePatientResponse = patientService.updatePatient(patientId, registerPatientRequestDTO);
		return ResponseEntity.ok(updatePatientResponse);
	}
	
	@Operation(summary = "Get patient using patient id")
	@GetMapping("/{id}")
	public ResponseEntity<RegisterPatientResponseDTO> getPatientByPatientId(@PathVariable("id") String patientId) {
		RegisterPatientResponseDTO responseDTO = patientService.getPatientByPatientId(patientId);
		return ResponseEntity.ok(responseDTO);
	}
	
	@Operation(summary = "Get patient by patient name")
	@GetMapping("/search")
	public ResponseEntity<Page<RegisterPatientResponseDTO>> getPatientByName(@RequestParam String name, @PageableDefault(size=20, sort="name") Pageable pageable) {
		Page<RegisterPatientResponseDTO> list = patientService.getPatientByName(name, pageable);
		return ResponseEntity.ok(list);
	}
	
	@Operation(summary = "Get patient's name")
	@GetMapping("/patient-name/{id}")
	public ResponseEntity<String> getPatientName(@PathVariable("id") String patientId) {
		RegisterPatientResponseDTO responseDTO = patientService.getPatientByPatientId(patientId);
		String name = (responseDTO != null && responseDTO.getPatientName() != null) ? responseDTO.getPatientName() : "";
		return ResponseEntity.ok(name);
	}
	
	@Operation(summary = "Get all patients assigned to respective doctor using doctor id, and time period")
	@GetMapping("/get-doctor-patients/{staffId}")
	public ResponseEntity<Page<RegisterPatientResponseDTO>> getDoctorPatientsList(@PathVariable String staffId, @RequestParam(required = false) LocalDate startDate, @RequestParam(required = false) LocalDate endDate, @PageableDefault(size = 20) Pageable pageable) {
		 Page<RegisterPatientResponseDTO> doctorPatients = patientService.getDoctorPatients(staffId, startDate, endDate, pageable);
		 return ResponseEntity.ok(doctorPatients);
	}
}
