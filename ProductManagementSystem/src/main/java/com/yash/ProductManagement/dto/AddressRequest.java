package com.yash.ProductManagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {
	@NotBlank(message = "Street is required")
	@Size(max = 200)
	private String street;

	@NotBlank(message = "City is required")
	@Size(max = 80)
	private String city;

	@NotBlank(message = "State is required")
	@Size(max = 80)
	private String state;

	@NotBlank(message = "Pincode is required")
	@Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits")
	private String pincode;

	@NotBlank(message = "Phone is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
	private String phone;
}
