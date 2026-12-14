package com.yash.ProductManagement.exceptions;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

	private boolean isApiRequest(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String accept = request.getHeader("Accept");
		return uri.startsWith("/api/") || (accept != null && accept.contains("application/json"));
	}

	private Map<String, Object> buildErrorBody(HttpStatus status, String error, Object message, String path) {
		Map<String, Object> body = new HashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("status", status.value());
		body.put("error", error);
		body.put("message", message);
		body.put("path", path);
		return body;
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public Object handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model) {
		if (isApiRequest(request)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(buildErrorBody(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request.getRequestURI()));
		}
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler({ InsufficientStockException.class, EmptyCartException.class })
	public Object handleBusinessConflict(RuntimeException ex, HttpServletRequest request, Model model) {
		if (isApiRequest(request)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildErrorBody(HttpStatus.BAD_REQUEST,
					"Order / Cart Error", ex.getMessage(), request.getRequestURI()));
		}
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public Object handleDuplicate(DuplicateResourceException ex, HttpServletRequest request, Model model) {
		if (isApiRequest(request)) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(buildErrorBody(HttpStatus.CONFLICT,
					"Duplicate Resource", ex.getMessage(), request.getRequestURI()));
		}
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public Object handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request, Model model) {
		Map<String, String> fieldErrors = new HashMap<>();
		for (FieldError err : ex.getBindingResult().getFieldErrors()) {
			fieldErrors.put(err.getField(), err.getDefaultMessage());
		}
		if (isApiRequest(request)) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
					buildErrorBody(HttpStatus.BAD_REQUEST, "Validation Failed", fieldErrors, request.getRequestURI()));
		}
		model.addAttribute("errorMessage", fieldErrors.toString());
		return "error";
	}

	@ExceptionHandler(Exception.class)
	public Object handleGenericException(Exception ex, HttpServletRequest request, Model model) {
		if (isApiRequest(request)) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(buildErrorBody(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(),
							request.getRequestURI()));
		}
		model.addAttribute("errorMessage", "Something went wrong: " + ex.getMessage());
		return "error";
	}
}
