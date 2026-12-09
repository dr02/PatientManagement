package com.flm.patient.clients;

import java.time.LocalDate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "AppointmentManagement")
public interface AppointmentsClient {
	@GetMapping("/appointments/get-doctor-patients/{doctorId}")
	public ResponseEntity<Page<String>> getDoctorPatients(@PathVariable String doctorId, @RequestParam LocalDate startDate, @RequestParam LocalDate endDate,@PageableDefault(size=20) Pageable pageable);
}
