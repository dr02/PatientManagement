package com.flm.patient.dto;

import java.time.LocalDate;

import com.flm.patient.constant.Gender;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterPatientRequestDTO {
	
	@NotBlank(message = "Patient name should not be empty")
	@Size(min=3, max = 100, message = "Name length must be between 3 to 100")
	private String patientName;
	
	@NotNull(message = "Gender must present")
	private Gender gender;
	
	@NotNull(message = "Patient email is required")
	@Email(message = "Invalid email format")
	private String patientEmail;
	
	@NotNull(message = "Patient phone number is required")
	private String patientPhoneNumber;
	
	@NotNull(message = "Date of birth must present")
	private LocalDate dateOfBirth;
	
	@Valid @NotNull private PatientAddressRequestDTO patientAddress;
}
