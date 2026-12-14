package com.yash.ProductManagement.dto;

import java.time.LocalDateTime;

import com.yash.ProductManagement.enums.Role;

import lombok.Data;

@Data
public class UserResponse {
	private Long id;
	private String fullName;
	private String email;
	private boolean enabled;
	private Role role;
	private LocalDateTime createdAt;
}
