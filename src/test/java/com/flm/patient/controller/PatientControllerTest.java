package com.flm.patient.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flm.patient.constant.Gender;
import com.flm.patient.dto.PatientAddressRequestDTO;
import com.flm.patient.dto.PatientAddressResponseDTO;
import com.flm.patient.dto.RegisterPatientRequestDTO;
import com.flm.patient.dto.RegisterPatientResponseDTO;
import com.flm.patient.exception.PatientNotFoundException;
import com.flm.patient.service.PatientService;

@WebMvcTest(PatientController.class)
class PatientControllerTest {	
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@MockitoBean
	private PatientService patientService;
	
	private RegisterPatientRequestDTO request;
	private RegisterPatientResponseDTO response;
	
	@BeforeEach
	void loadFakeData() {
		request = RegisterPatientRequestDTO.builder()
				.dateOfBirth(LocalDate.parse("1991-03-21"))
				.gender(Gender.MALE)
				.patientAddress(PatientAddressRequestDTO.builder().city("test").country("US").doorNumber("112").landmark("test").pincode("123").state("test").build())
				.patientEmail("john.doe@test.com")
				.patientName("John Doe")
				.patientPhoneNumber("+1 244 12")
				.build();
		
		response = RegisterPatientResponseDTO.builder()
				.dateOfBirth(LocalDate.parse("1991-03-21"))
				.gender(Gender.MALE)
				.patientEmail("john.doe@test.com")
				.patientAddress(PatientAddressResponseDTO.builder().city("test").country("US").doorNumber("112").landmark("test").patientAddressId(244L).pincode("123").state("test").patientAddressId(901L).build())
				.patientId("20251133010101")
				.patientName("John Doe")
				.patientPhoneNumber("+1 244 12")
				.build();
	}
	
	@Test
	@DisplayName("Getting patient by patient id")
	void shouldReturnPatientWhenExists() throws Exception {
		when(patientService.getPatientByPatientId(anyString())).thenReturn(response);
		
		mockMvc.perform(get("/patients/1"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.patientId").value("20251133010101"))
		.andExpect(jsonPath("$.patientEmail").value("john.doe@test.com"));
	}
	
	@Test
	@DisplayName("Registering new patient")
	void shouldCreateAndReturnResponse_With201Code() throws Exception{		
		when(patientService.registerPatient(any(RegisterPatientRequestDTO.class))).thenReturn(response);
		
		mockMvc.perform(post("/patients/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
		.andExpect(status().isCreated())
		.andExpect(jsonPath("$.patientId").value("20251133010101"))
		.andExpect(jsonPath("$.patientEmail").value("john.doe@test.com"));
	}
	
	@Test
	@DisplayName("Validating request dto fields")
	void shouldThrowExceptionIfDtoValidationsFails() throws Exception {
		RegisterPatientRequestDTO invalidDto = RegisterPatientRequestDTO.builder()
				.gender(Gender.MALE)
				.patientEmail("123l.com")
				.patientName("te")
				.dateOfBirth(LocalDate.parse("1978-03-15"))
				.patientAddress(PatientAddressRequestDTO.builder().city("test").country("US").doorNumber("112").landmark("test").pincode("123").state("test").build())
				.build();
		
		mockMvc.perform(post("/patients/register").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(invalidDto)))
		.andExpect(status().isBadRequest())
		.andExpect(jsonPath("$.patientName").exists())
		.andExpect(jsonPath("$.patientEmail").exists());
		
		verifyNoInteractions(patientService);
	}
	
	@Test
	@DisplayName("Patient Not Found Exception Case")
	void shouldThrowExceptionWhenPatientNotFound() throws Exception {
		when(patientService.getPatientByPatientId(anyString())).thenThrow(new PatientNotFoundException("Patient with given id not found"));
		
		mockMvc.perform(get("/patients/111"))
		.andExpect(status().isNotFound());
	}
	
	@Test
	@DisplayName("Passes query params and pageable accurately to service method")
	void shouldPassPaginationParamsToService() throws Exception {
		PageImpl<RegisterPatientResponseDTO> mockPage = new PageImpl<>(List.of(response), PageRequest.of(1, 10, Sort.by("id").descending()), 25);
		when(patientService.getAllPatients(any(Pageable.class))).thenReturn(mockPage);
		
		mockMvc.perform(get("/patients/all-patients").param("page", "1").param("size", "10").param("sort", "id"))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.content[0].patientId").exists())
		.andExpect(jsonPath("$.totalElements").value(25))
		.andExpect(jsonPath("$.size").value(10))
		.andExpect(jsonPath("$.number").value(1));
		
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(patientService).getAllPatients(pageableCaptor.capture());
		
		Pageable value = pageableCaptor.getValue();
		assertThat(value.getPageNumber()).isEqualTo(1);
		assertThat(value.getPageSize()).isEqualTo(10);
		assertThat(value.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
	}
	
	@Test
	@DisplayName("Put method valid flow")
	void shouldUpdatePatientSuccessfully() throws Exception {
		when(patientService.updatePatient(anyString(), eq(request))).thenReturn(response);
		
		mockMvc.perform(put("/patients/update/11").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.patientId").value(response.getPatientId()));
		
		verify(patientService, times(1)).updatePatient(anyString(), any(RegisterPatientRequestDTO.class));
	}
}
