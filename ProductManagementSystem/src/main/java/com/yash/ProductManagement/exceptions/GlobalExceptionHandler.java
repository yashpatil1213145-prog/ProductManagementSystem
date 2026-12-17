package com.yash.ProductManagement.exceptions;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler({ InsufficientStockException.class, EmptyCartException.class })
	public String handleCartOrOrderError(RuntimeException ex, Model model) {
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public String handleDuplicate(DuplicateResourceException ex, Model model) {
		model.addAttribute("errorMessage", ex.getMessage());
		return "error";
	}

	@ExceptionHandler(Exception.class)
	public String handleGenericException(Exception ex, Model model) {
		model.addAttribute("errorMessage", "Something went wrong: " + ex.getMessage());
		return "error";
	}
}