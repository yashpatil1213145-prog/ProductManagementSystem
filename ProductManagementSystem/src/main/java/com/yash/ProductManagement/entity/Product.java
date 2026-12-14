package com.yash.ProductManagement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.yash.ProductManagement.enums.ProductStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Product name is required")
	@Size(min = 2, max = 150, message = "Product name must be between 2 and 150 characters")
	@Column(nullable = false, length = 150)
	private String name;

	@Size(max = 500, message = "Description cannot exceed 500 characters")
	@Column(length = 500)
	private String description;

	@NotNull(message = "Price is required")
	@DecimalMin(value = "0.01", message = "Price must be greater than 0")
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	@NotNull(message = "Product status is required")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ProductStatus status = ProductStatus.ACTIVE;

	@NotNull(message = "Category is required")
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@Column(updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();
}
