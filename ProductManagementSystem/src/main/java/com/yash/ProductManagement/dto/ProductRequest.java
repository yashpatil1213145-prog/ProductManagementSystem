package com.yash.ProductManagement.dto;

import java.math.BigDecimal;

import com.yash.ProductManagement.enums.ProductStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProductRequest {
	@NotBlank(message = "Product name is required")
	@Size(min = 2, max = 150)
	private String name;

	@Size(max = 500)
	private String description;

	@NotNull(message = "Price is required")
	@DecimalMin(value = "0.01", message = "Price must be greater than 0")
	private BigDecimal price;

	@NotNull(message = "Category ID is required")
	private Long categoryId;

	@NotNull(message = "Initial stock quantity is required")
	@Min(value = 0, message = "Quantity cannot be negative")
	private Integer initialQuantity;

	private ProductStatus status = ProductStatus.ACTIVE;
}
