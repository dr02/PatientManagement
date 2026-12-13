package com.flm.patient.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.flm.patient.clients.AppointmentsClient;
import com.flm.patient.constant.Gender;
import com.flm.patient.dao.PatientRepository;
import com.flm.patient.dto.PatientAddressRequestDTO;
import com.flm.patient.dto.PatientAddressResponseDTO;
import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;
import com.flm.patient.exception.PatientNotFoundException;
import com.flm.patient.model.Patient;
import com.flm.patient.model.PatientAddress;
import com.flm.patient.service.impl.PatientServiceImpl;

import feign.FeignException;
import feign.Request;
import feign.Request.HttpMethod;
import feign.RequestTemplate;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
	
	@Mock
	private PatientRepository patientRepository;
	
	@Mock
	private AppointmentsClient appointmentsClient;
	
	@Mock
	private ExternalServiceClients externalServiceClients;
	
	@InjectMocks
	private PatientServiceImpl patientServiceImpl;
	
	private RegisterPatientRequestDTO registerPatientRequestDTO;
	private RegisterPatientResponseDTO registerPatientResponseDTO;
	private Patient patient;
	
	@BeforeEach
	void loadData() {
		registerPatientRequestDTO = RegisterPatientRequestDTO.builder()
				.patientName("John Doe").patientEmail("john.doe@test.com")
				.patientPhoneNumber("+1 339102291")
				.dateOfBirth(LocalDate.parse("1985-06-14"))
				.gender(Gender.MALE)
				.patientAddress(PatientAddressRequestDTO.builder().city("Vice City").country("GTA").doorNumber("6").landmark("rockstar").pincode("6666").state("vice city state").build())
				.build();
		
		registerPatientResponseDTO = RegisterPatientResponseDTO.builder()
				.dateOfBirth(LocalDate.parse("1985-06-14"))
				.gender(Gender.MALE)
				.patientAddress(PatientAddressResponseDTO.builder().city("vice city").country("GTA").doorNumber("6").landmark("rockstar").patientAddressId(56L).pincode("6666").state("vice city state").build())
				.patientEmail("john.doe@test.com")
				.patientId("20251115000000")
				.patientName("John Doe")
				.patientPhoneNumber("+1 339102291")
				.build();
		
		patient = Patient.builder()
				.dateOfBirth(LocalDate.parse("1985-06-14"))
				.id("20251115000000")
				.name("John Doe")
				.email("john.doe@test.com")
				.gender(Gender.MALE)
				.patientAddress(PatientAddress.builder().city("vice city").country("GTA").doorNumber("6").id(6L).landmark("rockstar").pincode("6666").state("play state").build())
				.phoneNumber("+1 339102291")
				.build();
	}

	@Test
	@DisplayName("Test: Register patient valid test case")
	void testRegisterPatient_ShouldReturnResponseDto_ForValidReq() {
		when(patientRepository.save(any(Patient.class))).thenReturn(patient);
		
		RegisterPatientResponseDTO registerPatient = patientServiceImpl.registerPatient(registerPatientRequestDTO);
		assertNotNull(registerPatient);
	}
	
	@Test
	@DisplayName("Register Flow Throwing Exception")
	void testRegisterPatient_ThrowExceptionForSave() {
		when(patientRepository.save(any(Patient.class))).thenThrow(new DataIntegrityViolationException("DB constraint error"));
		
		assertThrows(DataIntegrityViolationException.class, () -> {patientServiceImpl.registerPatient(registerPatientRequestDTO);});
		then(patientRepository).should(times(1)).save(any(Patient.class));
	}
	
	@Test
	void testRegisterPatient_NullParameter() {
		assertThrows(IllegalArgumentException.class, () -> {patientServiceImpl.registerPatient(null);});
		verify(patientRepository, never()).save(any());
	}

	@Test
	@DisplayName("Test: Update operation valid flow")
	void testUpdatePatient() {
		when(patientRepository.findById(anyString())).thenReturn(Optional.of(patient));
		when(patientRepository.save(any(Patient.class))).thenReturn(patient);
		
		RegisterPatientResponseDTO updatePatient = patientServiceImpl.updatePatient(anyString(), registerPatientRequestDTO);
		assertNotNull(updatePatient);
		assertEquals(patient.getId(), updatePatient.getPatientId());
		assertEquals(patient.getEmail(), updatePatient.getPatientEmail());
		verify(patientRepository, times(1)).save(any(Patient.class));
	}

	@Test
	@DisplayName("Test: findByPatientId() valid case")
	void testGetPatientByPatientId_ReturnsData() {
		when(patientRepository.findById(anyString())).thenReturn(Optional.of(patient));
		
		RegisterPatientResponseDTO dto = patientServiceImpl.getPatientByPatientId("11");
		assertNotNull(dto);
	}
	
	@Test
	void testGetPatientByPatientId_IdNotFound() {
		when(patientRepository.findById(anyString())).thenThrow(new PatientNotFoundException("Patient Not found."));
		assertThrows(PatientNotFoundException.class, () -> patientServiceImpl.getPatientByPatientId("12"));
	}

	@Test
	void testGetPatientByName() {
		List<Patient> content = List.of(patient);
		Pageable pageable = PageRequest.of(0, 20);
		Page<Patient> patientPage = new PageImpl<>(content, pageable, content.size());
		
		given(patientRepository.searchPatientsUsingName(anyString(), any(Pageable.class))).willReturn(patientPage);
		
		Page<RegisterPatientResponseDTO> patientByName = patientServiceImpl.getPatientByName("Test", pageable);
		assertNotNull(patientByName);
		assertFalse(patientByName.isEmpty());
	}

	@Test
	void testGetAllPatients_ValidFlow() {
		List<Patient> content = List.of(patient);
		Pageable pageable = PageRequest.of(0, 20);
		Page<Patient> patientPage = new PageImpl<>(content, pageable, content.size());
		when(patientRepository.findAll(any(Pageable.class))).thenReturn(patientPage);
		
		Page<RegisterPatientResponseDTO> allPatients = patientServiceImpl.getAllPatients(pageable);
		assertNotNull(allPatients);
		assertFalse(allPatients.isEmpty());
	}
	
	@Test
	@DisplayName("Test: get doctor patients")
	void testGetDoctorPatients() {
		List<String> content = List.of("4", "6", "10");
		Pageable pageable = PageRequest.of(0, 20);
		Page<String> stringPage = new PageImpl<>(content, pageable, content.size());
		
		when(externalServiceClients.getDoctorPatients(
				anyString(), 
				eq(LocalDate.now()), 
				eq(LocalDate.now()), 
				any(Pageable.class))).thenReturn(stringPage);
		when(patientRepository.findById(anyString())).thenReturn(Optional.of(patient));
		
		Page<RegisterPatientResponseDTO> doctorPatients = patientServiceImpl.getDoctorPatients("1", LocalDate.now(), LocalDate.now(), pageable);
		assertNotNull(doctorPatients);
	}
	
	@Test
	void testGetDoctorPatients_ServiceDownError() {
		Request dummy = Request.create(HttpMethod.GET, "/appointments/1", Collections.emptyMap(), null, StandardCharsets.UTF_8, new RequestTemplate());
		FeignException unavailable = new FeignException.ServiceUnavailable("Service Down", dummy, null, null);
		given(externalServiceClients.getDoctorPatients(anyString(), eq(LocalDate.now()), eq(LocalDate.now()), any(Pageable.class))).willThrow(unavailable);
		
		assertThrows(FeignException.ServiceUnavailable.class, () -> patientServiceImpl.getDoctorPatients("1", LocalDate.now(), LocalDate.now(), PageRequest.of(0, 20)));
	}
	
	@Test
	void testRegisterPatientParameter() {
		given(patientRepository.save(any(Patient.class))).willReturn(patient);
		
		RegisterPatientResponseDTO registerPatient = patientServiceImpl.registerPatient(registerPatientRequestDTO);
		ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
		then(patientRepository).should(times(1)).save(captor.capture());
		Patient captured = captor.getValue();
		
		assertAll(
				() -> assertThat(captured.getName()).isEqualTo("John Doe"),
				() -> assertThat(captured.getEmail()).isEqualTo("john.doe@test.com"),
				() -> assertThat(captured.getName()).isEqualTo(registerPatient.getPatientName()));
	}
}
