package com.yash.ProductManagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "User is required")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@NotBlank(message = "Street address is required")
	@Size(max = 200, message = "Street address cannot exceed 200 characters")
	@Column(nullable = false, length = 200)
	private String street;

	@NotBlank(message = "City is required")
	@Size(max = 80, message = "City cannot exceed 80 characters")
	@Column(nullable = false, length = 80)
	private String city;

	@NotBlank(message = "State is required")
	@Size(max = 80, message = "State cannot exceed 80 characters")
	@Column(nullable = false, length = 80)
	private String state;

	@NotBlank(message = "Pincode is required")
	@Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be a valid 6-digit number")
	@Column(nullable = false, length = 15)
	private String pincode;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
	@Column(nullable = false, length = 15)
	private String phone;
}