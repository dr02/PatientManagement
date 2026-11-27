package com.flm.patient.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.flm.patient.dao.PatientRepository;

@Component
public class PatientIdGenerator {
	private final PatientRepository patientRepository;
	
	public PatientIdGenerator(@Lazy PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}
	
	public String generateNewPatientId() {
		String currentDate = (LocalDate.now()).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String lastPatientIdUsed = patientRepository.lastPatientIdUsed(currentDate);
		
		int nextNumber = 1;
		
		if(lastPatientIdUsed != null && lastPatientIdUsed.length() >= 14) {
			String lastIdDatePrefix = lastPatientIdUsed.substring(8);
			
			if(currentDate.equals(lastIdDatePrefix)) {
				String lastIdSufixSequenceStr = lastPatientIdUsed.substring(8);
				nextNumber = (Integer.parseInt(lastIdSufixSequenceStr)) + 1;
				return currentDate+String.format("%06d", nextNumber);
			} else {
				int firstPatientNumber = 1;
				return currentDate+String.format("%06d", firstPatientNumber);
			}
		}
		return currentDate+String.format("%06d", nextNumber);
	}
}
