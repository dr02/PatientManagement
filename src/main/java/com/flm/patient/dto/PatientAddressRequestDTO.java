package com.flm.patient.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientAddressRequestDTO {
	@NotBlank(message = "Door number must present") private String doorNumber;
	private String landmark;
	@NotBlank(message = "City must present") private String city;
	private String country;
	@NotBlank(message = "State must present") private String state;
	@NotBlank(message = "pincode must present") private String pincode;
}
