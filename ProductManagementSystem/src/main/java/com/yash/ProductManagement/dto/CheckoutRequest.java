package com.yash.ProductManagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutRequest {
	@NotNull(message = "Shipping address ID is required")
	private Long addressId;
}
