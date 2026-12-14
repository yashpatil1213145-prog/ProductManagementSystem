package com.yash.ProductManagement.dto;

import java.math.BigDecimal;

import com.yash.ProductManagement.enums.ProductStatus;

import lombok.Data;

@Data
public class ProductResponse {
	private Long id;
	private String name;
	private String description;
	private BigDecimal price;
	private ProductStatus status;
	private Long categoryId;
	private String categoryName;
	private Integer availableQuantity;
}
