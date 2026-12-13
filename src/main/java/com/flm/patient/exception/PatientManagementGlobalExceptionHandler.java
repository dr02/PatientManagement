package com.flm.patient.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flm.patient.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class PatientManagementGlobalExceptionHandler {
	@ExceptionHandler(PatientNotFoundException.class)
	public ResponseEntity<ErrorResponse> handlePatientNotFoundException(PatientNotFoundException ex, HttpServletRequest request) {
		log.warn("Patient Service: PatientNotFound Exception | path {}, message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.NOT_FOUND, "Requested patient record not found", request, null);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
		log.warn("Illegal Argument Exception | path{} message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid input provided. Please check your request parameters.", request, null);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(err -> errors.put(err.getField(), err.getDefaultMessage()));
		log.warn("Patient Service: Input request validations failed : path:{} errors:{}", request.getRequestURI() ,errors);
		return buildResponse(HttpStatus.BAD_REQUEST, "Input validation failed", request, errors);
	}
	
	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
		log.warn("IllegalState Exception | path {}, message {}", request.getRequestURI(), ex.getMessage());
		return buildResponse(HttpStatus.CONFLICT, "This action cannot be completed in the resource's current state.", request, null);
	}
	
	@ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Database constraint violation | path={}, cause={}",request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return buildResponse(HttpStatus.CONFLICT, "Duplicate record or invalid data reference", request, null);
    }
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex, HttpServletRequest request) {
		log.error("RuntimeException | path {} message{}", request.getRequestURI(),ex.getMessage());
		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexcepted internal error occured", request, null);
	}
	
	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fieldErrors) {
		// add trace id logic here
		ErrorResponse response = new ErrorResponse(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				null,
				fieldErrors
				);
		
		return ResponseEntity.status(status).body(response);
	}
}
