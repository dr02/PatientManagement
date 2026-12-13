package com.flm.patient.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.flm.patient.clients.AppointmentsClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExternalServiceClients {

	private final AppointmentsClient appointmentsClient;
	
	@CircuitBreaker(name = "appointmentServiceCB", fallbackMethod = "getDoctorPatientsFallback")
	public Page<String> getDoctorPatients(String doctorId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
		return appointmentsClient.getDoctorPatients(doctorId, startDate, endDate, pageable);
	}
	
	public Page<String> getDoctorPatientsFallback(String doctorId, LocalDate startDate, LocalDate endDate, Pageable pageable, Throwable ex) {
		log.warn("CircuitBreaker triggered for AppointmentManagement | {} {}", doctorId, ex.getMessage());
		return Page.empty();
	}
}
